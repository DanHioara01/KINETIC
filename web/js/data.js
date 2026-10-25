/*
 * Laborator 5 — Pasul 2: date mock
 *
 * Entitatea principală: `sync_antrenamente` (Laboratorul 3; sursa: backend/index.js → SCHEMA_SQL).
 * Atributele sunt identice cu schema bazei de date:
 *   uuid TEXT PRIMARY KEY · userId TEXT · grupaMusculara TEXT · data BIGINT (epoch ms)
 *   notes TEXT · totalWeight DOUBLE PRECISION · updatedAt BIGINT (epoch ms)
 *
 * `totalWeight` = Σ (greutateKg × repetari) pentru seturile din `sync_exercitii`,
 * pentru același `antrenamentUuid` — verificat la randare.
 *
 * Numerele de exerciții (`exerciseId`) și numele vin din catalogul aplicației:
 * Pentru Kinetic/fitness_exercises.csv. `userId` este TEXT, ca în tabelul `users`.
 */
window.KINETIC_MOCK = {
  sync_antrenamente: [
    {
      uuid: '8c1f4a2e-3d7b-4e59-9a06-c2f5b1d7e410',
      userId: 'usr_7Kd9xQ2mN5pLvT8sR1dF6jH4',
      grupaMusculara: 'Piept',
      data: 1792596600000,          // 21.10.2026, 18:30 (Europe/Bucharest)
      notes: 'Bench greu pe seria a doua. Flotările la final, până la eșec.',
      totalWeight: 1950,
      updatedAt: 1792602000000
    },
    {
      uuid: '5b93d7c1-0a48-4f26-8e13-7d2a9c6b0f52',
      userId: 'usr_7Kd9xQ2mN5pLvT8sR1dF6jH4',
      grupaMusculara: 'Spate',
      data: 1792512900000,          // 20.10.2026, 19:15
      notes: 'Tracțiuni la bare, 8 pe serie fără greutate adăugată. Deadlift curat.',
      totalWeight: 2700,
      updatedAt: 1792518300000
    },
    {
      uuid: '2e6ab4d9-91c5-4b08-b7f2-4a83e0c915bd',
      userId: 'usr_7Kd9xQ2mN5pLvT8sR1dF6jH4',
      grupaMusculara: 'Picioare',
      data: 1792306800000,          // 18.10.2026, 10:00
      notes: 'Antrenament de dimineață. Front squat tehnic, fără eșec.',
      totalWeight: 1776,
      updatedAt: 1792312200000
    },
    {
      uuid: 'f0c72e15-6b34-49ad-a5c8-1e9f70b3d864',
      userId: 'usr_7Kd9xQ2mN5pLvT8sR1dF6jH4',
      grupaMusculara: 'Brațe',
      data: 1792165500000,          // 16.10.2026, 18:45
      notes: 'Bicepși la bară, triceps la haltere. Ultima serie cu RPE 9.',
      totalWeight: 1650,
      updatedAt: 1792170900000
    },
    {
      uuid: 'a4d81f60-2c97-45b3-8e70-6b5c9d2a1f38',
      userId: 'usr_7Kd9xQ2mN5pLvT8sR1dF6jH4',
      grupaMusculara: 'Piept',
      data: 1791907200000,          // 13.10.2026, 19:00
      notes: 'Zi de volum, greutăți mai mici, pauze scurte.',
      totalWeight: 2010,
      updatedAt: 1791912600000
    }
  ],

  /* Seturi logate, legate de antrenament prin `antrenamentUuid` (1-N, ca în baza de date). */
  sync_exercitii: [
    // 8c1f4a2e… — Piept, 21.10.2026
    { uuid: 'w1-e1-s1', antrenamentUuid: '8c1f4a2e-3d7b-4e59-9a06-c2f5b1d7e410', numeExercitiu: 'barbell bench press',          exerciseId: '0025', setIndex: 1, greutateKg: 60,   repetari: 8,  setType: 'working', rpe: 7,   notes: '', updatedAt: 1792598400000 },
    { uuid: 'w1-e1-s2', antrenamentUuid: '8c1f4a2e-3d7b-4e59-9a06-c2f5b1d7e410', numeExercitiu: 'barbell bench press',          exerciseId: '0025', setIndex: 2, greutateKg: 65,   repetari: 6,  setType: 'working', rpe: 8,   notes: '', updatedAt: 1792598700000 },
    { uuid: 'w1-e1-s3', antrenamentUuid: '8c1f4a2e-3d7b-4e59-9a06-c2f5b1d7e410', numeExercitiu: 'barbell bench press',          exerciseId: '0025', setIndex: 3, greutateKg: 60,   repetari: 8,  setType: 'working', rpe: 8,   notes: '', updatedAt: 1792599000000 },
    { uuid: 'w1-e2-s1', antrenamentUuid: '8c1f4a2e-3d7b-4e59-9a06-c2f5b1d7e410', numeExercitiu: 'dumbbell incline bench press', exerciseId: '0314', setIndex: 1, greutateKg: 20,   repetari: 10, setType: 'working', rpe: 7,   notes: '', updatedAt: 1792599300000 },
    { uuid: 'w1-e2-s2', antrenamentUuid: '8c1f4a2e-3d7b-4e59-9a06-c2f5b1d7e410', numeExercitiu: 'dumbbell incline bench press', exerciseId: '0314', setIndex: 2, greutateKg: 20,   repetari: 10, setType: 'working', rpe: 8,   notes: '', updatedAt: 1792599600000 },
    { uuid: 'w1-e2-s3', antrenamentUuid: '8c1f4a2e-3d7b-4e59-9a06-c2f5b1d7e410', numeExercitiu: 'dumbbell incline bench press', exerciseId: '0314', setIndex: 3, greutateKg: 20,   repetari: 10, setType: 'working', rpe: 9,   notes: '', updatedAt: 1792599900000 },
    { uuid: 'w1-e3-s1', antrenamentUuid: '8c1f4a2e-3d7b-4e59-9a06-c2f5b1d7e410', numeExercitiu: 'push-up',                      exerciseId: '0662', setIndex: 1, greutateKg: 0,    repetari: 15, setType: 'working', rpe: 8,   notes: 'corp', updatedAt: 1792601100000 },
    { uuid: 'w1-e3-s2', antrenamentUuid: '8c1f4a2e-3d7b-4e59-9a06-c2f5b1d7e410', numeExercitiu: 'push-up',                      exerciseId: '0662', setIndex: 2, greutateKg: 0,    repetari: 15, setType: 'working', rpe: 9,   notes: 'corp', updatedAt: 1792601400000 },
    { uuid: 'w1-e3-s3', antrenamentUuid: '8c1f4a2e-3d7b-4e59-9a06-c2f5b1d7e410', numeExercitiu: 'push-up',                      exerciseId: '0662', setIndex: 3, greutateKg: 0,    repetari: 12, setType: 'working', rpe: 10,  notes: 'la eșec', updatedAt: 1792601700000 },

    // 5b93d7c1… — Spate, 20.10.2026
    { uuid: 'w2-e1-s1', antrenamentUuid: '5b93d7c1-0a48-4f26-8e13-7d2a9c6b0f52', numeExercitiu: 'pull-up',                 exerciseId: '0652', setIndex: 1, greutateKg: 0,   repetari: 8, setType: 'working', rpe: 7,  notes: 'corp', updatedAt: 1792514100000 },
    { uuid: 'w2-e1-s2', antrenamentUuid: '5b93d7c1-0a48-4f26-8e13-7d2a9c6b0f52', numeExercitiu: 'pull-up',                 exerciseId: '0652', setIndex: 2, greutateKg: 0,   repetari: 8, setType: 'working', rpe: 8,  notes: 'corp', updatedAt: 1792514400000 },
    { uuid: 'w2-e1-s3', antrenamentUuid: '5b93d7c1-0a48-4f26-8e13-7d2a9c6b0f52', numeExercitiu: 'pull-up',                 exerciseId: '0652', setIndex: 3, greutateKg: 0,   repetari: 6, setType: 'working', rpe: 9,  notes: 'corp', updatedAt: 1792514700000 },
    { uuid: 'w2-e2-s1', antrenamentUuid: '5b93d7c1-0a48-4f26-8e13-7d2a9c6b0f52', numeExercitiu: 'alternate lateral pulldown', exerciseId: '0007', setIndex: 1, greutateKg: 35,  repetari: 12, setType: 'working', rpe: 7,  notes: '', updatedAt: 1792515000000 },
    { uuid: 'w2-e2-s2', antrenamentUuid: '5b93d7c1-0a48-4f26-8e13-7d2a9c6b0f52', numeExercitiu: 'alternate lateral pulldown', exerciseId: '0007', setIndex: 2, greutateKg: 35,  repetari: 12, setType: 'working', rpe: 8,  notes: '', updatedAt: 1792515300000 },
    { uuid: 'w2-e2-s3', antrenamentUuid: '5b93d7c1-0a48-4f26-8e13-7d2a9c6b0f52', numeExercitiu: 'alternate lateral pulldown', exerciseId: '0007', setIndex: 3, greutateKg: 35,  repetari: 12, setType: 'working', rpe: 8,  notes: '', updatedAt: 1792515600000 },
    { uuid: 'w2-e3-s1', antrenamentUuid: '5b93d7c1-0a48-4f26-8e13-7d2a9c6b0f52', numeExercitiu: 'barbell deadlift',        exerciseId: '0032', setIndex: 1, greutateKg: 80,  repetari: 6, setType: 'working', rpe: 7,  notes: '', updatedAt: 1792515900000 },
    { uuid: 'w2-e3-s2', antrenamentUuid: '5b93d7c1-0a48-4f26-8e13-7d2a9c6b0f52', numeExercitiu: 'barbell deadlift',        exerciseId: '0032', setIndex: 2, greutateKg: 80,  repetari: 6, setType: 'working', rpe: 8,  notes: '', updatedAt: 1792516200000 },
    { uuid: 'w2-e3-s3', antrenamentUuid: '5b93d7c1-0a48-4f26-8e13-7d2a9c6b0f52', numeExercitiu: 'barbell deadlift',        exerciseId: '0032', setIndex: 3, greutateKg: 80,  repetari: 6, setType: 'working', rpe: 9,  notes: '', updatedAt: 1792516500000 },

    // 2e6ab4d9… — Picioare, 18.10.2026
    { uuid: 'w3-e1-s1', antrenamentUuid: '2e6ab4d9-91c5-4b08-b7f2-4a83e0c915bd', numeExercitiu: 'barbell front squat',   exerciseId: '0042', setIndex: 1, greutateKg: 50,   repetari: 8, setType: 'working', rpe: 7,  notes: '', updatedAt: 1792308000000 },
    { uuid: 'w3-e1-s2', antrenamentUuid: '2e6ab4d9-91c5-4b08-b7f2-4a83e0c915bd', numeExercitiu: 'barbell front squat',   exerciseId: '0042', setIndex: 2, greutateKg: 50,   repetari: 8, setType: 'working', rpe: 8,  notes: '', updatedAt: 1792308300000 },
    { uuid: 'w3-e1-s3', antrenamentUuid: '2e6ab4d9-91c5-4b08-b7f2-4a83e0c915bd', numeExercitiu: 'barbell front squat',   exerciseId: '0042', setIndex: 3, greutateKg: 50,   repetari: 8, setType: 'working', rpe: 8,  notes: '', updatedAt: 1792308600000 },
    { uuid: 'w3-e2-s1', antrenamentUuid: '2e6ab4d9-91c5-4b08-b7f2-4a83e0c915bd', numeExercitiu: 'walking lunge',        exerciseId: '1460', setIndex: 1, greutateKg: 16,   repetari: 12, setType: 'working', rpe: 7,  notes: 'cu gantere', updatedAt: 1792309200000 },
    { uuid: 'w3-e2-s2', antrenamentUuid: '2e6ab4d9-91c5-4b08-b7f2-4a83e0c915bd', numeExercitiu: 'walking lunge',        exerciseId: '1460', setIndex: 2, greutateKg: 16,   repetari: 12, setType: 'working', rpe: 8,  notes: 'cu gantere', updatedAt: 1792309500000 },
    { uuid: 'w3-e2-s3', antrenamentUuid: '2e6ab4d9-91c5-4b08-b7f2-4a83e0c915bd', numeExercitiu: 'walking lunge',        exerciseId: '1460', setIndex: 3, greutateKg: 16,   repetari: 12, setType: 'working', rpe: 9,  notes: 'cu gantere', updatedAt: 1792309800000 },
    { uuid: 'w3-e3-s1', antrenamentUuid: '2e6ab4d9-91c5-4b08-b7f2-4a83e0c915bd', numeExercitiu: 'hanging leg raise',    exerciseId: '0472', setIndex: 1, greutateKg: 0,    repetari: 12, setType: 'working', rpe: 7,  notes: 'corp', updatedAt: 1792310700000 },
    { uuid: 'w3-e3-s2', antrenamentUuid: '2e6ab4d9-91c5-4b08-b7f2-4a83e0c915bd', numeExercitiu: 'hanging leg raise',    exerciseId: '0472', setIndex: 2, greutateKg: 0,    repetari: 12, setType: 'working', rpe: 8,  notes: 'corp', updatedAt: 1792311000000 },
    { uuid: 'w3-e3-s3', antrenamentUuid: '2e6ab4d9-91c5-4b08-b7f2-4a83e0c915bd', numeExercitiu: 'hanging leg raise',    exerciseId: '0472', setIndex: 3, greutateKg: 0,    repetari: 10, setType: 'working', rpe: 9,  notes: 'corp', updatedAt: 1792311300000 },

    // f0c72e15… — Brațe, 16.10.2026
    { uuid: 'w4-e1-s1', antrenamentUuid: 'f0c72e15-6b34-49ad-a5c8-1e9f70b3d864', numeExercitiu: 'barbell curl',                          exerciseId: '0031', setIndex: 1, greutateKg: 25, repetari: 10, setType: 'working', rpe: 7, notes: '', updatedAt: 1792166700000 },
    { uuid: 'w4-e1-s2', antrenamentUuid: 'f0c72e15-6b34-49ad-a5c8-1e9f70b3d864', numeExercitiu: 'barbell curl',                          exerciseId: '0031', setIndex: 2, greutateKg: 25, repetari: 10, setType: 'working', rpe: 8, notes: '', updatedAt: 1792167000000 },
    { uuid: 'w4-e1-s3', antrenamentUuid: 'f0c72e15-6b34-49ad-a5c8-1e9f70b3d864', numeExercitiu: 'barbell curl',                          exerciseId: '0031', setIndex: 3, greutateKg: 25, repetari: 10, setType: 'working', rpe: 9, notes: '', updatedAt: 1792167300000 },
    { uuid: 'w4-e2-s1', antrenamentUuid: 'f0c72e15-6b34-49ad-a5c8-1e9f70b3d864', numeExercitiu: 'barbell lying close-grip triceps extension', exerciseId: '0056', setIndex: 1, greutateKg: 30, repetari: 10, setType: 'working', rpe: 7, notes: '', updatedAt: 1792167900000 },
    { uuid: 'w4-e2-s2', antrenamentUuid: 'f0c72e15-6b34-49ad-a5c8-1e9f70b3d864', numeExercitiu: 'barbell lying close-grip triceps extension', exerciseId: '0056', setIndex: 2, greutateKg: 30, repetari: 10, setType: 'working', rpe: 8, notes: '', updatedAt: 1792168200000 },
    { uuid: 'w4-e2-s3', antrenamentUuid: 'f0c72e15-6b34-49ad-a5c8-1e9f70b3d864', numeExercitiu: 'barbell lying close-grip triceps extension', exerciseId: '0056', setIndex: 3, greutateKg: 30, repetari: 10, setType: 'working', rpe: 9, notes: '', updatedAt: 1792168500000 },
    { uuid: 'w4-e3-s1', antrenamentUuid: 'f0c72e15-6b34-49ad-a5c8-1e9f70b3d864', numeExercitiu: 'triceps dip',                         exerciseId: '0814', setIndex: 1, greutateKg: 0,  repetari: 12, setType: 'working', rpe: 8, notes: 'corp', updatedAt: 1792169600000 },
    { uuid: 'w4-e3-s2', antrenamentUuid: 'f0c72e15-6b34-49ad-a5c8-1e9f70b3d864', numeExercitiu: 'triceps dip',                         exerciseId: '0814', setIndex: 2, greutateKg: 0,  repetari: 12, setType: 'working', rpe: 9, notes: 'corp', updatedAt: 1792169900000 },
    { uuid: 'w4-e3-s3', antrenamentUuid: 'f0c72e15-6b34-49ad-a5c8-1e9f70b3d864', numeExercitiu: 'triceps dip',                         exerciseId: '0814', setIndex: 3, greutateKg: 0,  repetari: 10, setType: 'working', rpe: 10, notes: 'la eșec', updatedAt: 1792170200000 },

    // a4d81f60… — Piept, 13.10.2026
    { uuid: 'w5-e1-s1', antrenamentUuid: 'a4d81f60-2c97-45b3-8e70-6b5c9d2a1f38', numeExercitiu: 'barbell bench press',          exerciseId: '0025', setIndex: 1, greutateKg: 57.5, repetari: 8, setType: 'working', rpe: 7, notes: '', updatedAt: 1791908400000 },
    { uuid: 'w5-e1-s2', antrenamentUuid: 'a4d81f60-2c97-45b3-8e70-6b5c9d2a1f38', numeExercitiu: 'barbell bench press',          exerciseId: '0025', setIndex: 2, greutateKg: 57.5, repetari: 8, setType: 'working', rpe: 8, notes: '', updatedAt: 1791908700000 },
    { uuid: 'w5-e1-s3', antrenamentUuid: 'a4d81f60-2c97-45b3-8e70-6b5c9d2a1f38', numeExercitiu: 'barbell bench press',          exerciseId: '0025', setIndex: 3, greutateKg: 57.5, repetari: 8, setType: 'working', rpe: 9, notes: '', updatedAt: 1791909000000 },
    { uuid: 'w5-e2-s1', antrenamentUuid: 'a4d81f60-2c97-45b3-8e70-6b5c9d2a1f38', numeExercitiu: 'dumbbell incline bench press', exerciseId: '0314', setIndex: 1, greutateKg: 17.5, repetari: 12, setType: 'working', rpe: 7, notes: '', updatedAt: 1791909600000 },
    { uuid: 'w5-e2-s2', antrenamentUuid: 'a4d81f60-2c97-45b3-8e70-6b5c9d2a1f38', numeExercitiu: 'dumbbell incline bench press', exerciseId: '0314', setIndex: 2, greutateKg: 17.5, repetari: 12, setType: 'working', rpe: 8, notes: '', updatedAt: 1791909900000 },
    { uuid: 'w5-e2-s3', antrenamentUuid: 'a4d81f60-2c97-45b3-8e70-6b5c9d2a1f38', numeExercitiu: 'dumbbell incline bench press', exerciseId: '0314', setIndex: 3, greutateKg: 17.5, repetari: 12, setType: 'working', rpe: 9, notes: '', updatedAt: 1791910200000 },
    { uuid: 'w5-e3-s1', antrenamentUuid: 'a4d81f60-2c97-45b3-8e70-6b5c9d2a1f38', numeExercitiu: 'push-up',                      exerciseId: '0662', setIndex: 1, greutateKg: 0,    repetari: 18, setType: 'working', rpe: 8, notes: 'corp', updatedAt: 1791911100000 },
    { uuid: 'w5-e3-s2', antrenamentUuid: 'a4d81f60-2c97-45b3-8e70-6b5c9d2a1f38', numeExercitiu: 'push-up',                      exerciseId: '0662', setIndex: 2, greutateKg: 0,    repetari: 18, setType: 'working', rpe: 9, notes: 'corp', updatedAt: 1791911400000 },
    { uuid: 'w5-e3-s3', antrenamentUuid: 'a4d81f60-2c97-45b3-8e70-6b5c9d2a1f38', numeExercitiu: 'push-up',                      exerciseId: '0662', setIndex: 3, greutateKg: 0,    repetari: 15, setType: 'working', rpe: 10, notes: 'la eșec', updatedAt: 1791911700000 }
  ]
};
