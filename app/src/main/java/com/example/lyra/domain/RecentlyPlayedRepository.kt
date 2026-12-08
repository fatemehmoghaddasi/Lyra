package com.example.lyra.domain

import com.example.data.model.Music
import kotlinx.coroutines.flow.Flow

interface RecentlyPlayedRepository {
    fun getRecentlyPlayed(): Flow<List<Music>>
    suspend fun addRecentlyPlayed(music: Music)
    suspend fun clearRecentlyPlayed()
}
