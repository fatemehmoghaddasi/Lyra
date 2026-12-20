package com.example.data.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `deleted_local_musics` (
                `musicId` TEXT NOT NULL,
                PRIMARY KEY(`musicId`)
            )
            """.trimIndent()
        )
    }
}