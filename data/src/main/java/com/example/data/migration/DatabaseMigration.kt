package com.example.data.migration


import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS recently_played (
                id TEXT NOT NULL PRIMARY KEY,
                title TEXT NOT NULL,
                artist TEXT NOT NULL,
                audioUrl TEXT NOT NULL,
                imageUrl TEXT NOT NULL,
                playedAt INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }
}
