package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "playlist_favorites")
data class PlaylistFavoriteEntity(
    @PrimaryKey
    val playlistId: Int
)
