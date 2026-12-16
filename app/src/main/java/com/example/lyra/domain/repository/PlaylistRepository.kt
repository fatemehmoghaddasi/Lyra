package com.example.lyra.domain.repository

import com.example.data.local.entity.PlaylistEntity
import com.example.data.local.entity.PlaylistMusicEntity
import kotlinx.coroutines.flow.Flow

interface PlaylistRepository {
    fun getAllPlaylists(): Flow<List<PlaylistEntity>>

    suspend fun createPlaylist(name: String)

    suspend fun deletePlaylist(playlist: PlaylistEntity)

    fun getPlaylistMusics(playlistId: Int): Flow<List<PlaylistMusicEntity>>

    suspend fun addMusicToPlaylist(
        playlistId: Int,
        musicId: String
    )

    suspend fun removeMusicFromPlaylist(
        playlistId: Int,
        musicId: String
    )
}
