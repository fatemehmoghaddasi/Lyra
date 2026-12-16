package com.example.data.lyrics

data class LyricsResponse(
    val id: Int,
    val trackName: String,
    val artistName: String,
    val plainLyrics: String?,
    val syncedLyrics: String?,
    val instrumental: Boolean
)