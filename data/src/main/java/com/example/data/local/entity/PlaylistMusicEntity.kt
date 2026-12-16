package com.example.data.local.entity

import androidx.room.Entity

@Entity(
    tableName = "playlist_musics",
    primaryKeys = ["playlistId", "musicId"]
)
data class PlaylistMusicEntity(
    val playlistId: Int,
    val musicId: String,
)

