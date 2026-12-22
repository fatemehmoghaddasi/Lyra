package com.example.data.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_6_7 = object : Migration(6, 7) {

    override fun migrate(db: SupportSQLiteDatabase) {

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS recently_played_playlists (
                playlistId INTEGER NOT NULL,
                name TEXT NOT NULL,
                imageUri TEXT,
                playedAt INTEGER NOT NULL,
                PRIMARY KEY(playlistId)
            )
            """.trimIndent()
        )
    }
}