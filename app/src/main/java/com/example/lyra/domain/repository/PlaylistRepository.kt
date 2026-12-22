package com.example.lyra.domain.repository

import com.example.data.local.entity.PlaylistEntity
import com.example.data.local.entity.PlaylistMusicEntity
import com.example.data.local.entity.RecentlyPlayedPlaylistEntity
import kotlinx.coroutines.flow.Flow

interface PlaylistRepository {
    fun getAllPlaylists(): Flow<List<PlaylistEntity>>

    suspend fun createPlaylist(
        name: String,
        imageUri: String? = null
    )

    suspend fun isPlaylistNameExists(name: String): Boolean

    suspend fun deletePlaylist(playlist: PlaylistEntity)

    fun getPlaylistMusics(playlistId: Int): Flow<List<PlaylistMusicEntity>>

    suspend fun addMusicToPlaylist(
        playlistId: Int,
        musicId: String
    ): Boolean

    suspend fun removeMusicFromPlaylist(
        playlistId: Int,
        musicId: String
    )

    suspend fun updatePlaylistCover(
        playlistId: Int,
        imageUri: String?
    )

    suspend fun updatePlaylistName(
        playlistId: Int,
        newName: String
    )


    fun getFavoritePlaylistIds(): Flow<List<Int>>

    fun isPlaylistFavorite(playlistId: Int): Flow<Boolean>

    suspend fun addFavoritePlaylist(playlistId: Int)

    suspend fun removeFavoritePlaylist(playlistId: Int)

    suspend fun addRecentlyPlayedPlaylist(playlist: PlaylistEntity)

    fun getRecentlyPlayedPlaylists(): Flow<List<RecentlyPlayedPlaylistEntity>>

}
