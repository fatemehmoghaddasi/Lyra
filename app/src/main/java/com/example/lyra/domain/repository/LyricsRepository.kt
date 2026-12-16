package com.example.lyra.domain.repository

import com.example.lyra.domain.model.Lyrics

interface LyricsRepository {
    suspend fun getLyrics(
        trackName: String,
        artistName: String
    ): Lyrics?
}