'use strict';

/**
 * Laborator 9 — testare tehnică API Kinetic.
 * Rulează cu: npm test   (node --test)
 *
 * Acoperă exact cerințele fișei:
 *   1. 401 fără token
 *   2. 403 cu rol greșit (acces la datele altui cont)
 *   3. 400 la date invalide
 *   4. funcționalitate principală — caz bun
 *   5. caz limită (trunchiere / resursă inexistentă)
 *   6. teste unitare pe funcții cu logică proprie
 */

const { test, describe, before, after } = require('node:test');
const assert = require('node:assert/strict');
const { startServer, request, backend } = require('./helpers/testApp');

let server;

before(async () => {
  server = await startServer();
});

after(async () => {
  await server.close();
});

describe('Autorizare (401)', () => {
  test('GET /users/:id fără token → 401', async () => {
    const res = await request(server.baseUrl, 'GET', '/users/userA');
    assert.equal(res.status, 401);
    const body = await res.json();
    assert.equal(body.error, 'Authentication required');
  });

  test('POST /users fără token → 401', async () => {
    const res = await request(server.baseUrl, 'POST', '/users', {
      body: { id: 'userA', name: 'Andrei' },
    });
    assert.equal(res.status, 401);
  });

  test('token invalid → 401 (nu trece de verifyIdToken)', async () => {
    const res = await request(server.baseUrl, 'GET', '/users/userA', {
      token: 'token-fals',
    });
    assert.equal(res.status, 401);
  });
});

describe('Rol greșit (403)', () => {
  test('POST /users cu token userA dar id userB → 403', async () => {
    const res = await request(server.baseUrl, 'POST', '/users', {
      token: 'token-user-a',
      body: { id: 'userB', name: 'Intrus' },
    });
    assert.equal(res.status, 403);
    const body = await res.json();
    assert.equal(body.error, 'Forbidden: not your data');
  });

  test('același user poate scrie propriul profil → 200', async () => {
    const res = await request(server.baseUrl, 'POST', '/users', {
      token: 'token-user-a',
      body: { id: 'userA', name: 'Andrei Test' },
    });
    assert.equal(res.status, 200);
  });
});

describe('Date invalide (400)', () => {
  test('POST /users fără id → 400', async () => {
    const res = await request(server.baseUrl, 'POST', '/users', {
      token: 'token-user-a',
      body: { name: 'Fără id' },
    });
    assert.equal(res.status, 400);
    const body = await res.json();
    assert.equal(body.error, 'id required');
  });

  test('POST /users cu id doar spații → 400', async () => {
    const res = await request(server.baseUrl, 'POST', '/users', {
      token: 'token-user-a',
      body: { id: '    ' },
    });
    assert.equal(res.status, 400);
  });
});

describe('Funcționalitate principală', () => {
  test('caz bun: GET /users/userA → 200 cu profilul propriu', async () => {
    const res = await request(server.baseUrl, 'GET', '/users/userA', {
      token: 'token-user-a',
    });
    assert.equal(res.status, 200);
    const body = await res.json();
    assert.equal(body.id, 'userA');
    assert.equal(body.name, 'Andrei Test');
    // Tokenul de push nu trebuie să iasă niciodată din server
    assert.equal(body.fcmToken, undefined);
    assert.equal(body.fcmtoken, undefined);
  });

  test('caz limită: 404 pentru un utilizator inexistent', async () => {
    const res = await request(server.baseUrl, 'GET', '/users/ghost', {
      token: 'token-user-a',
    });
    assert.equal(res.status, 404);
  });

  test('caz limită: numele mai lung de 500 caractere e trunchiat', async () => {
    const longName = 'A'.repeat(600);
    const res = await request(server.baseUrl, 'POST', '/users', {
      token: 'token-user-a',
      body: { id: 'userA', name: longName },
    });
    assert.equal(res.status, 200);
    const body = await res.json();
    assert.equal(body.name.length, 500);
  });

  test('antete de securitate pe răspuns', async () => {
    const res = await request(server.baseUrl, 'GET', '/users/userA', {
      token: 'token-user-a',
    });
    assert.equal(res.headers.get('cache-control'), 'no-store');
    assert.equal(res.headers.get('x-frame-options'), 'DENY');
    assert.equal(res.headers.get('x-content-type-options'), 'nosniff');
  });
});

describe('Teste unitare — sanitizare input', () => {
  const { sanitizeId, sanitizeString, sanitizeInt, sanitizeFloat } = backend;

  test('sanitizeId elimină caracterele periculoase', () => {
    assert.equal(sanitizeId('abc<script>alert(1)</script>'), 'abcscriptalert1script');
    assert.equal(sanitizeId('  user_1-test:x  '), 'user_1-test:x');
    assert.equal(sanitizeId(undefined), '');
  });

  test('sanitizeInt limitează la intervalul cerut', () => {
    assert.equal(sanitizeInt('abc', 0), 0);
    assert.equal(sanitizeInt(99999, 0, 0, 10000), 10000);
    assert.equal(sanitizeInt(-40, 0, 0, 10000), 0);
  });

  test('sanitizeFloat limitează greutățile negative la 0', () => {
    assert.equal(sanitizeFloat(-5, 0, 0, 100), 0);
    assert.equal(sanitizeFloat('12.5'), 12.5);
    assert.equal(sanitizeFloat('xyz', 3), 3);
  });

  test('sanitizeString taie spațiile și lungimea', () => {
    assert.equal(sanitizeString('  Piept  '), 'Piept');
    assert.equal(sanitizeString('x'.repeat(700)).length, 500);
  });
});
