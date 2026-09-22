package com.example.kinetic.shared

import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver

actual fun kineticDatabaseBuilder(): RoomDatabase.Builder<KineticDatabase> =
    Room.inMemoryDatabaseBuilder<KineticDatabase>()
        .setDriver(BundledSQLiteDriver())
