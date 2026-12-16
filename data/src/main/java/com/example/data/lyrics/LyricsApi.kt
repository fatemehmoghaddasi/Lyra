package com.example.data.lyrics

import retrofit2.http.GET
import retrofit2.http.Query


interface LyricsApi {
    @GET("api/search")
    suspend fun searchLyrics(
        @Query("track_name") trackName: String,
        @Query("artist_name") artistName: String

    ): List<LyricsResponse>
}

