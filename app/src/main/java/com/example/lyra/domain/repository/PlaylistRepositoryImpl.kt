package com.example.lyra.domain.repository

import com.example.data.local.PlaylistDao
import com.example.data.local.entity.PlaylistEntity
import com.example.data.local.entity.PlaylistMusicEntity
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow

class PlaylistRepositoryImpl @Inject constructor(
    private val playlistDao: PlaylistDao
) : PlaylistRepository {
    override fun getAllPlaylists(): Flow<List<PlaylistEntity>> {
        return playlistDao.getAllPlaylists()
    }

    override suspend fun createPlaylist(name: String) {
        playlistDao.createPlaylist(PlaylistEntity(name = name))
    }

    override suspend fun deletePlaylist(playlist: PlaylistEntity) {
        playlistDao.deletePlaylist(playlist)
    }

    override fun getPlaylistMusics(playlistId: Int): Flow<List<PlaylistMusicEntity>> {
        return playlistDao.getPlaylistMusics(playlistId)
    }

    override suspend fun addMusicToPlaylist(playlistId: Int, musicId: String) {
        playlistDao.addMusicToPlaylist(
            PlaylistMusicEntity(
                playlistId = playlistId,
                musicId = musicId
            )
        )
    }

    override suspend fun removeMusicFromPlaylist(playlistId: Int, musicId: String) {
        playlistDao.removeMusicFromPlaylist(playlistId, musicId)
    }
}