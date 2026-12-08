package com.example.lyra.domain.repository

import com.example.data.model.Music
import kotlinx.coroutines.flow.Flow

interface FavoriteRepository {
    fun getAllFavorites(): Flow<List<Music>>
    fun isFavorite(musicId: String): Flow<Boolean>
    suspend fun insertFavorite(music: Music)
    suspend fun deleteFavorite(music: Music)
}
