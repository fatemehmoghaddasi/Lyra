package com.example.lyra.ui.screens.playlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.PlaylistEntity
import com.example.data.model.Music
import com.example.lyra.domain.repository.ArtistRepository
import com.example.lyra.domain.repository.FavoriteRepository
import com.example.lyra.domain.repository.LocalMusicRepository
import com.example.lyra.domain.repository.MusicRepository
import com.example.lyra.domain.repository.PlaybackRepository
import com.example.lyra.domain.repository.PlaylistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class PlaylistViewModel @Inject constructor(
    private val playlistRepository: PlaylistRepository,
    private val musicRepository: MusicRepository,
    private val localMusicRepository: LocalMusicRepository,
    private val playbackRepository: PlaybackRepository,
    private val favoriteRepository: FavoriteRepository,
    private val artistRepository: ArtistRepository,
) : ViewModel() {

    val playlists: StateFlow<List<PlaylistEntity>> =
        playlistRepository.getAllPlaylists()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )

    val favoritePlaylistIds: StateFlow<List<Int>> =
        playlistRepository.getFavoritePlaylistIds()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )
    private val _addMusicResult =
        MutableSharedFlow<Boolean>(extraBufferCapacity = 1)

    val addMusicResult = _addMusicResult.asSharedFlow()

    fun createPlaylist(name: String, imageUri: String? = null) {
        if (name.isBlank()) return

        viewModelScope.launch {
            val trimmedName = name.trim()

            val alreadyExists =
                playlistRepository.isPlaylistNameExists(trimmedName)

            if (alreadyExists) {
                _createPlaylistResult.emit(false)
                return@launch
            }

            playlistRepository.createPlaylist(
                trimmedName,
                imageUri = imageUri
            )

            _createPlaylistResult.emit(true)
        }
    }

    fun deletePlaylist(playlist: PlaylistEntity) {
        viewModelScope.launch {
            playlistRepository.deletePlaylist(playlist)
        }
    }

    fun addMusicToPlaylist(
        playlistId: Int,
        musicId: String,
    ) {
        viewModelScope.launch {
            val isAdded =
                playlistRepository.addMusicToPlaylist(playlistId, musicId)

            _addMusicResult.emit(isAdded)
        }
    }

    private val _createPlaylistResult = MutableSharedFlow<Boolean>(
        extraBufferCapacity = 1
    )

    val createPlaylistResult = _createPlaylistResult.asSharedFlow()

    fun removeMusicFromPlaylist(
        playlistId: Int,
        musicId: String
    ) {
        viewModelScope.launch {
            playlistRepository.removeMusicFromPlaylist(playlistId, musicId)
        }
    }

    fun getPlaylistMusic(playlistId: Int) =
        playlistRepository.getPlaylistMusics(playlistId).map { playlistItems ->

            val allMusics = musicRepository.getMusics() +
                    localMusicRepository.getLocalMusics()

            playlistItems.mapNotNull { playlistItem ->
                allMusics.find { music ->
                    music.id == playlistItem.musicId
                }
            }
        }

    fun updatePlaylistCover(
        playlistId: Int,
        imageUri: String?
    ) {
        viewModelScope.launch {
            playlistRepository.updatePlaylistCover(
                playlistId = playlistId,
                imageUri = imageUri
            )
        }
    }

    fun updatePlaylistName(
        playlistId: Int,
        newName: String
    ) {
        if (newName.isBlank()) return

        viewModelScope.launch {
            playlistRepository.updatePlaylistName(
                playlistId = playlistId,
                newName = newName.trim()
            )
        }
    }

    fun isPlaylistFavorite(playlistId: Int) =
        playlistRepository.isPlaylistFavorite(playlistId)

    fun toggleFavoritePlaylist(
        playlistId: Int,
        isFavorite: Boolean
    ) {
        viewModelScope.launch {
            if (isFavorite) {
                playlistRepository.removeFavoritePlaylist(playlistId)
            } else {
                playlistRepository.addFavoritePlaylist(playlistId)
            }
        }
    }

    fun playPlaylist(
        playlist: PlaylistEntity,
        musics: List<Music>,
        startIndex: Int = 0
    ) {
        if (musics.isNotEmpty()) {
            viewModelScope.launch {
                playlistRepository.addRecentlyPlayedPlaylist(playlist)

                playbackRepository.playPlaylist(
                    musics,
                    startIndex
                )
            }
        }
    }

    fun shufflePlaylist(
        playlist: PlaylistEntity,
        musics: List<Music>
    ) {
        if (musics.isNotEmpty()) {
            viewModelScope.launch {
                playlistRepository.addRecentlyPlayedPlaylist(playlist)

                val shuffledMusics = musics.shuffled()

                playbackRepository.playPlaylist(
                    shuffledMusics,
                    0
                )
            }
        }
    }

    fun getAllMusics(): List<Music> {
        return musicRepository.getMusics()
    }

    fun getAllMusicsFlow(): Flow<List<Music>> = flow {
        val allMusics = musicRepository.getMusics() +
                localMusicRepository.getLocalMusics()

        emit(allMusics.distinctBy { it.id })
    }

    fun isMusicFavorite(musicId: String) =
        favoriteRepository.isFavorite(musicId)

    fun toggleFavoriteMusic(
        music: Music,
        isFavorite: Boolean
    ) {
        viewModelScope.launch {
            if (isFavorite) {
                favoriteRepository.deleteFavorite(music)
            } else {
                favoriteRepository.insertFavorite(music)
            }
        }
    }

    fun getArtistIdByName(artistName: String): String? {
        return artistRepository.getArtists()
            .find {
                it.name.equals(artistName, ignoreCase = true)
            }?.id
    }
}
