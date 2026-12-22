package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recently_played_playlists")
data class RecentlyPlayedPlaylistEntity(
    @PrimaryKey
    val playlistId: Int,
    val name: String,
    val imageUri: String?,
    val playedAt: Long
)

