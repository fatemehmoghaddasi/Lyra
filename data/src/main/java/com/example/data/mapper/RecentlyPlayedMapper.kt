package com.example.data.mapper

import com.example.data.local.entity.RecentlyPlayedEntity
import com.example.data.model.Music

fun Music.toRecentlyPlayed(): RecentlyPlayedEntity {
    return RecentlyPlayedEntity(
        id = id,
        title = title,
        artist = artist,
        audioUrl = audioUrl,
        imageUrl = imageUrl,
        playedAt = System.currentTimeMillis()
    )
}

fun RecentlyPlayedEntity.toMusic() : Music{
    return Music(
        id = id,
        title = title,
        artist = artist,
        audioUrl = audioUrl,
        imageUrl = imageUrl,
    )
}
