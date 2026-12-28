require('dotenv').config();

const express = require('express');
const cors = require('cors');
const crypto = require('crypto');
const { Pool } = require('pg');
const admin = require('firebase-admin');
const rateLimit = require('express-rate-limit');

// int8 (bigint) → Number și numeric → Number, ca să serializăm identic cu
// vechea bază SQLite (fără stringuri pentru createdAt/lastSeen/id-uri).
require('pg').types.setTypeParser(20, (v) => (v == null ? null : parseInt(v, 10)));
require('pg').types.setTypeParser(1700, (v) => (v == null ? null : parseFloat(v)));

const app = express();
// Render termină TLS-ul în proxy-ul lui: fără asta toate cererile par din aceeași
// adresă, iar rate-limit-ul pe IP ar limita împreună toți utilizatorii (429 global).
app.set('trust proxy', 1);
const PORT = process.env.PORT || 4242;

// =============================================
// HEADERE DE SECURITATE
// =============================================
app.disable('x-powered-by');

app.use((req, res, next) => {
  res.setHeader('X-Content-Type-Options', 'nosniff');
  res.setHeader('X-Frame-Options', 'DENY');
  res.setHeader('Referrer-Policy', 'no-referrer');
  res.setHeader('Strict-Transport-Security', 'max-age=31536000; includeSubDomains');
  res.setHeader('Permissions-Policy', 'geolocation=(), camera=(), microphone=()');
  // API-ul nu servește conținut cache-abil, iar răspunsurile pot conține date
  // personale: nici un proxy/browser nu are voie să le păstreze.
  res.setHeader('Cache-Control', 'no-store');
  next();
});

// =============================================
// CORS
// =============================================
const ALLOWED_ORIGINS = [
  'https://kinetic-backend-3ff6.onrender.com',
  'https://ai-server-7tqx.onrender.com',
];

app.use(cors({
  origin: function (origin, callback) {
    if (!origin || ALLOWED_ORIGINS.includes(origin)) {
      callback(null, true);
    } else {
      callback(new Error('Not allowed by CORS'));
    }
  },
  methods: ['GET', 'POST', 'PUT', 'DELETE'],
  allowedHeaders: ['Content-Type', 'Authorization'],
}));
// Scanarea foto trimite imaginea base64 (~0.5 MB); restul rutelor rămân la 512kb.
app.use('/vision', express.json({ limit: '6mb' }));
app.use(express.json({ limit: '512kb' }));

// Map PostgreSQL lowercase column names back to camelCase for every response.
app.use((req, res, next) => {
  const origJson = res.json.bind(res);
  res.json = (data) => origJson(camelizeJson(data));
  next();
});

// =============================================
// RATE LIMITING
// =============================================
const globalLimiter = rateLimit({
  windowMs: 1 * 60 * 1000,
  max: 120,
  standardHeaders: true,
  legacyHeaders: false,
  message: { error: 'Too many requests, please try again later' },
});
app.use(globalLimiter);

const authLimiter = rateLimit({
  windowMs: 1 * 60 * 1000,
  max: 10,
  standardHeaders: true,
  legacyHeaders: false,
  message: { error: 'Too many requests from this IP, please try again later' },
});

const postLimiter = rateLimit({
  windowMs: 1 * 60 * 1000,
  max: 30,
  standardHeaders: true,
  legacyHeaders: false,
  message: { error: 'Too many posts, slow down' },
});

// =============================================
// INPUT SANITIZATION
// =============================================
const MAX_STRING_LEN = 500;
const MAX_ID_LEN = 64;

function sanitizeString(str) {
  if (typeof str !== 'string') return '';
  // Doar normalizare + limită de lungime. Escaparea HTML se face la AFIȘARE, nu
  // la intrare: altfel datele se corup în bază ("O'Brien" → "O&#x27;Brien") și
  // ajung escapiate dublu în UI. Protecția reală anti-injection e parametrizarea
  // interogărilor (vezi requireOwnership + placeholderele $n).
  return str.trim().substring(0, MAX_STRING_LEN);
}

function sanitizeId(str) {
  if (typeof str !== 'string') return '';
  return str.trim().substring(0, MAX_ID_LEN).replace(/[^a-zA-Z0-9_\-:]/g, '');
}

function sanitizeInt(val, fallback = 0, min = 0, max = 10000) {
  const n = parseInt(val, 10);
  if (isNaN(n)) return fallback;
  return Math.max(min, Math.min(max, n));
}

function sanitizeFloat(val, fallback = 0, min = 0, max = 1e12) {
  const n = parseFloat(val);
  if (isNaN(n)) return fallback;
  return Math.max(min, Math.min(max, n));
}

// =============================================
// CHEIE DE ADMIN (fără valoare implicită)
// =============================================
// O cheie hardcodată ajunge în repository și în .env.example, deci nu mai există
// fallback: dacă ADMIN_KEY lipsește, rutele de admin răspund 503 în loc să accepte
// o cheie publică.
const ADMIN_KEY = String(process.env.ADMIN_KEY || '').trim();
if (!ADMIN_KEY) {
  console.warn('ADMIN_KEY is not set — admin endpoints are disabled.');
}

// Comparație cu timp constant: nu se scurge prefixul cheii prin durata răspunsului.
function safeEquals(a, b) {
  const bufA = Buffer.from(String(a), 'utf8');
  const bufB = Buffer.from(String(b), 'utf8');
  if (bufA.length !== bufB.length) return false;
  return crypto.timingSafeEqual(bufA, bufB);
}

// Admini autentificați prin Firebase: email verificat din token sau claim admin:true.
// Lista poate fi suprascrisă prin ADMIN_EMAILS (virgulă-separated); implicit fondatorul.
const ADMIN_EMAILS = new Set(
  String(process.env.ADMIN_EMAILS || 'dan.hioara@gmail.com')
    .split(',').map((s) => s.trim().toLowerCase()).filter(Boolean)
);

function requireAdmin(req, res) {
  const provided = req.headers['x-admin-key'];
  if (typeof provided === 'string' && ADMIN_KEY && safeEquals(provided, ADMIN_KEY)) return true;
  if (req.authUserId && (req.isAdminClaim === true ||
      (req.authEmailVerified === true && req.authEmail && ADMIN_EMAILS.has(req.authEmail)))) {
    return true;
  }
  res.status(401).json({ error: 'Admin authentication required' });
  return false;
}

function requireAdminKey(req, res) {
  if (!ADMIN_KEY) {
    res.status(503).json({ error: 'admin endpoints disabled: ADMIN_KEY is not set' });
    return false;
  }
  const provided = req.headers['x-admin-key'];
  if (typeof provided !== 'string' || !safeEquals(provided, ADMIN_KEY)) {
    res.status(401).json({ error: 'Invalid admin key' });
    return false;
  }
  return true;
}

// =============================================
// FIREBASE ADMIN
// =============================================
try {
  const serviceAccountEnv = process.env.FIREBASE_SERVICE_ACCOUNT;
  if (serviceAccountEnv) {
    const serviceAccount = JSON.parse(serviceAccountEnv);
    admin.initializeApp({
      credential: admin.credential.cert(serviceAccount),
    });
    console.log('Firebase Admin initialized from env');
  } else {
    try {
      const serviceAccount = require('./serviceAccountKey.json');
      admin.initializeApp({
        credential: admin.credential.cert(serviceAccount),
      });
      console.log('Firebase Admin initialized from file');
    } catch (e) {
      console.log('No service account file found, push notifications disabled');
    }
  }
} catch (e) {
  console.log('Firebase Admin not initialized - push notifications disabled:', e.message);
}

// =============================================
// DATABASE (PostgreSQL)
// =============================================
const DATABASE_URL =
  process.env.DATABASE_URL ||
  process.env.POSTGRES_URL ||
  'postgres://postgres:postgres@localhost:5432/kinetic';

// Render's managed Postgres requires SSL for external connections; local Postgres doesn't.
function sslConfig(url) {
  if (/sslmode=disable/i.test(url)) return false;
  if (/sslmode=(require|verify-ca|verify-full|no-verify)/i.test(url)) return { rejectUnauthorized: false };
  try {
    const host = new URL(url).hostname;
    if (['localhost', '127.0.0.1', '::1'].includes(host)) return false;
  } catch (_) {}
  return { rejectUnauthorized: false };
}

const pool = new Pool({
  connectionString: DATABASE_URL,
  ssl: sslConfig(DATABASE_URL),
  max: 10,
  idleTimeoutMillis: 30000,
  connectionTimeoutMillis: 10000,
});

// Query helpers
const getRow = async (text, params) => (await pool.query(text, params)).rows[0];
const allRows = async (text, params) => (await pool.query(text, params)).rows;
const runQuery = (text, params) => pool.query(text, params);

// PostgreSQL lowercases unquoted column names (userId -> userid), but the app
// expects camelCase keys (userId, friendId, photoUri, createdAt, ...). Map the
// lowercase forms back to camelCase on every JSON response.
const CAMEL_MAP = {
  userid: 'userId', friendid: 'friendId', createdat: 'createdAt',
  photouri: 'photoUri', fcmtoken: 'fcmToken', totalvolume: 'totalVolume',
  workoutcount: 'workoutCount', lastseen: 'lastSeen', isactive: 'isActive',
  authorid: 'authorId', activitytype: 'activityType', postid: 'postId',
  badgekey: 'badgeKey', awardedat: 'awardedAt',
  currentstreak: 'currentStreak', beststreak: 'bestStreak', lastdate: 'lastDate',
  grupamusculara: 'grupaMusculara', totalweight: 'totalWeight',
  antrenamentuuid: 'antrenamentUuid', numeexercitiu: 'numeExercitiu',
  exerciseid: 'exerciseId',
  settype: 'setType',
  setindex: 'setIndex', greutatekg: 'greutateKg',
  groupname: 'groupName', isdefault: 'isDefault', isfavorite: 'isFavorite',
  usagecount: 'usageCount', updatedat: 'updatedAt',
  periodstart: 'periodStart', periodend: 'periodEnd', isbot: 'isBot',
};
function camelizeJson(v) {
  if (Array.isArray(v)) return v.map(camelizeJson);
  if (v && typeof v === 'object') {
    const out = {};
    for (const [k, val] of Object.entries(v)) out[CAMEL_MAP[k] || k] = camelizeJson(val);
    return out;
  }
  return v;
}

// Express 4 doesn't catch rejected promises from async handlers automatically.
const asyncRoute = (fn) => (req, res, next) => Promise.resolve(fn(req, res, next)).catch(next);

async function waitForDb(retries = 30, delayMs = 3000) {
  for (let i = 1; i <= retries; i++) {
    try {
      await pool.query('SELECT 1');
      console.log('PostgreSQL connection established');
      return;
    } catch (e) {
      if (i === 1) {
        console.log('=== DATABASE DIAGNOSTIC ===');
        if (process.env.DATABASE_URL) {
          console.log('DATABASE_URL: SET');
          try {
            console.log(`DB host: ${new URL(process.env.DATABASE_URL).host}`);
          } catch (_) {}
        } else {
          console.log('DATABASE_URL: NOT SET — falling back to localhost:5432 (fails on Render).');
          console.log('Create a Render Postgres and add its connection string as the DATABASE_URL env var on this service.');
        }
        console.log('=== END DIAGNOSTIC ===');
      }
      console.log(`Waiting for PostgreSQL (attempt ${i}/${retries}): ${e.message}`);
      await new Promise((r) => setTimeout(r, delayMs));
    }
  }
  throw new Error('Could not connect to PostgreSQL after retries. Check the DATABASE_URL env var on Render.');
}

// =============================================
// AUTH MIDDLEWARE
// =============================================
function hashBotToken(token) {
  return crypto.createHash('sha256').update(String(token), 'utf8').digest('hex');
}

async function verifyToken(req, res, next) {
  req.authUserId = null;
  req.isBot = false;
  req.botScopes = [];
  req.authEmail = null;
  req.authEmailVerified = false;
  req.isAdminClaim = false;
  const authHeader = req.headers.authorization;
  if (!authHeader || !authHeader.startsWith('Bearer ')) {
    return next();
  }
  const idToken = authHeader.split('Bearer ')[1].trim();
  try {
    if (idToken.startsWith('bot_')) {
      // Cont de bot: token opac emis de admin, stocat doar ca hash SHA-256.
      const row = await getRow(
        'SELECT botId, scopes FROM bot_tokens WHERE tokenHash = $1 AND revokedAt = 0',
        [hashBotToken(idToken)]
      );
      if (row) {
        req.authUserId = row.botId || row.botid;
        req.isBot = true;
        try { req.botScopes = JSON.parse(row.scopes || '[]'); } catch (_) { req.botScopes = []; }
        runQuery('UPDATE bot_tokens SET lastUsedAt = $1 WHERE tokenHash = $2', [Date.now(), hashBotToken(idToken)]).catch(() => {});
      }
    } else {
      // checkRevoked=true: un cont dezactivat/șters nu mai e autentificat imediat,
      // nu doar la expirarea tokenului (~1h).
      const decoded = await admin.auth().verifyIdToken(idToken, true);
      req.authUserId = decoded.uid;
      req.isBot = decoded.bot === true;
      req.authEmail = typeof decoded.email === 'string' ? decoded.email.toLowerCase() : null;
      req.authEmailVerified = decoded.email_verified === true;
      req.isAdminClaim = decoded.admin === true;
    }
  } catch (e) {
    console.log('Token verification failed:', e.message);
  }
  next();
}

// Un bot poate face doar acțiunile din scope-urile tokenului său. Conturile
// Firebase normale (inclusiv cele cu claim bot) nu sunt limitate aici.
function requireBotScope(scope) {
  return (req, res, next) => {
    if (req.isBot && req.botScopes.length && !req.botScopes.includes(scope)) {
      return res.status(403).json({ error: `Bot token missing scope: ${scope}` });
    }
    next();
  };
}

// Boții nu consumă niciodată resursele scumpe (chei AI) și nu-și șterg singuri contul.
function denyBots(req, res, next) {
  if (req.isBot) return res.status(403).json({ error: 'Bots cannot use this endpoint' });
  next();
}

async function areFriends(a, b) {
  const row = await getRow(
    "SELECT 1 FROM friendships WHERE ((userId = $1 AND friendId = $2) OR (userId = $2 AND friendId = $1)) AND status = 'accepted'",
    [a, b]
  );
  return !!row;
}

function enforceAuth(req, res, next) {
  if (!req.authUserId) {
    return res.status(401).json({ error: 'Authentication required' });
  }
  next();
}

// Verifică că userId-ul din cerere aparține utilizatorului autentificat.
function requireOwnership(req, res, userId) {
  if (!req.authUserId) {
    res.status(401).json({ error: 'Authentication required' });
    return false;
  }
  if (req.authUserId !== userId) {
    res.status(403).json({ error: 'Forbidden: not your data' });
    return false;
  }
  return true;
}

app.use(verifyToken);

// Limită per cont autentificat. Limiter-ul global e doar per IP, deci un atacator
// cu mai multe conturi l-ar ocoli; aici fiecare uid are propriul buget.
// In-memory: suficient pentru o singură instanță (Render). La scalare pe mai multe
// instanțe, mută starea într-un store partajat (Redis).
const USER_RATE_WINDOW_MS = 60 * 1000;
const USER_RATE_MAX = 240;
const userRateBuckets = new Map();

app.use((req, res, next) => {
  const uid = req.authUserId;
  if (!uid) return next();
  const now = Date.now();
  const bucket = userRateBuckets.get(uid);
  if (!bucket || now >= bucket.resetAt) {
    userRateBuckets.set(uid, { count: 1, resetAt: now + USER_RATE_WINDOW_MS });
    if (userRateBuckets.size > 10000) {
      for (const [key, value] of userRateBuckets) {
        if (now >= value.resetAt) userRateBuckets.delete(key);
      }
    }
    return next();
  }
  bucket.count += 1;
  const limit = req.isBot ? 60 : USER_RATE_MAX;
  if (bucket.count > limit) {
    return res.status(429).json({ error: 'Too many requests for this account, slow down' });
  }
  next();
});

// =============================================
// SCHEMA
// =============================================
const SCHEMA_SQL = `
  CREATE TABLE IF NOT EXISTS users (
    id TEXT PRIMARY KEY,
    name TEXT NOT NULL DEFAULT '',
    photoUri TEXT NOT NULL DEFAULT '',
    fcmToken TEXT NOT NULL DEFAULT '',
    totalVolume DOUBLE PRECISION NOT NULL DEFAULT 0,
    workoutCount BIGINT NOT NULL DEFAULT 0,
    lastSeen BIGINT NOT NULL DEFAULT 0,
    createdAt BIGINT NOT NULL DEFAULT 0,
    isActive INTEGER NOT NULL DEFAULT 0
  );
  CREATE INDEX IF NOT EXISTS idx_users_name ON users(name);

  CREATE TABLE IF NOT EXISTS friendships (
    id SERIAL PRIMARY KEY,
    userId TEXT NOT NULL,
    friendId TEXT NOT NULL,
    status TEXT NOT NULL DEFAULT 'pending',
    createdAt BIGINT NOT NULL DEFAULT 0,
    UNIQUE(userId, friendId)
  );
  CREATE INDEX IF NOT EXISTS idx_friends_user ON friendships(userId);
  CREATE INDEX IF NOT EXISTS idx_friends_friend ON friendships(friendId);

  CREATE TABLE IF NOT EXISTS feed_posts (
    id SERIAL PRIMARY KEY,
    authorId TEXT NOT NULL,
    content TEXT NOT NULL DEFAULT '',
    activityType TEXT NOT NULL DEFAULT 'post',
    createdAt BIGINT NOT NULL DEFAULT 0
  );
  CREATE INDEX IF NOT EXISTS idx_posts_author ON feed_posts(authorId);
  CREATE INDEX IF NOT EXISTS idx_posts_created ON feed_posts(createdAt DESC);

  CREATE TABLE IF NOT EXISTS comments (
    id SERIAL PRIMARY KEY,
    postId BIGINT NOT NULL,
    authorId TEXT NOT NULL,
    content TEXT NOT NULL DEFAULT '',
    createdAt BIGINT NOT NULL DEFAULT 0
  );
  CREATE INDEX IF NOT EXISTS idx_comments_post ON comments(postId);

  CREATE TABLE IF NOT EXISTS likes (
    id SERIAL PRIMARY KEY,
    postId BIGINT NOT NULL,
    userId TEXT NOT NULL,
    createdAt BIGINT NOT NULL DEFAULT 0,
    UNIQUE(postId, userId)
  );
  CREATE INDEX IF NOT EXISTS idx_likes_post ON likes(postId);

  CREATE TABLE IF NOT EXISTS leaderboard_entries (
    id SERIAL PRIMARY KEY,
    userId TEXT NOT NULL,
    metric TEXT NOT NULL,
    value DOUBLE PRECISION NOT NULL DEFAULT 0,
    periodStart BIGINT NOT NULL DEFAULT 0,
    periodEnd BIGINT NOT NULL DEFAULT 0,
    UNIQUE(userId, metric, periodStart)
  );
  CREATE INDEX IF NOT EXISTS idx_lb_metric ON leaderboard_entries(metric, value DESC);

  CREATE TABLE IF NOT EXISTS badges (
    key TEXT PRIMARY KEY,
    title TEXT NOT NULL DEFAULT '',
    description TEXT NOT NULL DEFAULT '',
    icon TEXT NOT NULL DEFAULT ''
  );

  CREATE TABLE IF NOT EXISTS user_badges (
    id SERIAL PRIMARY KEY,
    userId TEXT NOT NULL,
    badgeKey TEXT NOT NULL,
    awardedAt BIGINT NOT NULL DEFAULT 0,
    UNIQUE(userId, badgeKey)
  );
  CREATE INDEX IF NOT EXISTS idx_ub_user ON user_badges(userId);

  CREATE TABLE IF NOT EXISTS streaks (
    userId TEXT PRIMARY KEY,
    currentStreak BIGINT NOT NULL DEFAULT 0,
    bestStreak BIGINT NOT NULL DEFAULT 0,
    lastDate BIGINT NOT NULL DEFAULT 0
  );

  CREATE TABLE IF NOT EXISTS challenges (
    id TEXT PRIMARY KEY,
    slug TEXT NOT NULL DEFAULT '',
    exerciseId TEXT NOT NULL DEFAULT '',
    exerciseName TEXT NOT NULL DEFAULT '',
    targetReps INTEGER NOT NULL DEFAULT 100,
    weekStartMs BIGINT NOT NULL DEFAULT 0,
    weekEndMs BIGINT NOT NULL DEFAULT 0,
    createdAt BIGINT NOT NULL DEFAULT 0
  );

  CREATE TABLE IF NOT EXISTS challenge_entries (
    userId TEXT NOT NULL,
    challengeId TEXT NOT NULL,
    totalReps BIGINT NOT NULL DEFAULT 0,
    updatedAt BIGINT NOT NULL DEFAULT 0,
    PRIMARY KEY (userId, challengeId)
  );
  CREATE INDEX IF NOT EXISTS idx_ch_entry ON challenge_entries(challengeId, totalReps DESC);

  CREATE TABLE IF NOT EXISTS sync_antrenamente (
    uuid TEXT PRIMARY KEY,
    userId TEXT NOT NULL,
    grupaMusculara TEXT NOT NULL DEFAULT '',
    data BIGINT NOT NULL DEFAULT 0,
    notes TEXT NOT NULL DEFAULT '',
    totalWeight DOUBLE PRECISION NOT NULL DEFAULT 0,
    updatedAt BIGINT NOT NULL DEFAULT 0
  );
  CREATE INDEX IF NOT EXISTS idx_sync_antren_user ON sync_antrenamente(userId);

  CREATE TABLE IF NOT EXISTS sync_exercitii (
    uuid TEXT PRIMARY KEY,
    antrenamentUuid TEXT NOT NULL DEFAULT '',
    numeExercitiu TEXT NOT NULL DEFAULT '',
    exerciseId TEXT NOT NULL DEFAULT '',
    setIndex BIGINT NOT NULL DEFAULT 0,
    greutateKg DOUBLE PRECISION NOT NULL DEFAULT 0,
    repetari BIGINT NOT NULL DEFAULT 0,
    setType TEXT NOT NULL DEFAULT 'working',
    rpe BIGINT NOT NULL DEFAULT 0,
    notes TEXT NOT NULL DEFAULT '',
    updatedAt BIGINT NOT NULL DEFAULT 0
  );
  CREATE INDEX IF NOT EXISTS idx_sync_exerc_user ON sync_exercitii(antrenamentUuid);

  CREATE TABLE IF NOT EXISTS sync_exercises (
    uuid TEXT PRIMARY KEY,
    name TEXT NOT NULL DEFAULT '',
    groupName TEXT NOT NULL DEFAULT '',
    equipment TEXT NOT NULL DEFAULT '',
    exerciseId TEXT NOT NULL DEFAULT '',
    isDefault INTEGER NOT NULL DEFAULT 1,
    isFavorite INTEGER NOT NULL DEFAULT 0,
    usageCount BIGINT NOT NULL DEFAULT 0,
    updatedAt BIGINT NOT NULL DEFAULT 0
  );

  CREATE TABLE IF NOT EXISTS sync_templates (
    uuid TEXT PRIMARY KEY,
    userId TEXT NOT NULL,
    name TEXT NOT NULL DEFAULT '',
    updatedAt BIGINT NOT NULL DEFAULT 0
  );
  CREATE INDEX IF NOT EXISTS idx_sync_templ_user ON sync_templates(userId);

  CREATE TABLE IF NOT EXISTS sync_template_exercises (
    uuid TEXT PRIMARY KEY,
    templateUuid TEXT NOT NULL DEFAULT '',
    exerciseName TEXT NOT NULL DEFAULT '',
    exerciseId TEXT NOT NULL DEFAULT '',
    groupName TEXT NOT NULL DEFAULT '',
    updatedAt BIGINT NOT NULL DEFAULT 0
  );
  CREATE INDEX IF NOT EXISTS idx_sync_templ_ex ON sync_template_exercises(templateUuid);

  CREATE TABLE IF NOT EXISTS sync_personal_records (
    uuid TEXT PRIMARY KEY,
    userId TEXT NOT NULL,
    exerciseName TEXT NOT NULL DEFAULT '',
    exerciseId TEXT NOT NULL DEFAULT '',
    weight DOUBLE PRECISION NOT NULL DEFAULT 0,
    reps BIGINT NOT NULL DEFAULT 0,
    volume DOUBLE PRECISION NOT NULL DEFAULT 0,
    date BIGINT NOT NULL DEFAULT 0,
    updatedAt BIGINT NOT NULL DEFAULT 0
  );
  CREATE INDEX IF NOT EXISTS idx_sync_pr_user ON sync_personal_records(userId);

  CREATE TABLE IF NOT EXISTS sync_muscle_recovery (
    uuid TEXT PRIMARY KEY,
    userId TEXT NOT NULL DEFAULT '',
    grupaMusculara TEXT NOT NULL DEFAULT '',
    level DOUBLE PRECISION NOT NULL DEFAULT 0,
    lastUpdated BIGINT NOT NULL DEFAULT 0,
    updatedAt BIGINT NOT NULL DEFAULT 0
  );

  CREATE TABLE IF NOT EXISTS sync_exercise_metadata (
    uuid TEXT PRIMARY KEY,
    userId TEXT NOT NULL DEFAULT '',
    exerciseName TEXT NOT NULL DEFAULT '',
    exerciseId TEXT NOT NULL DEFAULT '',
    grupaMusculara TEXT NOT NULL DEFAULT '',
    isFavorite INTEGER NOT NULL DEFAULT 0,
    isCustom INTEGER NOT NULL DEFAULT 0,
    updatedAt BIGINT NOT NULL DEFAULT 0
  );

  CREATE TABLE IF NOT EXISTS sync_biometric_entries (
    uuid TEXT PRIMARY KEY,
    userId TEXT NOT NULL,
    timestamp BIGINT NOT NULL DEFAULT 0,
    weightKg DOUBLE PRECISION NOT NULL DEFAULT 0,
    bodyFatPercent DOUBLE PRECISION NOT NULL DEFAULT 0,
    waistCm DOUBLE PRECISION NOT NULL DEFAULT 0,
    hipsCm DOUBLE PRECISION NOT NULL DEFAULT 0,
    thighsCm DOUBLE PRECISION NOT NULL DEFAULT 0,
    chestCm DOUBLE PRECISION NOT NULL DEFAULT 0,
    armsCm DOUBLE PRECISION NOT NULL DEFAULT 0,
    notes TEXT NOT NULL DEFAULT '',
    updatedAt BIGINT NOT NULL DEFAULT 0
  );
  CREATE INDEX IF NOT EXISTS idx_sync_bio_user ON sync_biometric_entries(userId);

  CREATE TABLE IF NOT EXISTS sync_food_entries (
    uuid TEXT PRIMARY KEY,
    userId TEXT NOT NULL,
    barcode TEXT NOT NULL DEFAULT '',
    name TEXT NOT NULL DEFAULT '',
    brand TEXT NOT NULL DEFAULT '',
    mealType TEXT NOT NULL DEFAULT 'snack',
    servingSize DOUBLE PRECISION NOT NULL DEFAULT 100,
    servingUnit TEXT NOT NULL DEFAULT 'g',
    calories DOUBLE PRECISION NOT NULL DEFAULT 0,
    proteinG DOUBLE PRECISION NOT NULL DEFAULT 0,
    carbsG DOUBLE PRECISION NOT NULL DEFAULT 0,
    fatG DOUBLE PRECISION NOT NULL DEFAULT 0,
    fiberG DOUBLE PRECISION NOT NULL DEFAULT 0,
    timestamp BIGINT NOT NULL DEFAULT 0,
    updatedAt BIGINT NOT NULL DEFAULT 0
  );
  CREATE INDEX IF NOT EXISTS idx_sync_food_user ON sync_food_entries(userId);

  CREATE TABLE IF NOT EXISTS sync_cardio_routes (
    uuid TEXT PRIMARY KEY,
    userId TEXT NOT NULL,
    name TEXT NOT NULL DEFAULT '',
    routePoints TEXT NOT NULL DEFAULT '',
    distanceKm DOUBLE PRECISION NOT NULL DEFAULT 0,
    durationMs BIGINT NOT NULL DEFAULT 0,
    avgSpeedKmh DOUBLE PRECISION NOT NULL DEFAULT 0,
    avgPaceMinKm DOUBLE PRECISION NOT NULL DEFAULT 0,
    caloriesBurned DOUBLE PRECISION NOT NULL DEFAULT 0,
    startTime BIGINT NOT NULL DEFAULT 0,
    endTime BIGINT NOT NULL DEFAULT 0,
    activityType TEXT NOT NULL DEFAULT 'running',
    updatedAt BIGINT NOT NULL DEFAULT 0
  );
  CREATE INDEX IF NOT EXISTS idx_sync_cardio_user ON sync_cardio_routes(userId);

  CREATE TABLE IF NOT EXISTS sync_rest_days (
    uuid TEXT PRIMARY KEY,
    userId TEXT NOT NULL,
    date BIGINT NOT NULL DEFAULT 0,
    type TEXT NOT NULL DEFAULT 'rest',
    notes TEXT NOT NULL DEFAULT '',
    activities TEXT NOT NULL DEFAULT '',
    completed INTEGER NOT NULL DEFAULT 0,
    updatedAt BIGINT NOT NULL DEFAULT 0
  );
  CREATE INDEX IF NOT EXISTS idx_sync_rest_user ON sync_rest_days(userId);

  CREATE TABLE IF NOT EXISTS sync_ai_chat_history (
    uuid TEXT PRIMARY KEY,
    userId TEXT NOT NULL,
    sessionId BIGINT NOT NULL DEFAULT 0,
    role TEXT NOT NULL DEFAULT '',
    message TEXT NOT NULL DEFAULT '',
    timestamp BIGINT NOT NULL DEFAULT 0,
    updatedAt BIGINT NOT NULL DEFAULT 0
  );
  CREATE INDEX IF NOT EXISTS idx_sync_chat_user ON sync_ai_chat_history(userId);

  CREATE TABLE IF NOT EXISTS sync_subscriptions (
    uuid TEXT PRIMARY KEY,
    userId TEXT NOT NULL,
    provider TEXT NOT NULL DEFAULT 'stripe',
    subscriptionId TEXT NOT NULL DEFAULT '',
    planId TEXT NOT NULL DEFAULT '',
    status TEXT NOT NULL DEFAULT 'inactive',
    currentPeriodEnd BIGINT NOT NULL DEFAULT 0,
    createdAt BIGINT NOT NULL DEFAULT 0,
    updatedAt BIGINT NOT NULL DEFAULT 0
  );
  CREATE INDEX IF NOT EXISTS idx_sync_sub_user ON sync_subscriptions(userId);
`;

// Versiunea de schemă. La prima rulare (sau dacă schema e veche/incompatibilă — de ex.
// coloane cu ghilimele dintr-o migrare anterioară), tabelele Kinetic se reconstruiesc
// curat. După prima migrare reușită, guard-ul schema_meta previne orice DROP ulterior,
// deci datele reale nu se pierd niciodată la restarts/deploy-uri.
const SCHEMA_VERSION = 'kinetic-schema-v1';
const SCHEMA_TABLES = [...SCHEMA_SQL.matchAll(/CREATE TABLE IF NOT EXISTS (\w+)/g)].map((m) => m[1]);

async function migrateSchema() {
  await pool.query('CREATE TABLE IF NOT EXISTS schema_meta (key TEXT PRIMARY KEY, value TEXT NOT NULL)');
  const existing = await getRow('SELECT value FROM schema_meta WHERE key = $1', ['schema_version']);
  if (existing && existing.value === SCHEMA_VERSION) return;

  for (const t of SCHEMA_TABLES) {
    await pool.query('DROP TABLE IF EXISTS "' + t + '" CASCADE');
  }
  await pool.query(SCHEMA_SQL);
  await pool.query(
    'INSERT INTO schema_meta (key, value) VALUES ($1, $2) ON CONFLICT (key) DO UPDATE SET value = EXCLUDED.value',
    ['schema_version', SCHEMA_VERSION]
  );
  console.log(`Kinetic schema migrated to ${SCHEMA_VERSION}`);
}

// Adaugă coloane noi pe tabele existente, idempotent (fără a goli datele).
// NU schimbă SCHEMA_VERSION — acea versiune e păstrată pentru a nu declanșa DROP-urile.
const SAFE_SQL_IDENTIFIER = /^[a-zA-Z_][a-zA-Z0-9_]*$/;

async function ensureColumn(table, column, definition) {
  // Defense in depth: numele de tabelă/coloană ajung în SQL prin interpolare.
  // Sunt constante în cod, dar refuzăm orice identificator neobișnuit.
  if (!SAFE_SQL_IDENTIFIER.test(table) || !SAFE_SQL_IDENTIFIER.test(column)) {
    console.error(`ensureColumn: refused unsafe identifier ${table}.${column}`);
    return;
  }
  try {
    await pool.query(`ALTER TABLE \"${table}\" ADD COLUMN IF NOT EXISTS ${column} ${definition}`);
  } catch (e) {
    // Column already exists or other non-fatal error — skip silently
    const msg = e.message || '';
    if (msg.includes('already exists') || msg.includes('duplicate column')) {
      // fine, skip
    } else {
      console.error(`ensureColumn ${table}.${column}:`, msg);
    }
  }
}

const SEED_BADGES = [
  { key: 'first_workout', title: 'First Workout', description: 'Completed your first workout', icon: '🏋️' },
  { key: '7day_streak', title: '7-Day Streak', description: 'Trained 7 days in a row', icon: '🔥' },
  { key: '30day_streak', title: '30-Day Streak', description: 'Trained 30 days in a row', icon: '🔥' },
  { key: 'pr_machine', title: 'PR Machine', description: 'Set 10 personal records', icon: '🏆' },
  { key: 'century_club', title: 'Century Club', description: 'Logged 100 workouts', icon: '💯' },
  { key: 'social_butterfly', title: 'Social Butterfly', description: 'Added 10 friends', icon: '🦋' },
  { key: 'helping_hand', title: 'Helping Hand', description: 'Commented on 10 posts', icon: '🤝' },
  { key: '1000kg_club', title: '1000kg Club', description: 'Lifted 1000kg total in one session', icon: '💪' },
  { key: 'challenge_winner', title: 'Challenge Winner', description: 'Won the weekly challenge', icon: '🏆' },
];

// Columns that store numbers — used to coerce missing sync values to 0 instead of ''.
let numericColumns = new Set();

async function loadNumericColumns() {
  const { rows } = await pool.query(`
    SELECT table_name, column_name FROM information_schema.columns
    WHERE table_schema = 'public'
      AND data_type IN ('smallint','integer','bigint','real','double precision','numeric','decimal')
  `);
  numericColumns = new Set(rows.map((r) => `${r.table_name}.${r.column_name}`));
}

async function seedBadges() {
  for (const b of SEED_BADGES) {
    await runQuery(
      'INSERT INTO badges (key, title, description, icon) VALUES ($1, $2, $3, $4) ON CONFLICT (key) DO NOTHING',
      [b.key, b.title, b.description, b.icon]
    );
  }
}

// =============================================
// HEALTH CHECK
// =============================================
app.get('/health', asyncRoute(async (_req, res) => {
  try {
    await pool.query('SELECT 1');
    res.json({ status: 'healthy', uptime: process.uptime() });
  } catch (e) {
    res.status(503).json({ status: 'unhealthy', error: e.message });
  }
}));

// =============================================
// FOOD VISION — cheile Gemini/Groq rămân pe server
// =============================================
// Clientul trimite doar poza (base64) + token Firebase; nicio cheie de provider
// nu mai ajunge în APK. Se încearcă Groq (free, multimodal), apoi Gemini.
// Limitele sunt pe CONT, nu pe IP: cheile Gemini/Groq sunt ale noastre, deci un
// utilizator autentificat nu trebuie să poată arde bugetul de pe o rețea partajată
// (sau invers, doi utilizatori pe același IP nu trebuie să împartă cota).
const VISION_FREE_DAILY_SCANS = sanitizeInt(process.env.VISION_FREE_DAILY_SCANS, 10, 1, 500);
const VISION_PREMIUM_DAILY_SCANS = sanitizeInt(process.env.VISION_PREMIUM_DAILY_SCANS, 50, 1, 2000);
// Circuit breaker global: protejează factura/providerul chiar dacă apar conturi noi în buclă.
const VISION_GLOBAL_DAILY_SCANS = sanitizeInt(process.env.VISION_GLOBAL_DAILY_SCANS, 5000, 1, 100000);
const VISION_CACHE_TTL_MS = 30 * 24 * 60 * 60 * 1000;
// Se incrementează când se schimbă foodPrompt(), ca estimările vechi să nu fie refolosite.
const VISION_PROMPT_VERSION = 'v1';

const ipKeyGenerator = typeof rateLimit.ipKeyGenerator === 'function'
  ? rateLimit.ipKeyGenerator
  : (ip) => ip;

const visionLimiter = rateLimit({
  windowMs: 60 * 60 * 1000,
  max: 40,
  standardHeaders: true,
  legacyHeaders: false,
  // Rulează după enforceAuth, deci cheia principală e contul; IP-ul rămâne fallback.
  keyGenerator: (req) => req.authUserId || ipKeyGenerator(req.ip),
  message: { error: 'Too many scans, try again later' },
});

// Tabelele de cost NU intră în SCHEMA_SQL: migrateSchema() face DROP la orice
// schimbare de SCHEMA_VERSION, iar cota/cache-ul nu trebuie pierdute la deploy.
async function ensureVisionTables() {
  await pool.query(`
    CREATE TABLE IF NOT EXISTS vision_quota (
      userId TEXT NOT NULL,
      day TEXT NOT NULL,
      scans INTEGER NOT NULL DEFAULT 0,
      updatedAt BIGINT NOT NULL DEFAULT 0,
      PRIMARY KEY (userId, day)
    );
    CREATE TABLE IF NOT EXISTS vision_cache (
      imageHash TEXT NOT NULL,
      userId TEXT NOT NULL,
      lang TEXT NOT NULL DEFAULT 'ro',
      payload TEXT NOT NULL,
      createdAt BIGINT NOT NULL DEFAULT 0,
      lastHitAt BIGINT NOT NULL DEFAULT 0,
      hits INTEGER NOT NULL DEFAULT 0,
      PRIMARY KEY (imageHash, userId, lang)
    );
    CREATE INDEX IF NOT EXISTS idx_vision_cache_user ON vision_cache(userId);
    CREATE INDEX IF NOT EXISTS idx_vision_quota_day ON vision_quota(day);
  `);
}

// „Ziua" de cotă e UTC (serverul nu cunoaște fusul clientului); resetAt e miezul nopții UTC.
function visionDayKey(date = new Date()) {
  return date.toISOString().slice(0, 10);
}

function visionResetAt() {
  const d = new Date();
  d.setUTCHours(24, 0, 0, 0);
  return d.getTime();
}

async function isVisionPremium(userId) {
  const row = await getRow(
    `SELECT 1 AS ok FROM sync_subscriptions
     WHERE userId = $1 AND LOWER(status) = 'active' AND currentPeriodEnd > $2 LIMIT 1`,
    [userId, Date.now()]
  );
  return !!row;
}

async function getVisionQuota(userId) {
  const day = visionDayKey();
  const [own, global] = await Promise.all([
    getRow('SELECT scans FROM vision_quota WHERE userId = $1 AND day = $2', [userId, day]),
    getRow('SELECT COALESCE(SUM(scans), 0)::int AS scans FROM vision_quota WHERE day = $1', [day]),
  ]);
  const premium = await isVisionPremium(userId);
  const limit = premium ? VISION_PREMIUM_DAILY_SCANS : VISION_FREE_DAILY_SCANS;
  const used = own ? own.scans : 0;
  return {
    day,
    used,
    limit,
    remaining: Math.max(0, limit - used),
    globalUsed: global ? global.scans : 0,
    premium,
  };
}

async function enforceVisionQuota(req, res, next) {
  try {
    const userId = req.authUserId;
    if (!userId) return res.status(401).json({ error: 'Authentication required' });
    const quota = await getVisionQuota(userId);
    if (quota.used >= quota.limit) {
      return res.status(429).json({
        error: 'quota_exceeded',
        limit: quota.limit,
        used: quota.used,
        remaining: 0,
        resetAt: visionResetAt(),
      });
    }
    if (quota.globalUsed >= VISION_GLOBAL_DAILY_SCANS) {
      return res.status(429).json({
        error: 'vision_budget_exhausted',
        remaining: 0,
        resetAt: visionResetAt(),
      });
    }
    req.visionQuota = quota;
    res.set('X-Scan-Remaining', String(quota.remaining));
    next();
  } catch (e) {
    next(e);
  }
}

// Hash pe octeții imaginii (deja comprimată de client) + limbă + versiune prompt.
// Aceeași farfurie fotografiată din aceeași poză => zero apeluri la provider.
function visionImageHash(imageBase64, lang) {
  return crypto.createHash('sha256')
    .update(VISION_PROMPT_VERSION).update('|')
    .update(lang || 'ro').update('|')
    .update(imageBase64)
    .digest('hex');
}

async function readVisionCache(hash, userId, lang) {
  const row = await getRow(
    'SELECT payload FROM vision_cache WHERE imageHash = $1 AND userId = $2 AND lang = $3 AND createdAt > $4',
    [hash, userId, lang, Date.now() - VISION_CACHE_TTL_MS]
  );
  if (!row) return null;
  try {
    const parsed = JSON.parse(row.payload);
    runQuery(
      'UPDATE vision_cache SET hits = hits + 1, lastHitAt = $1 WHERE imageHash = $2 AND userId = $3 AND lang = $4',
      [Date.now(), hash, userId, lang]
    ).catch(() => {});
    return parsed;
  } catch (_) {
    return null;
  }
}

async function saveVisionCache(hash, userId, lang, result) {
  try {
    await runQuery(
      `INSERT INTO vision_cache (imageHash, userId, lang, payload, createdAt, lastHitAt, hits)
       VALUES ($1, $2, $3, $4, $5, 0, 0)
       ON CONFLICT (imageHash, userId, lang) DO UPDATE SET
         payload = EXCLUDED.payload, createdAt = EXCLUDED.createdAt`,
      [hash, userId, lang, JSON.stringify(result), Date.now()]
    );
  } catch (e) {
    // Cache-ul e o optimizare: un eșec de scriere nu trebuie să strice răspunsul.
    console.log('vision cache write failed:', e.message);
  }
}

async function bumpVisionQuota(userId, day) {
  await runQuery(
    `INSERT INTO vision_quota (userId, day, scans, updatedAt) VALUES ($1, $2, 1, $3)
     ON CONFLICT (userId, day) DO UPDATE SET
       scans = vision_quota.scans + 1, updatedAt = EXCLUDED.updatedAt`,
    [userId, day, Date.now()]
  );
  const row = await getRow('SELECT scans FROM vision_quota WHERE userId = $1 AND day = $2', [userId, day]);
  return row ? row.scans : 0;
}

const VISION_GROQ_MODEL = process.env.GROQ_VISION_MODEL || 'qwen/qwen3.8-27b';
const VISION_GEMINI_MODELS = ['gemini-2.5-flash', 'gemini-flash-latest', 'gemini-3.8-flash'];
const VISION_FALLBACK_CODES = [404, 429, 500, 502, 503, 504];

function foodPrompt(lang) {
  return 'You are a nutritionist. Analyze this food photo and estimate nutrition for the visible portion. ' +
    'Reply with STRICT JSON only, no markdown, no extra text: ' +
    '{"name":"<short dish name in ' + lang + '>","serving_g":<grams number>,"calories":<kcal number>,' +
    '"protein_g":<number>,"carbs_g":<number>,"fat_g":<number>,"fiber_g":<number>,"confidence":<0-1 number>}. ' +
    'Be realistic, prefer slightly conservative portions.';
}

function clampNum(value, min, max) {
  const n = Number(value);
  if (!Number.isFinite(n)) return min;
  return Math.max(min, Math.min(max, n));
}

function parseVisionText(raw) {
  const text = String(raw || '');
  const start = text.indexOf('{');
  const end = text.lastIndexOf('}');
  if (start < 0 || end <= start) throw new Error('bad_json');
  const json = text.slice(start, end + 1);
  const str = (key) => {
    const m = new RegExp('"' + key + '"\\s*:\\s*"([^"]*)"').exec(json);
    return m ? m[1] : '';
  };
  const num = (key) => {
    const m = new RegExp('"' + key + '"\\s*:\\s*(-?[0-9]+(?:\\.[0-9]+)?)').exec(json);
    return m ? parseFloat(m[1]) : 0;
  };
  return {
    name: str('name') || 'Masă scanată',
    servingG: clampNum(num('serving_g'), 0, 5000),
    calories: clampNum(num('calories'), 0, 10000),
    proteinG: clampNum(num('protein_g'), 0, 1000),
    carbsG: clampNum(num('carbs_g'), 0, 1000),
    fatG: clampNum(num('fat_g'), 0, 1000),
    fiberG: clampNum(num('fiber_g'), 0, 500),
    confidence: clampNum(num('confidence'), 0, 1),
  };
}

async function fetchWithTimeout(url, options, timeoutMs = 60000) {
  const controller = new AbortController();
  const timer = setTimeout(() => controller.abort(), timeoutMs);
  try {
    return await fetch(url, { ...options, signal: controller.signal });
  } finally {
    clearTimeout(timer);
  }
}

async function analyzeFoodWithGroq(imageB64, lang) {
  const body = {
    model: VISION_GROQ_MODEL,
    messages: [{
      role: 'user',
      content: [
        { type: 'text', text: foodPrompt(lang) },
        { type: 'image_url', image_url: { url: 'data:image/jpeg;base64,' + imageB64 } },
      ],
    }],
    temperature: 0.2,
    max_completion_tokens: 1024,
    response_format: { type: 'json_object' },
    stream: false,
  };
  const resp = await fetchWithTimeout('https://api.groq.com/openai/v1/chat/completions', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      Authorization: 'Bearer ' + process.env.GROQ_API_KEY,
    },
    body: JSON.stringify(body),
  });
  const text = await resp.text();
  if (!resp.ok) throw new Error('groq_http_' + resp.status);
  const parsed = JSON.parse(text);
  const content = parsed?.choices?.[0]?.message?.content || text;
  return { ...parseVisionText(content), source: 'groq' };
}

async function analyzeFoodWithGemini(imageB64, lang) {
  const body = {
    contents: [{
      parts: [
        { text: foodPrompt(lang) },
        { inline_data: { mime_type: 'image/jpeg', data: imageB64 } },
      ],
    }],
    generationConfig: { temperature: 0.2, maxOutputTokens: 512 },
  };
  let lastCode = 0;
  for (const model of VISION_GEMINI_MODELS) {
    const resp = await fetchWithTimeout(
      'https://generativelanguage.googleapis.com/v1beta/models/' + model +
        ':generateContent?key=' + process.env.GEMINI_API_KEY,
      {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(body),
      }
    );
    if (VISION_FALLBACK_CODES.includes(resp.status)) {
      lastCode = resp.status;
      continue;
    }
    const text = await resp.text();
    if (!resp.ok) throw new Error('gemini_http_' + resp.status);
    const parsed = JSON.parse(text);
    const content = parsed?.candidates?.[0]?.content?.parts?.[0]?.text || '';
    return { ...parseVisionText(content), source: 'gemini' };
  }
  throw new Error('gemini_http_' + lastCode);
}

app.post('/vision/food', enforceAuth, denyBots, visionLimiter, enforceVisionQuota, asyncRoute(async (req, res) => {
  const rawImage = typeof req.body?.image === 'string' ? req.body.image : '';
  const image = rawImage.replace(/^data:image\/[a-z]+;base64,/, '');
  if (!image) return res.status(400).json({ error: 'image required' });
  if (image.length > 6000000) return res.status(413).json({ error: 'image too large' });

  const lang = (sanitizeString(req.body?.lang || 'ro').slice(0, 5) || 'ro');
  const quota = req.visionQuota;
  const hash = visionImageHash(image, lang);

  // Aceeași poză + aceeași limbă: răspuns din cache, fără cost și fără consum de cotă.
  const cached = await readVisionCache(hash, req.authUserId, lang);
  if (cached) {
    return res.json({
      ...cached,
      cached: true,
      imageHash: hash,
      remaining: quota.remaining,
    });
  }

  const hasGroq = !!process.env.GROQ_API_KEY;
  const hasGemini = !!process.env.GEMINI_API_KEY;
  if (!hasGroq && !hasGemini) {
    return res.status(503).json({ error: 'vision_not_configured' });
  }

  const failures = [];
  let result = null;
  if (hasGroq) {
    try {
      result = await analyzeFoodWithGroq(image, lang);
    } catch (e) {
      failures.push('groq: ' + e.message);
    }
  }
  if (!result && hasGemini) {
    try {
      result = await analyzeFoodWithGemini(image, lang);
    } catch (e) {
      failures.push('gemini: ' + e.message);
    }
  }
  if (!result) {
    console.log('Vision analysis failed:', failures.join(' | '));
    return res.status(502).json({ error: 'vision_failed' });
  }

  // Costul se înregistrează doar după un răspuns valid al providerului.
  await saveVisionCache(hash, req.authUserId, lang, result);
  const usedAfter = await bumpVisionQuota(req.authUserId, quota.day);
  const remaining = Math.max(0, quota.limit - usedAfter);
  res.set('X-Scan-Remaining', String(remaining));
  return res.json({
    ...result,
    cached: false,
    imageHash: hash,
    remaining,
    dailyLimit: quota.limit,
  });
}));

// Corecțiile utilizatorului intră în cache: următoarea scanare a aceleiași poze
// întoarce valorile corectate, nu estimarea inițială a providerului.
app.post('/vision/feedback', enforceAuth, denyBots, asyncRoute(async (req, res) => {
  const hash = sanitizeId(req.body?.imageHash || '');
  const lang = (sanitizeString(req.body?.lang || 'ro').slice(0, 5) || 'ro');
  if (!hash) return res.status(400).json({ error: 'imageHash required' });
  const num = (value, min, max) => {
    const n = Number(value);
    if (!Number.isFinite(n)) return 0;
    return Math.max(min, Math.min(max, n));
  };
  const corrected = {
    name: sanitizeString(req.body?.name || ''),
    servingG: num(req.body?.servingG, 0, 5000),
    calories: num(req.body?.calories, 0, 10000),
    proteinG: num(req.body?.proteinG, 0, 1000),
    carbsG: num(req.body?.carbsG, 0, 1000),
    fatG: num(req.body?.fatG, 0, 1000),
    confidence: 1,
    corrected: true,
  };
  const row = await getRow(
    'SELECT payload FROM vision_cache WHERE imageHash = $1 AND userId = $2 AND lang = $3',
    [hash, req.authUserId, lang]
  );
  if (!row) return res.status(404).json({ error: 'not_found' });
  let merged = {};
  try { merged = JSON.parse(row.payload || '{}'); } catch (_) { merged = {}; }
  merged = { ...merged, ...corrected };
  await runQuery(
    'UPDATE vision_cache SET payload = $1, lastHitAt = $2 WHERE imageHash = $3 AND userId = $4 AND lang = $5',
    [JSON.stringify(merged), Date.now(), hash, req.authUserId, lang]
  );
  res.json({ success: true, corrected: merged });
}));

// Vizibilitate operațională: câte scanări/cache hit-uri pe zi (protejat cu X-Admin-Key).
app.get('/vision/stats', asyncRoute(async (req, res) => {
  if (requireAdmin(req, res) !== true) return;
  const day = visionDayKey();
  const [quota, cache] = await Promise.all([
    getRow('SELECT COALESCE(SUM(scans), 0)::int AS scans, COUNT(*)::int AS users FROM vision_quota WHERE day = $1', [day]),
    getRow('SELECT COUNT(*)::int AS entries, COALESCE(SUM(hits), 0)::int AS hits FROM vision_cache WHERE createdAt > $1', [Date.now() - VISION_CACHE_TTL_MS]),
  ]);
  res.json({
    day,
    scans: quota ? quota.scans : 0,
    users: quota ? quota.users : 0,
    globalLimit: VISION_GLOBAL_DAILY_SCANS,
    freeLimit: VISION_FREE_DAILY_SCANS,
    premiumLimit: VISION_PREMIUM_DAILY_SCANS,
    cacheEntries: cache ? cache.entries : 0,
    cacheHits: cache ? cache.hits : 0,
    resetAt: visionResetAt(),
  });
}));

// =============================================
// USERS
// =============================================

// =============================================
// POZE DE PROFIL — scriere doar prin server
// =============================================
// Cheia `anon` a Supabase ajunge în APK, deci dacă bucket-ul ar accepta scrieri
// de la clienți, oricine ar putea suprascrie poza altui utilizator. Upload-ul
// trece acum pe aici: identitatea vine din token-ul Firebase (req.authUserId),
// nu din body, iar în Storage scrie cheia `service_role`, singura care ocolește
// RLS. Citirea rămâne publică — URL-ul din răspuns e cel folosit de feed/clasament.
const SUPABASE_URL = String(process.env.SUPABASE_URL || '').trim().replace(/\/+$/, '');
const SUPABASE_SERVICE_ROLE_KEY = String(process.env.SUPABASE_SERVICE_ROLE_KEY || '').trim();
const PROFILE_PHOTO_BUCKET = String(process.env.SUPABASE_PHOTO_BUCKET || 'profile_photos').trim();
const PROFILE_PHOTO_MAX_BYTES = 4 * 1024 * 1024;

function profilePhotoObjectPath(userId) {
  return `${SUPABASE_URL}/storage/v1/object/${PROFILE_PHOTO_BUCKET}/${encodeURIComponent(userId)}.jpg`;
}

function profilePhotoPublicPath(userId) {
  return `${SUPABASE_URL}/storage/v1/object/public/${PROFILE_PHOTO_BUCKET}/${encodeURIComponent(userId)}.jpg`;
}

function supabaseStorageConfigured() {
  return Boolean(SUPABASE_URL && SUPABASE_SERVICE_ROLE_KEY && PROFILE_PHOTO_BUCKET);
}

const photoLimiter = rateLimit({
  windowMs: 60 * 60 * 1000,
  max: 20,
  standardHeaders: true,
  legacyHeaders: false,
  keyGenerator: (req) => req.authUserId || ipKeyGenerator(req.ip),
  message: { error: 'Too many photo uploads, try again later' },
});

// Body = JPEG brut (image/*), deci express.json() de deasupra nu îl atinge.
app.post('/profile/photo', enforceAuth, photoLimiter, express.raw({ type: 'image/*', limit: PROFILE_PHOTO_MAX_BYTES }), asyncRoute(async (req, res) => {
  if (!supabaseStorageConfigured()) return res.status(503).json({ error: 'photo storage not configured' });
  const bytes = Buffer.isBuffer(req.body) ? req.body : Buffer.alloc(0);
  if (bytes.length < 100) return res.status(400).json({ error: 'empty image' });
  if (bytes.length > PROFILE_PHOTO_MAX_BYTES) return res.status(413).json({ error: 'image too large' });
  // Conținutul trebuie să fie JPEG/PNG real (magic bytes), nu doar un Content-Type declarat.
  const isJpeg = bytes[0] === 0xff && bytes[1] === 0xd8 && bytes[2] === 0xff;
  const isPng = bytes[0] === 0x89 && bytes[1] === 0x50 && bytes[2] === 0x4e && bytes[3] === 0x47;
  if (!isJpeg && !isPng) {
    return res.status(400).json({ error: 'only JPEG/PNG images are accepted' });
  }
  const detectedContentType = isPng ? 'image/png' : 'image/jpeg';

  const userId = sanitizeId(req.authUserId);
  if (!userId) return res.status(400).json({ error: 'invalid user' });

  let upstream;
  try {
    upstream = await fetch(profilePhotoObjectPath(userId), {
      method: 'PUT',
      headers: {
        Authorization: `Bearer ${SUPABASE_SERVICE_ROLE_KEY}`,
        apikey: SUPABASE_SERVICE_ROLE_KEY,
        'Content-Type': detectedContentType,
        'x-upsert': 'true',
      },
      body: bytes,
    });
  } catch (e) {
    console.log('profile photo upload failed:', e.message);
    return res.status(502).json({ error: 'storage unreachable' });
  }
  if (!upstream.ok) {
    const detail = await upstream.text().catch(() => '');
    console.log('profile photo upload rejected:', upstream.status, detail.slice(0, 300));
    return res.status(502).json({ error: 'upload failed' });
  }
  // Query string-ul forțează re-fetch (Coil ține cache pe URL).
  res.json({ url: `${profilePhotoPublicPath(userId)}?v=${Date.now()}` });
}));

app.delete('/profile/photo', enforceAuth, asyncRoute(async (req, res) => {
  if (!supabaseStorageConfigured()) return res.status(503).json({ error: 'photo storage not configured' });
  const userId = sanitizeId(req.authUserId);
  if (!userId) return res.status(400).json({ error: 'invalid user' });
  try {
    const upstream = await fetch(profilePhotoObjectPath(userId), {
      method: 'DELETE',
      headers: {
        Authorization: `Bearer ${SUPABASE_SERVICE_ROLE_KEY}`,
        apikey: SUPABASE_SERVICE_ROLE_KEY,
      },
    });
    // 404 = poza nu exista; scopul e atins.
    res.json({ deleted: upstream.ok || upstream.status === 404 });
  } catch (e) {
    console.log('profile photo delete failed:', e.message);
    return res.status(502).json({ error: 'storage unreachable' });
  }
}));

app.post('/users', enforceAuth, asyncRoute(async (req, res) => {
  const { id, name, photoUri, fcmToken, totalVolume, workoutCount } = req.body;
  const userId = sanitizeId(id);
  if (!userId) return res.status(400).json({ error: 'id required' });
  if (requireOwnership(req, res, userId) !== true) return;
  const now = Date.now();
  await runQuery(
    `INSERT INTO users (id, name, photoUri, fcmToken, totalVolume, workoutCount, lastSeen, createdAt, isActive)
     VALUES ($1, $2, $3, $4, $5, $6, $7, $8, 1)
     ON CONFLICT(id) DO UPDATE SET
       name=CASE WHEN excluded.name != '' THEN excluded.name ELSE users.name END,
       photoUri=CASE WHEN excluded.photoUri != '' THEN excluded.photoUri ELSE users.photoUri END,
       fcmToken=CASE WHEN excluded.fcmToken != '' THEN excluded.fcmToken ELSE users.fcmToken END,
       totalVolume=CASE WHEN excluded.totalVolume > 0 THEN excluded.totalVolume ELSE users.totalVolume END,
       workoutCount=CASE WHEN excluded.workoutCount > 0 THEN excluded.workoutCount ELSE users.workoutCount END,
       lastSeen=excluded.lastSeen,
       isActive=1`,
    [userId, sanitizeString(name), sanitizeString(photoUri), sanitizeString(fcmToken), sanitizeFloat(totalVolume), sanitizeInt(workoutCount), now, now]
  );
  res.json({ id: userId, name: sanitizeString(name), photoUri: sanitizeString(photoUri), isActive: 1 });
}));

app.get('/users/search', enforceAuth, asyncRoute(async (req, res) => {
  const q = sanitizeString(req.query.q || '');
  if (!q) return res.json([]);

  const normalize = (s) => s.toLowerCase()
    .replace(/ș/g, 's').replace(/ț/g, 't').replace(/ă/g, 'a').replace(/â/g, 'a').replace(/î/g, 'i')
    .replace(/ş/g, 's').replace(/ţ/g, 't');

  const normalizedQ = normalize(q);
  const likePattern = `%${normalizedQ}%`;
  const rows = await allRows(
    `SELECT * FROM users
     WHERE LOWER(name) LIKE $1 OR LOWER(id) LIKE $1
     LIMIT 20`,
    [likePattern]
  );

  // Căutarea e folosită de orice cont autentificat: întoarce DOAR câmpurile
  // publice din social. SELECT * + res.json scurgea fcmToken (tokenul de push al
  // altui utilizator, cu care se pot trimite notificări în numele aplicației)
  // și lastSeen/createdAt/isActive.
  const users = rows.map((u) => ({
    id: u.id,
    name: u.name,
    photoUri: u.photouri || '',
    totalVolume: u.totalvolume || 0,
    workoutCount: u.workoutcount || 0,
    isBot: !!(u.isbot || u.isBot),
  }));
  res.json(users);
}));

app.get('/users/:id', enforceAuth, asyncRoute(async (req, res) => {
  const userId = sanitizeId(req.params.id);
  if (!userId) return res.status(400).json({ error: 'invalid id' });
  const user = await getRow('SELECT * FROM users WHERE id = $1', [userId]);
  if (!user) return res.status(404).json({ error: 'not found' });
  // fcmToken e un secret de push: nu iese niciodată din server, pentru nimeni.
  delete user.fcmtoken;
  delete user.fcmToken;
  if (req.authUserId !== userId) {
    // Profilul altui utilizator: doar câmpurile publice afișate în social.
    delete user.lastseen;
    delete user.lastSeen;
    delete user.createdat;
    delete user.createdAt;
    delete user.isactive;
    delete user.isActive;
  }
  res.json(user);
}));

app.delete('/users/:id', enforceAuth, denyBots, asyncRoute(async (req, res) => {
  const targetId = sanitizeId(req.params.id);
  if (!targetId) return res.status(400).json({ error: 'invalid id' });
  if (req.authUserId !== targetId) {
    return res.status(403).json({ error: 'can only delete your own account' });
  }

  // Ștergere completă (GDPR): tot ce ține de utilizator în Postgres, nu doar
  // rândul din `users`. Altfel rămân antrenamente, postări și mesaje orfane.
  const client = await pool.connect();
  try {
    await client.query('BEGIN');
    // Exercițiile atârnă de antrenamente printr-un uuid, nu de userId.
    const workoutUuids = (await client.query(
      'SELECT uuid FROM sync_antrenamente WHERE userId = $1', [targetId]
    )).rows.map(r => r.uuid);
    if (workoutUuids.length > 0) {
      await client.query('DELETE FROM sync_exercitii WHERE antrenamentUuid = ANY($1)', [workoutUuids]);
    }
    const templateUuids = (await client.query(
      'SELECT uuid FROM sync_templates WHERE userId = $1', [targetId]
    )).rows.map(r => r.uuid);
    if (templateUuids.length > 0) {
      await client.query('DELETE FROM sync_template_exercises WHERE templateUuid = ANY($1)', [templateUuids]);
    }
    const postIds = (await client.query(
      'SELECT id FROM feed_posts WHERE authorId = $1', [targetId]
    )).rows.map(r => r.id);
    if (postIds.length > 0) {
      await client.query('DELETE FROM comments WHERE postId = ANY($1)', [postIds]);
      await client.query('DELETE FROM likes WHERE postId = ANY($1)', [postIds]);
    }
    await client.query('DELETE FROM comments WHERE authorId = $1', [targetId]);
    await client.query('DELETE FROM likes WHERE userId = $1', [targetId]);
    await client.query('DELETE FROM feed_posts WHERE authorId = $1', [targetId]);
    await client.query('DELETE FROM friendships WHERE userId = $1 OR friendId = $1', [targetId]);
    await client.query('DELETE FROM leaderboard_entries WHERE userId = $1', [targetId]);
    await client.query('DELETE FROM user_badges WHERE userId = $1', [targetId]);
    await client.query('DELETE FROM streaks WHERE userId = $1', [targetId]);
    await client.query('DELETE FROM challenge_entries WHERE userId = $1', [targetId]);
    for (const table of [
      'sync_antrenamente', 'sync_templates', 'sync_personal_records',
      'sync_muscle_recovery', 'sync_exercise_metadata', 'sync_biometric_entries',
      'sync_food_entries', 'sync_cardio_routes', 'sync_rest_days',
      'sync_ai_chat_history', 'sync_subscriptions',
    ]) {
      await client.query(`DELETE FROM ${table} WHERE userId = $1`, [targetId]);
    }
    await client.query('DELETE FROM vision_quota WHERE userId = $1', [targetId]);
    await client.query('DELETE FROM vision_cache WHERE userId = $1', [targetId]);
    await client.query('DELETE FROM users WHERE id = $1', [targetId]);
    await client.query('COMMIT');
  } catch (e) {
    await client.query('ROLLBACK').catch(() => {});
    throw e;
  } finally {
    client.release();
  }
  res.json({ success: true });
}));

// Export complet al datelor din Postgres (GDPR / portabilitate). Clientul
// îl combină cu exportul local din Room.
app.get('/users/:id/export', enforceAuth, asyncRoute(async (req, res) => {
  const targetId = sanitizeId(req.params.id);
  if (!targetId) return res.status(400).json({ error: 'invalid id' });
  if (req.authUserId !== targetId) {
    return res.status(403).json({ error: 'can only export your own data' });
  }
  const tables = [
    'users', 'friendships', 'feed_posts', 'comments', 'likes',
    'leaderboard_entries', 'user_badges', 'streaks', 'challenge_entries',
    'sync_antrenamente', 'sync_templates', 'sync_personal_records',
    'sync_muscle_recovery', 'sync_exercise_metadata', 'sync_biometric_entries',
    'sync_food_entries', 'sync_cardio_routes', 'sync_rest_days',
    'sync_ai_chat_history', 'sync_subscriptions',
  ];
  const out = {
    exportedAt: Date.now(),
    userId: targetId,
    source: 'kinetic-backend',
  };
  for (const table of tables) {
    const column = table === 'users' ? 'id'
      : (table === 'feed_posts' || table === 'comments') ? 'authorId'
      : 'userId';
    const rows = await allRows(`SELECT * FROM ${table} WHERE ${column} = $1`, [targetId]);
    out[table] = rows;
  }
  res.json(camelizeJson(out));
}));

// =============================================
// FRIENDSHIPS
// =============================================

app.post('/friends/request', enforceAuth, requireBotScope('social:write'), asyncRoute(async (req, res) => {
  const { fromUserId, toUserId } = req.body;
  const from = sanitizeId(fromUserId);
  const to = sanitizeId(toUserId);
  if (!from || !to) return res.status(400).json({ error: 'fromUserId and toUserId required' });
  if (from === to) return res.status(400).json({ error: 'cannot send friend request to yourself' });
  if (requireOwnership(req, res, from) !== true) return;
  const now = Date.now();
  await runQuery(
    'INSERT INTO friendships (userId, friendId, status, createdAt) VALUES ($1, $2, $3, $4) ON CONFLICT (userId, friendId) DO NOTHING',
    [from, to, 'pending', now]
  );

  const sender = await getRow('SELECT name FROM users WHERE id = $1', [from]);
  const recipient = await getRow('SELECT fcmToken FROM users WHERE id = $1', [to]);
  if (recipient && recipient.fcmtoken && admin.apps.length > 0) {
    // Data-only: aplicația construiește notificarea localizată (MyFirebaseMessagingService).
    admin.messaging().send({
      token: recipient.fcmtoken,
      data: { type: 'friend_request', fromUserId: from, fromUserName: sender?.name || '' },
      android: { priority: 'high' },
    }).catch(e => console.log('FCM error:', e.message));
  }

  res.json({ success: true });
}));

app.get('/friends/incoming/:userId', enforceAuth, asyncRoute(async (req, res) => {
  const userId = sanitizeId(req.params.userId);
  if (!userId) return res.status(400).json({ error: 'invalid userId' });
  if (requireOwnership(req, res, userId) !== true) return;
  const rows = await allRows(
    "SELECT * FROM friendships WHERE friendId = $1 AND status = 'pending' ORDER BY createdAt DESC",
    [userId]
  );
  res.json(rows);
}));

app.post('/friends/accept', enforceAuth, requireBotScope('social:write'), asyncRoute(async (req, res) => {
  const { userId, friendId } = req.body;
  // userId = utilizatorul autentificat (acceptorul), friendId = expeditorul cererii.
  const uid = sanitizeId(userId);
  const fid = sanitizeId(friendId);
  if (!uid || !fid) return res.status(400).json({ error: 'userId and friendId required' });
  if (requireOwnership(req, res, uid) !== true) return;
  // Cererea pending e stocată (expeditor → acceptor): o acceptăm + creăm rândul invers.
  await runQuery("UPDATE friendships SET status = 'accepted' WHERE userId = $1 AND friendId = $2 AND status = 'pending'", [fid, uid]);
  await runQuery(
    "INSERT INTO friendships (userId, friendId, status, createdAt) VALUES ($1, $2, 'accepted', $3) ON CONFLICT (userId, friendId) DO NOTHING",
    [uid, fid, Date.now()]
  );

  const acceptor = await getRow('SELECT name FROM users WHERE id = $1', [uid]);
  const recipient = await getRow('SELECT fcmToken FROM users WHERE id = $1', [fid]);
  if (recipient && recipient.fcmtoken && admin.apps.length > 0) {
    // Data-only: aplicația construiește notificarea localizată (MyFirebaseMessagingService).
    admin.messaging().send({
      token: recipient.fcmtoken,
      data: { type: 'friend_accepted', fromUserName: acceptor?.name || '' },
      android: { priority: 'high' },
    }).catch(e => console.log('FCM error:', e.message));
  }

  res.json({ success: true });
}));

app.post('/friends/reject', enforceAuth, requireBotScope('social:write'), asyncRoute(async (req, res) => {
  const { userId, friendId } = req.body;
  const uid = sanitizeId(userId);
  const fid = sanitizeId(friendId);
  if (!uid || !fid) return res.status(400).json({ error: 'userId and friendId required' });
  if (requireOwnership(req, res, uid) !== true) return;
  await runQuery('DELETE FROM friendships WHERE userId = $1 AND friendId = $2', [uid, fid]);
  await runQuery('DELETE FROM friendships WHERE userId = $1 AND friendId = $2', [fid, uid]);
  res.json({ success: true });
}));

app.post('/friends/remove', enforceAuth, requireBotScope('social:write'), asyncRoute(async (req, res) => {
  const { userId, friendId } = req.body;
  const uid = sanitizeId(userId);
  const fid = sanitizeId(friendId);
  if (!uid || !fid) return res.status(400).json({ error: 'userId and friendId required' });
  if (requireOwnership(req, res, uid) !== true) return;
  await runQuery("DELETE FROM friendships WHERE userId = $1 AND friendId = $2 AND status = 'accepted'", [uid, fid]);
  await runQuery("DELETE FROM friendships WHERE userId = $1 AND friendId = $2 AND status = 'accepted'", [fid, uid]);
  res.json({ success: true });
}));

app.get('/friends/:userId', enforceAuth, asyncRoute(async (req, res) => {
  const userId = sanitizeId(req.params.userId);
  if (!userId) return res.status(400).json({ error: 'invalid userId' });
  // Lista de prieteni e vizibilă doar pentru proprietar sau pentru un prieten acceptat.
  if (req.authUserId !== userId && !(await areFriends(req.authUserId, userId))) {
    return res.status(403).json({ error: 'Forbidden: not your data' });
  }
  const rows = await allRows(
    "SELECT * FROM friendships WHERE (userId = $1 OR friendId = $1) AND status = 'accepted' ORDER BY createdAt DESC",
    [userId]
  );
  res.json(rows);
}));

app.post('/chat/notify', enforceAuth, requireBotScope('chat:notify'), asyncRoute(async (req, res) => {
  const { fromUserId, toUserId, text } = req.body;
  const from = sanitizeId(fromUserId);
  const to = sanitizeId(toUserId);
  if (!from || !to) return res.status(400).json({ error: 'fromUserId and toUserId required' });
  if (from === to) return res.status(400).json({ error: 'cannot notify yourself' });
  if (requireOwnership(req, res, from) !== true) return;
  // Push doar între prieteni acceptați — altfel orice cont poate spama notificări.
  if (!(await areFriends(from, to))) {
    return res.status(403).json({ error: 'Forbidden: not friends' });
  }

  const sender = await getRow('SELECT name FROM users WHERE id = $1', [from]);
  const recipient = await getRow('SELECT fcmToken FROM users WHERE id = $1', [to]);
  if (recipient && recipient.fcmtoken && admin.apps.length > 0) {
    // Data-only: aplicația construiește notificarea localizată. Textul mesajului
    // NU mai pleacă prin FCM (confidențialitate), doar „ai un mesaj nou".
    admin.messaging().send({
      token: recipient.fcmtoken,
      data: { type: 'chat_message', fromUserId: from, fromUserName: sender?.name || '' },
      android: { priority: 'high' },
    }).catch(e => console.log('FCM error:', e.message));
  }
  res.json({ success: true });
}));

// =============================================
// FEED & POSTS (with pagination)
// =============================================

app.post('/posts', postLimiter, enforceAuth, requireBotScope('feed:write'), asyncRoute(async (req, res) => {
  const { authorId, content, activityType } = req.body;
  const author = sanitizeId(authorId);
  const text = sanitizeString(content);
  if (!author || !text) return res.status(400).json({ error: 'authorId and content required' });
  if (requireOwnership(req, res, author) !== true) return;
  const now = Date.now();
  const result = await runQuery(
    'INSERT INTO feed_posts (authorId, content, activityType, createdAt) VALUES ($1, $2, $3, $4) RETURNING id',
    [author, text, sanitizeString(activityType) || 'post', now]
  );
  res.json({ postId: result.rows[0].id });
}));

app.get('/feed', enforceAuth, asyncRoute(async (req, res) => {
  const limit = sanitizeInt(req.query.limit, 50, 1, 100);
  const offset = sanitizeInt(req.query.offset, 0, 0, 10000);
  const rows = await allRows('SELECT * FROM feed_posts ORDER BY createdAt DESC LIMIT $1 OFFSET $2', [limit, offset]);
  const totalRow = await getRow('SELECT COUNT(*)::int as c FROM feed_posts');
  const total = totalRow.c;
  res.json({ posts: rows, total, hasMore: offset + limit < total });
}));

app.get('/posts/author/:authorId', enforceAuth, asyncRoute(async (req, res) => {
  const authorId = sanitizeId(req.params.authorId);
  if (!authorId) return res.status(400).json({ error: 'invalid authorId' });
  const limit = sanitizeInt(req.query.limit, 50, 1, 100);
  const offset = sanitizeInt(req.query.offset, 0, 0, 10000);
  const rows = await allRows(
    'SELECT * FROM feed_posts WHERE authorId = $1 ORDER BY createdAt DESC LIMIT $2 OFFSET $3',
    [authorId, limit, offset]
  );
  const totalRow = await getRow('SELECT COUNT(*)::int as c FROM feed_posts WHERE authorId = $1', [authorId]);
  const total = totalRow.c;
  res.json({ posts: rows, total, hasMore: offset + limit < total });
}));

// =============================================
// COMMENTS & LIKES
// =============================================

app.post('/comments', postLimiter, enforceAuth, requireBotScope('feed:write'), asyncRoute(async (req, res) => {
  const { postId, authorId, content } = req.body;
  const pid = sanitizeInt(postId, 0, 1, 1e9);
  const author = sanitizeId(authorId);
  const text = sanitizeString(content);
  if (!pid || !author || !text) return res.status(400).json({ error: 'postId, authorId and content required' });
  if (requireOwnership(req, res, author) !== true) return;
  const now = Date.now();
  const result = await runQuery(
    'INSERT INTO comments (postId, authorId, content, createdAt) VALUES ($1, $2, $3, $4) RETURNING id',
    [pid, author, text, now]
  );
  res.json({ commentId: result.rows[0].id });
}));

app.get('/comments/:postId', enforceAuth, asyncRoute(async (req, res) => {
  const postId = sanitizeInt(req.params.postId, 0, 1, 1e9);
  if (!postId) return res.status(400).json({ error: 'invalid postId' });
  const rows = await allRows('SELECT * FROM comments WHERE postId = $1 ORDER BY createdAt ASC', [postId]);
  res.json(rows);
}));

app.post('/posts/:postId/like', enforceAuth, requireBotScope('social:write'), asyncRoute(async (req, res) => {
  const postId = sanitizeInt(req.params.postId, 0, 1, 1e9);
  const { userId } = req.body;
  const uid = sanitizeId(userId);
  if (!uid) return res.status(400).json({ error: 'userId required' });
  if (requireOwnership(req, res, uid) !== true) return;
  await runQuery(
    'INSERT INTO likes (postId, userId, createdAt) VALUES ($1, $2, $3) ON CONFLICT (postId, userId) DO NOTHING',
    [postId, uid, Date.now()]
  );
  res.json({ success: true });
}));

app.delete('/posts/:postId/like', enforceAuth, requireBotScope('social:write'), asyncRoute(async (req, res) => {
  const postId = sanitizeInt(req.params.postId, 0, 1, 1e9);
  const userId = sanitizeId(req.query.userId);
  if (!userId) return res.status(400).json({ error: 'userId required' });
  if (requireOwnership(req, res, userId) !== true) return;
  await runQuery('DELETE FROM likes WHERE postId = $1 AND userId = $2', [postId, userId]);
  res.json({ success: true });
}));

app.get('/posts/:postId/likes/count', enforceAuth, asyncRoute(async (req, res) => {
  const postId = sanitizeInt(req.params.postId, 0, 1, 1e9);
  const row = await getRow('SELECT COUNT(*)::int as count FROM likes WHERE postId = $1', [postId]);
  res.json({ count: row.count });
}));

app.get('/posts/:postId/liked/:userId', enforceAuth, asyncRoute(async (req, res) => {
  const postId = sanitizeInt(req.params.postId, 0, 1, 1e9);
  const userId = sanitizeId(req.params.userId);
  if (!userId) return res.status(400).json({ error: 'userId required' });
  const liked = await getRow('SELECT 1 FROM likes WHERE postId = $1 AND userId = $2', [postId, userId]);
  res.json({ liked: !!liked });
}));

// =============================================
// LEADERBOARD (with pagination)
// =============================================

app.post('/leaderboard', enforceAuth, denyBots, asyncRoute(async (req, res) => {
  const { userId, metric, value, periodStart, periodEnd } = req.body;
  const uid = sanitizeId(userId);
  const met = sanitizeString(metric);
  if (!uid || !met) return res.status(400).json({ error: 'userId and metric required' });
  if (requireOwnership(req, res, uid) !== true) return;
  const now = Date.now();
  await runQuery(
    `INSERT INTO leaderboard_entries (userId, metric, value, periodStart, periodEnd)
     VALUES ($1, $2, $3, $4, $5)
     ON CONFLICT (userId, metric, periodStart) DO UPDATE SET value=excluded.value`,
    [uid, met, sanitizeFloat(value), sanitizeInt(periodStart, now), sanitizeInt(periodEnd, now)]
  );
  res.json({ success: true });
}));

app.get('/leaderboard', enforceAuth, asyncRoute(async (req, res) => {
  const metric = sanitizeString(req.query.metric) || 'workouts';
  const limit = sanitizeInt(req.query.limit, 50, 1, 100);
  const offset = sanitizeInt(req.query.offset, 0, 0, 10000);

  if (metric === 'volume') {
    const rows = await allRows(
      'SELECT id as userId, name, photoUri, totalVolume as value, workoutCount FROM users WHERE totalVolume > 0 ORDER BY totalVolume DESC LIMIT $1 OFFSET $2',
      [limit, offset]
    );
    const totalRow = await getRow('SELECT COUNT(*)::int as c FROM users WHERE totalVolume > 0');
    const total = totalRow.c;
    res.json({ entries: rows, total, hasMore: offset + limit < total });
  } else {
    const rows = await allRows(
      'SELECT * FROM leaderboard_entries WHERE metric = $1 ORDER BY value DESC LIMIT $2 OFFSET $3',
      [metric, limit, offset]
    );
    const totalRow = await getRow('SELECT COUNT(*)::int as c FROM leaderboard_entries WHERE metric = $1', [metric]);
    const total = totalRow.c;
    res.json({ entries: rows, total, hasMore: offset + limit < total });
  }
}));

// =============================================
// WEEKLY CHALLENGES
// =============================================

// Rotation must mirror the app (ChallengeRepository): index = floor(mondayUtc / 604800000) % len.
const CHALLENGE_ROTATION = [
  { slug: 'pushups-100', exerciseId: 'push_up', exerciseName: 'Push-Ups', targetReps: 100 },
  { slug: 'squats-150', exerciseId: 'bodyweight_squat', exerciseName: 'Bodyweight Squats', targetReps: 150 },
  { slug: 'pullups-50', exerciseId: 'pull_up', exerciseName: 'Pull-Ups', targetReps: 50 },
];

function mondayUtc(ts) {
  const d = new Date(ts);
  const day = (d.getUTCDay() + 6) % 7;
  d.setUTCHours(0, 0, 0, 0);
  return d.getTime() - day * 86400000;
}

async function ensureCurrentChallenge() {
  const now = Date.now();
  const ws = mondayUtc(now);
  const id = 'w' + ws;
  let ch = await getRow('SELECT * FROM challenges WHERE id = $1', [id]);
  if (!ch) {
    // Rollover: award last week's winner before opening the new week.
    const prev = await getRow('SELECT * FROM challenges WHERE id < $1 ORDER BY weekstartms DESC LIMIT 1', [id]);
    if (prev) {
      const top = await getRow(
        'SELECT userId FROM challenge_entries WHERE challengeId = $1 AND totalReps > 0 ORDER BY totalReps DESC LIMIT 1',
        [prev.id]
      );
      if (top) {
        await runQuery(
          'INSERT INTO user_badges (userId, badgeKey, awardedAt) VALUES ($1, $2, $3) ON CONFLICT (userId, badgeKey) DO NOTHING',
          [top.userid, 'challenge_winner', now]
        );
        const winner = await getRow('SELECT fcmtoken, name FROM users WHERE id = $1', [top.userid]);
        if (winner && winner.fcmtoken && admin.apps.length > 0) {
          // Data-only: aplicația construiește notificarea localizată (MyFirebaseMessagingService).
          admin.messaging().send({
            token: winner.fcmtoken,
            data: { type: 'challenge_won', challengeId: prev.id, exerciseName: prev.exercisename || '' },
            android: { priority: 'high' },
          }).catch(e => console.log('FCM error:', e.message));
        }
      }
    }
    const idx = Math.floor(ws / 604800000) % CHALLENGE_ROTATION.length;
    const r = CHALLENGE_ROTATION[idx];
    await runQuery(
      'INSERT INTO challenges (id, slug, exerciseId, exerciseName, targetReps, weekStartMs, weekEndMs, createdAt) VALUES ($1, $2, $3, $4, $5, $6, $7, $8) ON CONFLICT (id) DO NOTHING',
      [id, r.slug, r.exerciseId, r.exerciseName, r.targetReps, ws, ws + 604800000, now]
    );
    ch = await getRow('SELECT * FROM challenges WHERE id = $1', [id]);
  }
  return ch;
}

app.get('/challenges/current', enforceAuth, asyncRoute(async (req, res) => {
  const ch = await ensureCurrentChallenge();
  const userId = sanitizeId(req.query.userId);
  if (userId && req.authUserId !== userId) return res.status(403).json({ error: 'Forbidden: not your data' });
  let myReps = 0;
  if (userId) {
    const e = await getRow('SELECT totalReps FROM challenge_entries WHERE userId = $1 AND challengeId = $2', [userId, ch.id]);
    myReps = e ? e.totalreps : 0;
  }
  // Chei camelCase pentru client (pg întoarce coloanele lowercase).
  res.json({
    challenge: {
      id: ch.id,
      slug: ch.slug,
      exerciseId: ch.exerciseid,
      exerciseName: ch.exercisename,
      targetReps: ch.targetreps,
      weekStartMs: ch.weekstartms,
      weekEndMs: ch.weekendms,
    },
    myReps,
  });
}));

app.post('/challenges/log', enforceAuth, asyncRoute(async (req, res) => {
  const { userId, challengeId, reps } = req.body;
  const uid = sanitizeId(userId);
  const cid = sanitizeString(challengeId);
  const n = sanitizeInt(reps, 0, 1, 100000);
  if (!uid || !cid || !n) return res.status(400).json({ error: 'userId, challengeId and reps required' });
  if (requireOwnership(req, res, uid) !== true) return;
  // Provocarea trebuie să existe și să fie în fereastra ei activă.
  const challenge = await getRow('SELECT weekStartMs, weekEndMs FROM challenges WHERE id = $1', [cid]);
  if (!challenge) return res.status(404).json({ error: 'challenge not found' });
  const nowMs = Date.now();
  if (nowMs < (challenge.weekstartms || 0) || nowMs > (challenge.weekendms || 0)) {
    return res.status(400).json({ error: 'challenge is not active' });
  }
  await runQuery(
    'INSERT INTO challenge_entries (userId, challengeId, totalReps, updatedAt) VALUES ($1, $2, $3, $4) ON CONFLICT (userId, challengeId) DO UPDATE SET totalReps = challenge_entries.totalReps + excluded.totalReps, updatedAt = excluded.updatedAt',
    [uid, cid, n, Date.now()]
  );
  const e = await getRow('SELECT totalReps FROM challenge_entries WHERE userId = $1 AND challengeId = $2', [uid, cid]);
  res.json({ success: true, totalReps: e.totalreps });
}));

app.post('/challenges/reset', enforceAuth, asyncRoute(async (req, res) => {
  const { userId, challengeId } = req.body;
  const uid = sanitizeId(userId);
  const cid = sanitizeString(challengeId);
  if (!uid || !cid) return res.status(400).json({ error: 'userId and challengeId required' });
  if (requireOwnership(req, res, uid) !== true) return;
  await runQuery('DELETE FROM challenge_entries WHERE userId = $1 AND challengeId = $2', [uid, cid]);
  res.json({ success: true });
}));

app.get('/challenges/:id/leaderboard', enforceAuth, asyncRoute(async (req, res) => {
  const cid = sanitizeString(req.params.id);
  const limit = sanitizeInt(req.query.limit, 50, 1, 200);
  const rows = await allRows(
    'SELECT ce.userId as "userId", ce.totalReps as "totalReps", u.name as "name", u.photouri as "photoUri" FROM challenge_entries ce LEFT JOIN users u ON u.id = ce.userId WHERE ce.challengeId = $1 AND ce.totalReps > 0 ORDER BY ce.totalReps DESC LIMIT $2',
    [cid, limit]
  );
  res.json({ entries: rows, total: rows.length, hasMore: false });
}));

// =============================================
// WORKOUTS / STREAKS / BADGES
// =============================================

app.post('/workouts/log', enforceAuth, requireBotScope('workouts:write'), asyncRoute(async (req, res) => {
  const { userId } = req.body;
  const uid = sanitizeId(userId);
  if (!uid) return res.status(400).json({ error: 'userId required' });
  if (requireOwnership(req, res, uid) !== true) return;
  const now = Date.now();

  const streak = await getRow('SELECT * FROM streaks WHERE userId = $1', [uid]);
  let currentStreak = 1;
  let bestStreak = 1;
  let lastDate = now;

  if (streak) {
    const last = streak.lastdate;
    const diffHours = (now - last) / (1000 * 60 * 60);
    if (diffHours >= 24 && diffHours <= 96) {
      currentStreak = streak.currentstreak + 1;
    } else if (diffHours > 96) {
      currentStreak = 1;
    } else {
      currentStreak = streak.currentstreak;
    }
    bestStreak = Math.max(currentStreak, streak.beststreak);
    lastDate = now;
  }

  await runQuery(
    `INSERT INTO streaks (userId, currentStreak, bestStreak, lastDate)
     VALUES ($1, $2, $3, $4)
     ON CONFLICT (userId) DO UPDATE SET currentStreak=excluded.currentStreak, bestStreak=excluded.bestStreak, lastDate=excluded.lastDate`,
    [uid, currentStreak, bestStreak, lastDate]
  );

  const workoutCountRow = await getRow("SELECT COUNT(*)::int as c FROM feed_posts WHERE authorId = $1 AND activityType = 'workout'", [uid]);
  const commentCountRow = await getRow('SELECT COUNT(*)::int as c FROM comments WHERE authorId = $1', [uid]);
  const friendCountRow = await getRow("SELECT COUNT(*)::int as c FROM friendships WHERE userId = $1 AND status = 'accepted'", [uid]);
  const workoutCount = workoutCountRow.c;
  const commentCount = commentCountRow.c;
  const friendCount = friendCountRow.c;

  const newlyAwardedBadges = [];
  const hasBadge = async (key) => !!(await getRow('SELECT 1 FROM user_badges WHERE userId = $1 AND badgeKey = $2', [uid, key]));
  const awardBadge = async (key) => {
    await runQuery(
      'INSERT INTO user_badges (userId, badgeKey, awardedAt) VALUES ($1, $2, $3) ON CONFLICT (userId, badgeKey) DO NOTHING',
      [uid, key, now]
    );
    newlyAwardedBadges.push(key);
  };

  if (workoutCount >= 1 && !(await hasBadge('first_workout'))) await awardBadge('first_workout');
  if (currentStreak >= 7 && !(await hasBadge('7day_streak'))) await awardBadge('7day_streak');
  if (currentStreak >= 30 && !(await hasBadge('30day_streak'))) await awardBadge('30day_streak');
  if (workoutCount >= 100 && !(await hasBadge('century_club'))) await awardBadge('century_club');
  if (friendCount >= 10 && !(await hasBadge('social_butterfly'))) await awardBadge('social_butterfly');
  if (commentCount >= 10 && !(await hasBadge('helping_hand'))) await awardBadge('helping_hand');

  const stats = { workoutCount, commentCount, friendCount };

  res.json({
    success: true,
    stats,
    streak: { currentStreak, bestStreak, lastDate },
    newlyAwardedBadges,
  });
}));

app.get('/streaks/:userId', enforceAuth, asyncRoute(async (req, res) => {
  const userId = sanitizeId(req.params.userId);
  if (!userId) return res.status(400).json({ error: 'invalid userId' });
  const streak = await getRow('SELECT * FROM streaks WHERE userId = $1', [userId]);
  res.json(streak || { userId, currentStreak: 0, bestStreak: 0, lastDate: 0 });
}));

app.get('/badges', enforceAuth, asyncRoute(async (_req, res) => {
  const rows = await allRows('SELECT * FROM badges');
  res.json(rows);
}));

app.get('/badges/user/:userId', enforceAuth, asyncRoute(async (req, res) => {
  const userId = sanitizeId(req.params.userId);
  if (!userId) return res.status(400).json({ error: 'invalid userId' });
  const rows = await allRows('SELECT * FROM user_badges WHERE userId = $1 ORDER BY awardedAt DESC', [userId]);
  res.json(rows);
}));

app.post('/badges/award', enforceAuth, denyBots, asyncRoute(async (req, res) => {
  const { userId, badgeKey } = req.body;
  const uid = sanitizeId(userId);
  const key = sanitizeString(badgeKey);
  if (!uid || !key) return res.status(400).json({ error: 'userId and badgeKey required' });
  if (requireOwnership(req, res, uid) !== true) return;
  // Doar badge-urile cu criterii verificabile pe server pot fi acordate prin acest
  // endpoint; restul (challenge_winner, pr_machine, 1000kg_club) sunt acordate intern.
  const AWARDABLE = ['first_workout', '7day_streak', '30day_streak', 'century_club', 'social_butterfly', 'helping_hand'];
  if (!AWARDABLE.includes(key)) return res.status(403).json({ error: 'badge cannot be self-awarded' });
  const badgeDef = await getRow('SELECT key FROM badges WHERE key = $1', [key]);
  if (!badgeDef) return res.status(404).json({ error: 'badge not found' });
  const existing = await getRow('SELECT 1 FROM user_badges WHERE userId = $1 AND badgeKey = $2', [uid, key]);
  if (existing) return res.json({ success: false, alreadyAwarded: true });
  await runQuery('INSERT INTO user_badges (userId, badgeKey, awardedAt) VALUES ($1, $2, $3)', [uid, key, Date.now()]);
  res.json({ success: true });
}));

// =============================================
// DATA SYNC (Android <-> Backend)
// =============================================

const SYNC_TABLES = {
  antrenamente: {
    userCol: 'userId',
    upsertCols: ['uuid', 'userId', 'grupaMusculara', 'data', 'notes', 'totalWeight', 'updatedAt']
  },
  exercitii: {
    userCol: null,
    upsertCols: ['uuid', 'antrenamentUuid', 'numeExercitiu', 'exerciseId', 'setIndex', 'greutateKg', 'repetari', 'setType', 'rpe', 'notes', 'updatedAt']
  },
  exercises: {
    userCol: null,
    upsertCols: ['uuid', 'name', 'groupName', 'equipment', 'exerciseId', 'isDefault', 'isFavorite', 'usageCount', 'updatedAt']
  },
  templates: {
    userCol: 'userId',
    upsertCols: ['uuid', 'userId', 'name', 'updatedAt']
  },
  template_exercises: {
    userCol: null,
    upsertCols: ['uuid', 'templateUuid', 'exerciseName', 'exerciseId', 'groupName', 'updatedAt']
  },
  personal_records: {
    userCol: 'userId',
    upsertCols: ['uuid', 'userId', 'exerciseName', 'exerciseId', 'weight', 'reps', 'volume', 'date', 'updatedAt']
  },
  muscle_recovery: {
    userCol: 'userId',
    upsertCols: ['uuid', 'userId', 'grupaMusculara', 'level', 'lastUpdated', 'updatedAt']
  },
  exercise_metadata: {
    userCol: 'userId',
    upsertCols: ['uuid', 'userId', 'exerciseName', 'exerciseId', 'grupaMusculara', 'isFavorite', 'isCustom', 'updatedAt']
  },
  biometric_entries: {
    userCol: 'userId',
    upsertCols: ['uuid', 'userId', 'timestamp', 'weightKg', 'bodyFatPercent', 'waistCm', 'hipsCm', 'thighsCm', 'chestCm', 'armsCm', 'notes', 'updatedAt']
  },
  food_entries: {
    userCol: 'userId',
    upsertCols: ['uuid', 'userId', 'barcode', 'name', 'brand', 'mealType', 'servingSize', 'servingUnit', 'calories', 'proteinG', 'carbsG', 'fatG', 'fiberG', 'timestamp', 'updatedAt']
  },
  cardio_routes: {
    userCol: 'userId',
    upsertCols: ['uuid', 'userId', 'name', 'routePoints', 'distanceKm', 'durationMs', 'avgSpeedKmh', 'avgPaceMinKm', 'caloriesBurned', 'startTime', 'endTime', 'activityType', 'updatedAt']
  },
  rest_days: {
    userCol: 'userId',
    upsertCols: ['uuid', 'userId', 'date', 'type', 'notes', 'activities', 'completed', 'updatedAt']
  },
  ai_chat_history: {
    userCol: 'userId',
    upsertCols: ['uuid', 'userId', 'sessionId', 'role', 'message', 'timestamp', 'updatedAt']
  },
  subscriptions: {
    userCol: 'userId',
    upsertCols: ['uuid', 'userId', 'provider', 'subscriptionId', 'planId', 'status', 'currentPeriodEnd', 'createdAt', 'updatedAt']
  }
};

function mapSyncValue(tableName, col, val) {
  if (col === 'uuid') return sanitizeId(val);
  if (val === undefined || val === null) {
    return numericColumns.has(`${tableName}.${col}`) ? 0 : '';
  }
  if (typeof val === 'string') return sanitizeString(val);
  if (typeof val === 'boolean') return val ? 1 : 0;
  if (typeof val === 'number') return val;
  return val ?? '';
}

// Tabelele fără coloană de utilizator își moștenesc proprietarul din rândul părinte
// (exercițiile din antrenament, exercițiile de template din template).
const SYNC_PARENT = {
  exercitii: ['sync_antrenamente', 'antrenamentUuid'],
  template_exercises: ['sync_templates', 'templateUuid'],
};

async function syncParentOwner(table, parentUuid) {
  const cfg = SYNC_PARENT[table];
  if (!cfg || !parentUuid) return null;
  const row = await getRow(`SELECT userId FROM ${cfg[0]} WHERE uuid = $1`, [parentUuid]);
  if (!row) return null;
  return sanitizeId(row.userid || row.userId || '');
}

Object.entries(SYNC_TABLES).forEach(([table, config]) => {
  const tableName = `sync_${table}`;
  const placeholders = config.upsertCols.map((_, i) => `$${i + 1}`).join(',');
  const updateClauses = config.upsertCols.filter((c) => c !== 'uuid').map((c) => `${c}=excluded.${c}`).join(', ');
  // Last-write-wins explicit: un push cu updatedAt mai vechi nu suprascrie
  // rândul existent (ex. două dispozitive care se sincronizează în ordine inversă).
  const upsertSql = `INSERT INTO ${tableName} (${config.upsertCols.join(',')}) VALUES (${placeholders}) ON CONFLICT (uuid) DO UPDATE SET ${updateClauses} WHERE EXCLUDED.updatedAt >= ${tableName}.updatedAt`;

  app.get(`/sync/${table}/:userId`, enforceAuth, asyncRoute(async (req, res) => {
    const userId = sanitizeId(req.params.userId);
    if (!userId) return res.status(400).json({ error: 'invalid userId' });
    // Doar proprietarul își poate citi datele sincronizate. Fără asta, oricine
    // cu un userId putea descărca antrenamente, măsurători, jurnal alimentar,
    // rute GPS și istoric de chat AI.
    if (requireOwnership(req, res, userId) !== true) return;
    const since = parseInt(req.query.since) || 0;
    let rows;
    if (config.userCol) {
      rows = since > 0
        ? await allRows(`SELECT * FROM ${tableName} WHERE ${config.userCol} = $1 AND updatedAt > $2`, [userId, since])
        : await allRows(`SELECT * FROM ${tableName} WHERE ${config.userCol} = $1`, [userId]);
    } else if (SYNC_PARENT[table]) {
      // Doar rândurile al căror părinte aparține utilizatorului autentificat.
      const [parentTable, parentCol] = SYNC_PARENT[table];
      rows = since > 0
        ? await allRows(`SELECT s.* FROM ${tableName} s JOIN ${parentTable} p ON p.uuid = s.${parentCol} WHERE p.userId = $1 AND s.updatedAt > $2`, [userId, since])
        : await allRows(`SELECT s.* FROM ${tableName} s JOIN ${parentTable} p ON p.uuid = s.${parentCol} WHERE p.userId = $1`, [userId]);
    } else {
      // Catalog global de exerciții (fără proprietar): citire doar pentru conturi autentificate.
      rows = since > 0
        ? await allRows(`SELECT * FROM ${tableName} WHERE updatedAt > $1`, [since])
        : await allRows(`SELECT * FROM ${tableName}`);
    }
    res.json(rows);
  }));

  app.post(`/sync/${table}/upsert`, enforceAuth, requireBotScope('sync:write'), asyncRoute(async (req, res) => {
    const item = req.body;
    if (!item || !item.uuid) return res.status(400).json({ error: 'uuid required' });
    // Tabelele cu coloană de user trebuie să aparțină utilizatorului autentificat.
    if (config.userCol) {
      const owner = sanitizeId(item[config.userCol]);
      if (requireOwnership(req, res, owner) !== true) return;
    }
    if (SYNC_PARENT[table]) {
      const owner = await syncParentOwner(table, sanitizeId(item[SYNC_PARENT[table][1]]));
      if (!owner || owner !== req.authUserId) return res.status(403).json({ error: 'Forbidden: not your data' });
    }
    const values = config.upsertCols.map((c) => mapSyncValue(tableName, c, item[c]));
    await runQuery(upsertSql, values);
    res.json({ success: true });
  }));

  app.post(`/sync/${table}/bulk`, enforceAuth, requireBotScope('sync:write'), asyncRoute(async (req, res) => {
    const items = req.body.items;
    if (!Array.isArray(items)) return res.status(400).json({ error: 'items array required' });
    // Fiecare element cu userCol trebuie să aparțină utilizatorului autentificat.
    if (config.userCol) {
      for (const item of items) {
        if (!item.uuid) continue;
        const owner = sanitizeId(item[config.userCol]);
        if (requireOwnership(req, res, owner) !== true) return;
      }
    }
    if (SYNC_PARENT[table]) {
      for (const item of items) {
        if (!item.uuid) continue;
        const owner = await syncParentOwner(table, sanitizeId(item[SYNC_PARENT[table][1]]));
        if (!owner || owner !== req.authUserId) return res.status(403).json({ error: 'Forbidden: not your data' });
      }
    }
    const client = await pool.connect();
    try {
      await client.query('BEGIN');
      for (const item of items) {
        if (!item.uuid) continue;
        const values = config.upsertCols.map((c) => mapSyncValue(tableName, c, item[c]));
        await client.query(upsertSql, values);
      }
      await client.query('COMMIT');
      res.json({ success: true, count: items.length });
    } catch (e) {
      await client.query('ROLLBACK');
      throw e;
    } finally {
      client.release();
    }
  }));

  app.delete(`/sync/${table}/:uuid`, enforceAuth, requireBotScope('sync:write'), asyncRoute(async (req, res) => {
    const uuid = sanitizeId(req.params.uuid);
    if (!uuid) return res.status(400).json({ error: 'invalid uuid' });
    // Doar proprietarul poate șterge un rând care are coloană de user.
    if (config.userCol) {
      const row = await getRow(`SELECT ${config.userCol} FROM ${tableName} WHERE uuid = $1`, [uuid]);
      if (!row) return res.status(404).json({ error: 'not found' });
      if (requireOwnership(req, res, sanitizeId(row[config.userCol])) !== true) return;
    }
    if (SYNC_PARENT[table]) {
      const row = await getRow(`SELECT ${SYNC_PARENT[table][1]} FROM ${tableName} WHERE uuid = $1`, [uuid]);
      if (!row) return res.status(404).json({ error: 'not found' });
      const parentUuid = row[SYNC_PARENT[table][1].toLowerCase()] || row[SYNC_PARENT[table][1]];
      const owner = await syncParentOwner(table, sanitizeId(parentUuid));
      if (!owner || owner !== req.authUserId) return res.status(403).json({ error: 'Forbidden: not your data' });
    }
    await runQuery(`DELETE FROM ${tableName} WHERE uuid = $1`, [uuid]);
    res.json({ success: true });
  }));
});

// =============================================
// BOȚI — conturi automate administrate de admin
// =============================================
// Tokenul e generat pe server, stocat doar ca hash SHA-256 și afișat o singură
// dată la creare/rotație. Botul moștenește aceleași verificări de proprietate ca
// orice cont, limitate suplimentar de scope-urile tokenului.
const BOT_ALLOWED_SCOPES = ['feed:write', 'social:write', 'chat:notify', 'workouts:log', 'sync:write'];
const BOT_DEFAULT_SCOPES = ['feed:write', 'social:write', 'chat:notify', 'workouts:log', 'sync:write'];

async function ensureBotTables() {
  await pool.query(`
    CREATE TABLE IF NOT EXISTS bot_tokens (
      botId TEXT NOT NULL,
      tokenHash TEXT PRIMARY KEY,
      tokenPrefix TEXT NOT NULL DEFAULT '',
      scopes TEXT NOT NULL DEFAULT '[]',
      createdAt BIGINT NOT NULL DEFAULT 0,
      lastUsedAt BIGINT NOT NULL DEFAULT 0,
      revokedAt BIGINT NOT NULL DEFAULT 0
    );
  `);
  await ensureColumn('users', 'isBot', 'INTEGER NOT NULL DEFAULT 0');
}

function issueBotToken() {
  return 'bot_' + crypto.randomBytes(32).toString('hex');
}

app.post('/admin/bots', asyncRoute(async (req, res) => {
  if (requireAdmin(req, res) !== true) return;
  const name = sanitizeString(req.body?.name || '');
  if (!name) return res.status(400).json({ error: 'name required' });
  const photoUriRaw = sanitizeString(req.body?.photoUri || '');
  const photoUri = photoUriRaw.startsWith('https://') ? photoUriRaw : '';
  const requested = Array.isArray(req.body?.scopes) ? req.body.scopes.filter((s) => BOT_ALLOWED_SCOPES.includes(s)) : null;
  const scopes = requested && requested.length ? requested : BOT_DEFAULT_SCOPES;
  const botId = 'bot_' + crypto.randomBytes(6).toString('hex');
  const token = issueBotToken();
  const now = Date.now();
  await runQuery(
    `INSERT INTO users (id, name, photoUri, fcmToken, totalVolume, workoutCount, lastSeen, createdAt, isActive, isBot)
     VALUES ($1, $2, $3, '', 0, 0, $4, $4, 1, 1)`,
    [botId, name, photoUri, now]
  );
  await runQuery(
    'INSERT INTO bot_tokens (botId, tokenHash, tokenPrefix, scopes, createdAt, lastUsedAt, revokedAt) VALUES ($1, $2, $3, $4, $5, 0, 0)',
    [botId, hashBotToken(token), token.slice(0, 12), JSON.stringify(scopes), now]
  );
  // Tokenul în clar e întors o singură dată, aici.
  res.json({ id: botId, name, photoUri, isBot: true, token, scopes });
}));

app.get('/admin/bots', asyncRoute(async (req, res) => {
  if (requireAdmin(req, res) !== true) return;
  const rows = await allRows(
    `SELECT u.id, u.name, u.photoUri, u.isActive, t.tokenPrefix, t.scopes, t.createdAt, t.lastUsedAt, t.revokedAt
     FROM users u LEFT JOIN bot_tokens t ON t.botId = u.id
     WHERE u.isBot = 1 ORDER BY t.createdAt DESC`
  );
  res.json(rows.map((r) => ({
    id: r.id, name: r.name, photoUri: r.photouri || '', isActive: r.isactive ?? 1,
    tokenPrefix: r.tokenprefix || '', scopes: r.scopes || '[]',
    createdAt: r.createdat || 0, lastUsedAt: r.lastusedat || 0, revokedAt: r.revokedat || 0,
  })));
}));

app.post('/admin/bots/:id/rotate-token', asyncRoute(async (req, res) => {
  if (requireAdmin(req, res) !== true) return;
  const botId = sanitizeId(req.params.id);
  const bot = botId ? await getRow('SELECT id FROM users WHERE id = $1 AND isBot = 1', [botId]) : null;
  if (!bot) return res.status(404).json({ error: 'bot not found' });
  const now = Date.now();
  await runQuery('UPDATE bot_tokens SET revokedAt = $1 WHERE botId = $2 AND revokedAt = 0', [now, botId]);
  const token = issueBotToken();
  await runQuery(
    'INSERT INTO bot_tokens (botId, tokenHash, tokenPrefix, scopes, createdAt, lastUsedAt, revokedAt) VALUES ($1, $2, $3, $4, $5, 0, 0)',
    [botId, hashBotToken(token), token.slice(0, 12), JSON.stringify(BOT_DEFAULT_SCOPES), now]
  );
  res.json({ id: botId, token, scopes: BOT_DEFAULT_SCOPES });
}));

app.post('/admin/bots/:id/revoke', asyncRoute(async (req, res) => {
  if (requireAdmin(req, res) !== true) return;
  const botId = sanitizeId(req.params.id);
  const bot = botId ? await getRow('SELECT id FROM users WHERE id = $1 AND isBot = 1', [botId]) : null;
  if (!bot) return res.status(404).json({ error: 'bot not found' });
  await runQuery('UPDATE bot_tokens SET revokedAt = $1 WHERE botId = $2 AND revokedAt = 0', [Date.now(), botId]);
  await runQuery('UPDATE users SET isActive = 0 WHERE id = $1', [botId]);
  res.json({ id: botId, revoked: true });
}));

app.delete('/admin/bots/:id', asyncRoute(async (req, res) => {
  if (requireAdmin(req, res) !== true) return;
  const botId = sanitizeId(req.params.id);
  const bot = botId ? await getRow('SELECT id FROM users WHERE id = $1 AND isBot = 1', [botId]) : null;
  if (!bot) return res.status(404).json({ error: 'bot not found' });
  const client = await pool.connect();
  try {
    await client.query('BEGIN');
    await client.query('DELETE FROM bot_tokens WHERE botId = $1', [botId]);
    await client.query('DELETE FROM friendships WHERE userId = $1 OR friendId = $1', [botId]);
    await client.query('DELETE FROM comments WHERE authorId = $1', [botId]);
    await client.query('DELETE FROM likes WHERE userId = $1', [botId]);
    await client.query('DELETE FROM feed_posts WHERE authorId = $1', [botId]);
    await client.query('DELETE FROM leaderboard_entries WHERE userId = $1', [botId]);
    await client.query('DELETE FROM user_badges WHERE userId = $1', [botId]);
    await client.query('DELETE FROM streaks WHERE userId = $1', [botId]);
    await client.query('DELETE FROM challenge_entries WHERE userId = $1', [botId]);
    await client.query('DELETE FROM users WHERE id = $1', [botId]);
    await client.query('COMMIT');
  } catch (e) {
    await client.query('ROLLBACK').catch(() => {});
    throw e;
  } finally {
    client.release();
  }
  res.json({ id: botId, deleted: true });
}));

// Botul schimbă tokenul opac pe un custom token Firebase (claim bot:true),
// cu care se autentifică în Firestore pentru chat.
app.post('/bots/me/firebase-token', enforceAuth, asyncRoute(async (req, res) => {
  if (!req.isBot) return res.status(403).json({ error: 'Bots only' });
  if (admin.apps.length === 0) return res.status(503).json({ error: 'firebase admin not configured' });
  const customToken = await admin.auth().createCustomToken(req.authUserId, { bot: true });
  res.json({ customToken });
}));

// =============================================
// ADMIN: CLEANUP TEST USERS
// =============================================
// Șterge complet conturile de test (id TEST* sau nume care conține „Test") din toate
// tabelele: users, friendships, leaderboard, streaks, badges, posts, comments, likes
// și toate tabelele sync_*. Protejat cu header X-Admin-Key.
app.post('/admin/cleanup-test-users', asyncRoute(async (req, res) => {
  if (requireAdmin(req, res) !== true) return;

  const targets = await allRows("SELECT id, name FROM users WHERE id LIKE 'TEST%' OR name LIKE '%Test%'");
  if (targets.length === 0) return res.json({ success: true, deleted: 0 });

  const ids = targets.map((t) => t.id);
  const ph = ids.map((_, i) => `$${i + 1}`).join(',');

  const client = await pool.connect();
  try {
    await client.query('BEGIN');
    // Prietenii (ambele direcții) și cereri pendente
    await client.query(`DELETE FROM friendships WHERE userId IN (${ph}) OR friendId IN (${ph})`, ids);
    // Leaderboard
    await client.query(`DELETE FROM leaderboard_entries WHERE userId IN (${ph})`, ids);
    // Streaks + badges
    await client.query(`DELETE FROM streaks WHERE userId IN (${ph})`, ids);
    await client.query(`DELETE FROM user_badges WHERE userId IN (${ph})`, ids);
    // Posturi ale userilor de test + comentariile/like-urile lor
    const posts = (await client.query(`SELECT id FROM feed_posts WHERE authorId IN (${ph})`, ids)).rows;
    const postIds = posts.map((p) => p.id);
    if (postIds.length > 0) {
      const pph = postIds.map((_, i) => `$${i + 1}`).join(',');
      await client.query(`DELETE FROM comments WHERE postId IN (${pph})`, postIds);
      await client.query(`DELETE FROM likes WHERE postId IN (${pph})`, postIds);
      await client.query(`DELETE FROM feed_posts WHERE id IN (${pph})`, postIds);
    }
    await client.query(`DELETE FROM comments WHERE authorId IN (${ph})`, ids);
    await client.query(`DELETE FROM likes WHERE userId IN (${ph})`, ids);
    // Toate tabelele sync_ cu coloană userId
    for (const [table, cfg] of Object.entries(SYNC_TABLES)) {
      if (cfg.userCol) {
        await client.query(`DELETE FROM sync_${table} WHERE ${cfg.userCol} IN (${ph})`, ids);
      }
    }
    // În final, userii înșiși
    await client.query(`DELETE FROM users WHERE id IN (${ph})`, ids);
    await client.query('COMMIT');
  } catch (e) {
    await client.query('ROLLBACK');
    throw e;
  } finally {
    client.release();
  }

  res.json({ success: true, deleted: targets.length, users: targets.map((t) => t.id) });
}));

// =============================================
// ERROR HANDLING MIDDLEWARE
// =============================================
app.use((err, req, res, _next) => {
  console.error('Unhandled error:', err.message);
  if (err.message === 'Not allowed by CORS') {
    return res.status(403).json({ error: 'Origin not allowed' });
  }
  res.status(500).json({ error: 'Internal server error' });
});

// =============================================
// ROOT / START
// =============================================
app.get('/', enforceAuth, asyncRoute(async (_req, res) => {
  const userRow = await getRow('SELECT COUNT(*)::int as c FROM users');
  const postRow = await getRow('SELECT COUNT(*)::int as c FROM feed_posts');
  const friendRow = await getRow("SELECT COUNT(*)::int as c FROM friendships WHERE status = 'accepted'");
  res.json({
    name: 'Kinetic API',
    version: '2.1.0',
    status: 'running',
    database: 'postgresql',
    stats: { users: userRow.c, posts: postRow.c, friendships: friendRow.c },
    endpoints: [
      'GET /health',
      'POST /vision/food', 'POST /vision/feedback', 'GET /vision/stats',
      'POST /users', 'GET /users/:id', 'GET /users/:id/export', 'GET /users/search?q=', 'DELETE /users/:id',
      'POST /friends/request', 'GET /friends/incoming/:userId', 'POST /friends/accept', 'POST /friends/reject', 'POST /friends/remove', 'GET /friends/:userId',
      'POST /posts', 'GET /feed?limit=&offset=', 'GET /posts/author/:authorId?limit=&offset=',
      'POST /comments', 'GET /comments/:postId', 'POST /posts/:postId/like', 'DELETE /posts/:postId/like', 'GET /posts/:postId/likes/count', 'GET /posts/:postId/liked/:userId',
      'POST /leaderboard', 'GET /leaderboard?metric=&limit=&offset=',
      'POST /workouts/log', 'GET /streaks/:userId', 'GET /badges', 'GET /badges/user/:userId', 'POST /badges/award'
    ]
  });
}));

async function init() {
  await waitForDb();
  await migrateSchema();
  // Tabelele de cost/cache pentru scanarea foto (create aditiv, NU prin SCHEMA_SQL).
  await ensureVisionTables();
  await ensureBotTables();
  // Curăță estimările expirate (nu păstrăm imagini, doar rezultatul JSON).
  await pool.query('DELETE FROM vision_cache WHERE createdAt < $1', [Date.now() - VISION_CACHE_TTL_MS]);
  // Exercise ID + alias-uri — coloane noi pe tabele existente (aditiv, fără pierdere de date).
  await ensureColumn('sync_exercitii', 'exerciseId', 'TEXT NOT NULL DEFAULT \'\'');
  await ensureColumn('sync_exercitii', 'setType', 'TEXT NOT NULL DEFAULT \'working\'');
  await ensureColumn('sync_exercitii', 'rpe', 'BIGINT NOT NULL DEFAULT 0');
  await ensureColumn('sync_exercises', 'exerciseId', 'TEXT NOT NULL DEFAULT \'\'');
  await ensureColumn('sync_template_exercises', 'exerciseId', 'TEXT NOT NULL DEFAULT \'\'');
  await ensureColumn('sync_personal_records', 'exerciseId', 'TEXT NOT NULL DEFAULT \'\'');
  await ensureColumn('sync_exercise_metadata', 'exerciseId', 'TEXT NOT NULL DEFAULT \'\'');
  await loadNumericColumns();
  await seedBadges();
  app.listen(PORT, '0.0.0.0', () => {
    console.log(`Kinetic backend v2.1.0 running on http://0.0.0.0:${PORT} (PostgreSQL)`);
  });
}

// Pornirea reală (DB + listen) se face doar când fișierul e rulat direct
// (`npm start` / `node index.js`). Testele importă app-ul fără Postgres.
if (require.main === module) {
  init().catch((e) => {
    console.error('FATAL: backend failed to initialize:', e.message);
    process.exit(1);
  });
}

module.exports = {
  app,
  init,
  sanitizeId,
  sanitizeString,
  sanitizeInt,
  sanitizeFloat,
  MAX_ID_LEN,
  MAX_STRING_LEN,
};
