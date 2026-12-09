package com.example.data.model

data class Artist(
    val id: String,
    val name: String,
    val imageName: String,
    val musics: List<Music>
)