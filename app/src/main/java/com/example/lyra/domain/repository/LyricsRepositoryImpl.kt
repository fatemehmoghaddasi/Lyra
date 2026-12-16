package com.example.lyra.domain.repository

import com.example.data.lyrics.LyricsApi
import com.example.lyra.domain.model.Lyrics
import jakarta.inject.Inject

class LyricsRepositoryImpl @Inject constructor(
    private val lyricsApi: LyricsApi
) : LyricsRepository {
    override suspend fun getLyrics(
        trackName: String,
        artistName: String
    ): Lyrics? {

        val response = lyricsApi.searchLyrics(
            trackName = trackName,
            artistName = artistName
        ).firstOrNull() ?: return null

        return Lyrics(
            plainLyrics = response.plainLyrics,
            syncedLyrics = response.syncedLyrics,
            instrumental = response.instrumental
        )
    }
}