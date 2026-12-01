package com.example.kinetic

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Verifică migrarea 35 → 36 pe o bază reală (instrumented test).
 *
 * Acoperă exact lucrurile care pot strica upgrade-ul:
 *  - indecșii noi sunt creați cu numele pe care Room le așteaptă;
 *  - indecșii UNIQUE nu eșuează când există deja duplicate (rândurile sunt deduplicate);
 *  - indexul orfan `index_deload_weeks_userId` este eliminat, ca validarea schemei să treacă.
 */
@RunWith(AndroidJUnit4::class)
class MigrationTest {

    private val testDb = "migration-35-36-test.db"

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AppDatabase::class.java,
        emptyList(),
        FrameworkSQLiteOpenHelperFactory()
    )

    @Test
    fun migrate35To36_createsIndicesAndDedupesUniqueRows() {
        helper.createDatabase(testDb, 35).use { db ->
            // duplicate care ar face CREATE UNIQUE INDEX să eșueze
            db.execSQL("INSERT INTO likes (postId, userId, createdAt) VALUES (1, 'u1', 0)")
            db.execSQL("INSERT INTO likes (postId, userId, createdAt) VALUES (1, 'u1', 1)")
            db.execSQL("INSERT INTO friendships (userId, friendId, status, createdAt) VALUES ('u1', 'u2', 'accepted', 0)")
            db.execSQL("INSERT INTO friendships (userId, friendId, status, createdAt) VALUES ('u1', 'u2', 'pending', 1)")
            db.execSQL("INSERT INTO user_badges (userId, badgeKey, awardedAt) VALUES ('u1', 'b1', 0)")
            db.execSQL("INSERT INTO user_badges (userId, badgeKey, awardedAt) VALUES ('u1', 'b1', 1)")
            // index orfan dintr-o migrare veche, absent din schema entităților
            db.execSQL("CREATE INDEX IF NOT EXISTS index_deload_weeks_userId ON deload_weeks (userId)")
        }

        helper.runMigrationsAndValidate(testDb, 36, true, AppDatabase.MIGRATION_35_36).use { db ->
            db.query("SELECT COUNT(*) FROM likes WHERE postId = 1 AND userId = 'u1'").use {
                it.moveToFirst()
                assertEquals(1, it.getInt(0))
            }
            db.query("SELECT COUNT(*) FROM friendships WHERE userId = 'u1' AND friendId = 'u2'").use {
                it.moveToFirst()
                assertEquals(1, it.getInt(0))
            }
            db.query("SELECT COUNT(*) FROM user_badges WHERE userId = 'u1' AND badgeKey = 'b1'").use {
                it.moveToFirst()
                assertEquals(1, it.getInt(0))
            }
            db.query("SELECT COUNT(*) FROM sqlite_master WHERE type = 'index' AND name = 'index_deload_weeks_userId'").use {
                it.moveToFirst()
                assertEquals(0, it.getInt(0))
            }
            db.query("SELECT COUNT(*) FROM sqlite_master WHERE type = 'index' AND name = 'index_food_entries_userId_timestamp'").use {
                it.moveToFirst()
                assertEquals(1, it.getInt(0))
            }
        }
    }
}
