package com.example.data.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase


val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS playlist_favorites (
                playlistId INTEGER NOT NULL,
                PRIMARY KEY(playlistId)
            )
            """.trimIndent()
        )
    }
}
