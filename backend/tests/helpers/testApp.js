'use strict';

/**
 * Încarcă app-ul Express din backend/index.js IZOLAT de infrastructură:
 *  - firebase-admin e înlocuit cu un verificator de token fals (uid-uri fixe);
 *  - pg e înlocuit cu un Pool în memorie (fără Postgres);
 *  - init() nu rulează, pentru că index.js pornește serverul doar când e rulat direct.
 *
 * Astfel testele nu ating date reale și nu au nevoie de .env sau de cont Firebase.
 */

const Module = require('node:module');
const path = require('node:path');

process.env.NODE_ENV = 'test';
process.env.DATABASE_URL = 'postgres://test:test@127.0.0.1:5432/kinetic_test';
process.env.ADMIN_KEY = 'test-admin-key';

// ── Token-uri valide pentru teste ──
const TOKENS = {
  'token-user-a': 'userA',
  'token-user-b': 'userB',
  'token-admin': 'adminUser',
};

const userRows = new Map([
  [
    'userA',
    {
      id: 'userA',
      name: 'Andrei Test',
      photouri: '',
      fcmtoken: 'secret-push-token',
      totalvolume: 12000,
      workoutcount: 77,
      isbot: 0,
      lastseen: 1700000000000,
      createdat: 1600000000000,
      isactive: 1,
    },
  ],
]);

const fakeAdmin = {
  apps: [],
  initializeApp() {},
  credential: { cert: () => ({}) },
  auth: () => ({
    verifyIdToken: async (token) => {
      const uid = TOKENS[token];
      if (!uid) throw new Error('invalid id token');
      if (token === 'token-admin') {
        return { uid, email: 'dan.hioara@gmail.com', email_verified: true };
      }
      return { uid };
    },
    createCustomToken: async () => 'fake-custom-token',
  }),
  messaging: () => ({ send: async () => 'message-id' }),
};

function rowKey(text, params) {
  return params && params[0];
}

const botTokens = new Map(); // tokenHash -> { botId, tokenHash, scopes, revokedAt }

class FakePool {
  async query(text, params = []) {
    const sql = String(text).replace(/\s+/g, ' ').trim();

    // Crearea/actualizarea profilului
    if (/^INSERT INTO users/i.test(sql)) {
      const [id, name, photoUri, fcmToken, totalVolume, workoutCount] = params;
      const existing = userRows.get(id) || {};
      userRows.set(id, {
        ...existing,
        id,
        name,
        photouri: photoUri,
        fcmtoken: fcmToken,
        totalvolume: totalVolume,
        workoutcount: workoutCount,
        isactive: 1,
        isbot: /isBot/.test(sql) ? 1 : (existing.isbot || 0),
      });
      return { rows: [] };
    }

    // Citire profil după id
    if (/^SELECT \* FROM users WHERE id = \$1/i.test(sql)) {
      const row = userRows.get(rowKey(text, params));
      return { rows: row ? [{ ...row }] : [] };
    }

    // Tokenuri de bot (hash -> rind)
    if (/^INSERT INTO bot_tokens/i.test(sql)) {
      const [botId, tokenHash, tokenPrefix, scopes, createdAt] = params;
      botTokens.set(tokenHash, { botId, tokenHash, tokenPrefix, scopes, createdAt, revokedAt: 0 });
      return { rows: [] };
    }
    if (/FROM bot_tokens WHERE tokenHash/i.test(sql)) {
      const row = botTokens.get(params[0]);
      return { rows: row && row.revokedAt === 0 ? [{ ...row }] : [] };
    }
    if (/^UPDATE bot_tokens SET revokedAt/i.test(sql)) {
      for (const row of botTokens.values()) if (row.botId === params[1]) row.revokedAt = params[0];
      return { rows: [] };
    }
    if (/^UPDATE bot_tokens/i.test(sql)) return { rows: [] };

    // Verificarea că un user e bot (coloana isBot)
    if (/FROM users WHERE id/i.test(sql) && /isBot/i.test(sql)) {
      const row = userRows.get(params[0]);
      return { rows: row && row.isbot ? [{ id: row.id }] : [] };
    }

    // Prietenie acceptată userA <-> userB (pentru areFriends / chat/notify)
    if (/FROM friendships/i.test(sql)) {
      const [a, b] = params;
      const pair = new Set([a, b]);
      if (pair.has('userA') && pair.has('userB') && pair.size === 2) {
        return { rows: [{ userid: 'userA', friendid: 'userB', status: 'accepted' }] };
      }
      return { rows: [] };
    }

    // UPDATE users SET isActive (revocare bot)
    if (/^UPDATE users/i.test(sql)) return { rows: [] };

    // Statistici din ruta "/"
    if (/^SELECT COUNT\(\*\)/i.test(sql)) return { rows: [{ c: 0 }] };

    // Orice altă interogare: rezultat gol, suficient pentru testele de auth/validare
    return { rows: [] };
  }

  async connect() {
    return {
      query: async () => ({ rows: [] }),
      release() {},
    };
  }

  async end() {}
}

const fakePg = {
  Pool: FakePool,
  types: { setTypeParser() {} },
};

// Interceptăm modulele DOAR la încărcarea index.js, apoi restaurăm.
const originalLoad = Module._load;
Module._load = function (request, parent, isMain) {
  if (request === 'firebase-admin') return fakeAdmin;
  if (request === 'pg') return fakePg;
  return originalLoad.call(this, request, parent, isMain);
};

let backend;
try {
  backend = require(path.join(__dirname, '..', '..', 'index.js'));
} finally {
  Module._load = originalLoad;
}

const { app } = backend;

function request(baseUrl, method, urlPath, { token, adminKey, body, headers = {} } = {}) {
  const h = { ...headers };
  if (token) h.Authorization = `Bearer ${token}`;
  if (adminKey) h['x-admin-key'] = adminKey;
  if (body !== undefined) h['Content-Type'] = 'application/json';
  return fetch(`${baseUrl}${urlPath}`, {
    method,
    headers: h,
    body: body === undefined ? undefined : JSON.stringify(body),
  });
}

async function startServer() {
  const server = await new Promise((resolve) => {
    const s = app.listen(0, '127.0.0.1', () => resolve(s));
  });
  const { port } = server.address();
  return {
    baseUrl: `http://127.0.0.1:${port}`,
    close: () => new Promise((resolve) => server.close(resolve)),
  };
}

module.exports = {
  startServer,
  request,
  backend,
  TOKENS,
};
