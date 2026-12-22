package com.example.lyra.domain.repository

import com.example.data.local.PlaylistDao
import com.example.data.local.PlaylistFavoriteDao
import com.example.data.local.RecentlyPlayedPlaylistDao
import com.example.data.local.entity.PlaylistEntity
import com.example.data.local.entity.PlaylistFavoriteEntity
import com.example.data.local.entity.PlaylistMusicEntity
import com.example.data.local.entity.RecentlyPlayedPlaylistEntity
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow

class PlaylistRepositoryImpl @Inject constructor(
    private val playlistDao: PlaylistDao,
    private val playlistFavoriteDao: PlaylistFavoriteDao,
    private val recentlyPlayedPlaylistDao: RecentlyPlayedPlaylistDao,

) : PlaylistRepository {
    override fun getAllPlaylists(): Flow<List<PlaylistEntity>> {
        return playlistDao.getAllPlaylists()
    }

    override suspend fun createPlaylist(
        name: String,
        imageUri: String?

    ) {
        playlistDao.createPlaylist(
            PlaylistEntity(
                name = name,
                imageUri = imageUri

            )
        )
    }

    override suspend fun isPlaylistNameExists(name: String): Boolean {
        return playlistDao.isPlaylistNameExists(name)
    }

    override suspend fun deletePlaylist(playlist: PlaylistEntity) {
        playlistDao.deletePlaylist(playlist)
    }

    override fun getPlaylistMusics(playlistId: Int): Flow<List<PlaylistMusicEntity>> {
        return playlistDao.getPlaylistMusics(playlistId)
    }

    override suspend fun addMusicToPlaylist(playlistId: Int, musicId: String): Boolean {
        val result = playlistDao.addMusicToPlaylist(
            PlaylistMusicEntity(
                playlistId = playlistId,
                musicId = musicId
            )
        )
        return result != -1L
    }

    override suspend fun removeMusicFromPlaylist(playlistId: Int, musicId: String) {
        playlistDao.removeMusicFromPlaylist(playlistId, musicId)
    }
    override suspend fun updatePlaylistCover(
        playlistId: Int,
        imageUri: String?
    ) {
        playlistDao.updatePlaylistCover(
            playlistId = playlistId,
            imageUri = imageUri
        )
    }

    override suspend fun updatePlaylistName(
        playlistId: Int,
        newName: String
    ) {
        playlistDao.updatePlaylistName(
            playlistId = playlistId,
            newName = newName
        )
    }


    override fun getFavoritePlaylistIds(): Flow<List<Int>> =
        playlistFavoriteDao.getFavoritePlaylistIds()

    override fun isPlaylistFavorite(playlistId: Int): Flow<Boolean> =
        playlistFavoriteDao.isPlaylistFavorite(playlistId)

    override suspend fun addFavoritePlaylist(playlistId: Int) {
        playlistFavoriteDao.addFavorite(
            PlaylistFavoriteEntity(playlistId = playlistId)
        )
    }

    override suspend fun removeFavoritePlaylist(playlistId: Int) {
        playlistFavoriteDao.removeFavorite(playlistId)
    }
    override suspend fun addRecentlyPlayedPlaylist(
        playlist: PlaylistEntity
    ) {
        recentlyPlayedPlaylistDao.addRecentlyPlayedPlaylist(
            RecentlyPlayedPlaylistEntity(
                playlistId = playlist.id,
                name = playlist.name,
                imageUri = playlist.imageUri,
                playedAt = System.currentTimeMillis()
            )
        )
    }

    override fun getRecentlyPlayedPlaylists(): Flow<List<RecentlyPlayedPlaylistEntity>> {
        return recentlyPlayedPlaylistDao.getRecentlyPlayedPlaylists()
    }
}