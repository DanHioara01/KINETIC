package com.example.kinetic.shared

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver

internal var sharedAppContext: Context? = null

/** Call once from Application.onCreate before any shared DB/prefs access. */
fun initKineticShared(context: Context) {
    sharedAppContext = context.applicationContext
}

actual fun kineticDatabaseBuilder(): RoomDatabase.Builder<KineticDatabase> {
    val ctx = checkNotNull(sharedAppContext) { "initKineticShared() not called" }
    val path = ctx.getDatabasePath("kinetic-shared.db").absolutePath
    return Room.databaseBuilder<KineticDatabase>(context = ctx, name = path)
        .setDriver(BundledSQLiteDriver())
        // Pre-release: shared DB has no production users yet; destructive
        // fallback avoids writing migrations for every F2 batch.
        .fallbackToDestructiveMigration(dropAllTables = true)
}
