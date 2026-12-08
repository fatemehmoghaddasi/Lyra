package com.example.data.mapper


import com.example.data.local.entity.FavoriteEntity
import com.example.data.model.Music

fun Music.toFavoriteEntity() = FavoriteEntity(
    id = id,
    title = title,
    artist = artist,
    audioUrl = audioUrl,
    imageUrl = imageUrl
)

fun FavoriteEntity.toMusic() = Music(
    id = id,
    title = title,
    artist = artist,
    audioUrl = audioUrl,
    imageUrl = imageUrl
)