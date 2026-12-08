package com.example.lyra.domain.repository

import com.example.data.local.FavoriteDao
import com.example.data.mapper.toFavoriteEntity
import com.example.data.mapper.toMusic
import com.example.data.model.Music
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class FavoriteRepositoryImpl @Inject constructor(
    private val favoriteDao: FavoriteDao
) : FavoriteRepository {
    override fun getAllFavorites(): Flow<List<Music>> {
        return favoriteDao.getAllFavorites().map { favorites ->
            favorites.map { favorite ->
                favorite.toMusic()
            }
        }
    }

    override fun isFavorite(musicId: String): Flow<Boolean> {
        return favoriteDao.isFavorite(musicId)
    }

    override suspend fun insertFavorite(music: Music) {
        return favoriteDao.insertFavorite(music.toFavoriteEntity())
    }

    override suspend fun deleteFavorite(music: Music) {
        return favoriteDao.deleteFavorite(music.toFavoriteEntity())
    }
}

