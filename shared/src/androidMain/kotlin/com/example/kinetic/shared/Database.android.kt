package com.example.kinetic.shared

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver

private var appContext: Context? = null

/** Call once from Application.onCreate before any shared DB access. */
fun initKineticShared(context: Context) {
    appContext = context.applicationContext
}

actual fun kineticDatabaseBuilder(): RoomDatabase.Builder<KineticDatabase> {
    val ctx = checkNotNull(appContext) { "initKineticShared() not called" }
    val path = ctx.getDatabasePath("kinetic-shared.db").absolutePath
    return Room.databaseBuilder<KineticDatabase>(context = ctx, name = path)
        .setDriver(BundledSQLiteDriver())
}
