// types/index.ts — Laborator 4, Pasul 4
// Entitatile si atributele din Laboratorul 3 (BAZA_DE_DATE.md).
// Sursa: backend/index.js (SCHEMA_SQL). Mapare: TEXT -> string, numerice -> number.

export interface users {
  id: string;
  name: string;
  photoUri: string;
  fcmToken: string;
  totalVolume: number;
  workoutCount: number;
  lastSeen: number;
  createdAt: number;
  isActive: number;
}

export interface sync_antrenamente {
  uuid: string;
  userId: string;
  grupaMusculara: string;
  data: number;
  notes: string;
  totalWeight: number;
  updatedAt: number;
}

export interface friendships {
  id: number;
  userId: string;
  friendId: string;
  status: string;
  createdAt: number;
}
