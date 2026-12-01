# KINETIC Backend

Backend Node.js + Express + PostgreSQL pentru aplicația KINETIC.

## Pornire

1. Instalează dependențele:
   ```bash
   npm install
   ```
2. Copiază `.env.example` în `.env` și completează valorile.
3. Pornește serverul:
   ```bash
   npm start
   ```
   Serverul ascultă pe `http://localhost:4242` (sau portul din `.env`).

## Endpoint-uri principale

| Metodă | URL | Descriere |
|---|---|---|
| GET | /health | Health check (`{"status":"ok"}`) |
| POST | /users | Creare/actualizare utilizator (auth) |
| GET | /users/:id | Detalii utilizator |
| GET | /users/search?q= | Căutare utilizatori |
| DELETE | /users/:id | Ștergere cont (auth, owner) |
| GET | /users/:id/export | Export date (GDPR) |
| POST | /friends/request | Cerere de prietenie (auth) |
| POST | /friends/accept | Acceptare cerere (auth) |
| POST | /friends/reject | Respingere cerere (auth) |
| POST | /friends/remove | Ștergere prieten (auth) |
| GET | /friends/:userId | Lista prietenilor |
| POST | /posts | Creare postare (auth) |
| GET | /feed | Feed cu paginare |
| GET | /posts/author/:authorId | Postări după autor |
| POST | /comments | Comentariu (auth) |
| GET | /comments/:postId | Comentarii pentru postare |
| POST | /posts/:postId/like | Like (auth) |
| DELETE | /posts/:postId/like | Unlike (auth) |
| GET | /leaderboard | Clasament |
| POST | /leaderboard | Adăugare scor (auth) |
| GET | /challenges/current | Provocarea curentă |
| POST | /challenges/log | Logare repetări (auth) |
| POST | /workouts/log | Logare antrenament (auth) |
| GET | /streaks/:userId | Streak utilizator |
| GET | /badges | Lista badge-uri |
| GET | /badges/user/:userId | Badge-uri utilizator |
| GET | /sync/:table/:userId | Sync date per tabel (auth) |
| POST | /sync/:table/upsert | Upsert (auth) |
| POST | /sync/:table/bulk | Bulk upsert (auth) |
| DELETE | /sync/:table/:uuid | Ștergere (auth) |

## Autentificare

- Bearer token (Firebase ID token) în header `Authorization: Bearer <token>`.
- Rutele de admin/utilizator protejate returnează `401` fără token și `403` pentru rol greșit.

## Baza de date

- PostgreSQL (conexiunea vine din `DATABASE_URL`).
- Schema se creează automat la pornire (`migrateSchema`), cu tabele pentru users, friendships, feed_posts, comments, likes, leaderboard, badges, challenges, sync_* etc.
- Seed: badge-uri implicite (`seedBadges`).