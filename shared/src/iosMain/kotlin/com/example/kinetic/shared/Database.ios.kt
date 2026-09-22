package com.example.kinetic.shared

import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

@OptIn(ExperimentalForeignApi::class)
private fun documentDirectory(): String {
    val dir = NSFileManager.defaultManager.URLForDirectory(
        NSDocumentDirectory, NSUserDomainMask, null, null, null
    )
    return requireNotNull(dir?.path) { "Documents directory unavailable" }
}

actual fun kineticDatabaseBuilder(): RoomDatabase.Builder<KineticDatabase> {
    val path = documentDirectory() + "/kinetic-shared.db"
    return Room.databaseBuilder<KineticDatabase>(name = path)
        .setDriver(BundledSQLiteDriver())
        // Pre-release: see androidMain note.
        .fallbackToDestructiveMigration(dropAllTables = true)
}
