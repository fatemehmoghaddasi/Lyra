package com.example.data.mapper

com.example.data.model.Music




fun Music.toFavoriteEntity(): FavoriteEntity {
    return FavoriteEntity(
        id = id,
        title = title,
        artist = artist,
        audioUrl = audioUrl,
        imageUrl = imageUrl
    )
}

fun FavoriteEntity.toMusic(): Music {
    return Music(
        id = id,
        title = title,
        artist = artist,
        audioUrl = audioUrl,
        imageUrl = imageUrl
    )
}




