package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entity.PlaylistFavoriteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaylistFavoriteDao {
    @Query("SELECT playlistId FROM playlist_favorites")
    fun getFavoritePlaylistIds(): Flow<List<Int>>

    @Query("SELECT EXISTS(SELECT 1 FROM playlist_favorites WHERE playlistId = :playlistId)")
    fun isPlaylistFavorite(playlistId: Int): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addFavorite(playlist: PlaylistFavoriteEntity)

    @Query("DELETE FROM playlist_favorites WHERE playlistId = :playlistId")
    suspend fun removeFavorite(playlistId: Int)
}