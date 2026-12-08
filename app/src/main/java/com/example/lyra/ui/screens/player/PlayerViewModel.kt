package com.example.lyra.ui.screens.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.Music
import com.example.lyra.domain.repository.FavoriteRepository
import com.example.lyra.domain.repository.MusicRepository
import com.example.lyra.domain.repository.PlaybackRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val playbackRepository: PlaybackRepository,
    private val musicRepository: MusicRepository,
    private val favoriteRepository: FavoriteRepository
) : ViewModel() {
    private val _uiState: MutableStateFlow<PlayerUiState> = MutableStateFlow(PlayerUiState())
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    init {
        loadMusics()
        observePlaybackState()
        connectToPlayer()
        observeProgress()
        observeFavoriteMusics()
    }

    private fun loadMusics() {
        val musics = musicRepository.getMusics()

        _uiState.update {
            it.copy(musics = musics)
        }
    }

    private fun observePlaybackState() {
        viewModelScope.launch {
            playbackRepository.playbackState.collect { state ->

                _uiState.update {
                    it.copy(playbackState = state)
                }
            }
        }
    }

    private fun connectToPlayer() {
        viewModelScope.launch {

            try {
                playbackRepository.connect()

                _uiState.update {
                    it.copy(
                        isConnecting = false,
                        isConnected = true,
                        errorMessage = null
                    )
                }

            } catch (exception: Exception) {

                _uiState.update {
                    it.copy(
                        isConnecting = false,
                        isConnected = false,
                        errorMessage = exception.message
                            ?: "Could not connect to player"
                    )
                }
            }
        }
    }

    private fun observeProgress() {
        viewModelScope.launch {

            while (true) {

                if (_uiState.value.playbackState.isPlaying) {
                    playbackRepository.refreshProgress()
                }

                delay(500.milliseconds)
            }
        }
    }

    private fun observeFavoriteMusics() {
        viewModelScope.launch {
            favoriteRepository.getAllFavorites().collect { favorites ->
                _uiState.update {
                    it.copy(favoriteMusics = favorites)
                }
            }
        }
    }

    fun onSongSelected(songId: String) {

        val musics = _uiState.value.musics

        val index = musics.indexOfFirst {
            it.id == songId
        }

        if (index == -1 || !_uiState.value.isConnected) return

        playbackRepository.playPlaylist(
            musics = musics,
            startIndex = index
        )
    }

    fun onFavoriteClick(music: Music) {
        viewModelScope.launch {
            val isFavorite = _uiState.value.favoriteMusics.any {
                it.id == music.id
            }

            if (isFavorite) {
                favoriteRepository.deleteFavorite(music)
            } else {
                favoriteRepository.insertFavorite(music)
            }
        }
    }

    fun onPlayPauseClick() {
        if (_uiState.value.isConnected) {
            playbackRepository.playPause()
        }
    }

    fun onNextClick() {
        if (_uiState.value.isConnected) {
            playbackRepository.next()
        }
    }

    fun onPreviousClick() {
        if (_uiState.value.isConnected) {
            playbackRepository.previous()
        }
    }

    fun onSeek(position: Long) {
        if (_uiState.value.isConnected) {
            playbackRepository.seekTo(position)
        }
    }
}


