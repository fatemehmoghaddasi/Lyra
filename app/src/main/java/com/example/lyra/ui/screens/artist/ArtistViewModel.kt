package com.example.lyra.ui.screens.artist

import androidx.lifecycle.ViewModel
import com.example.data.model.Artist
import com.example.data.model.Music
import com.example.lyra.domain.repository.ArtistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class ArtistViewModel @Inject constructor(
    private val artistRepository: ArtistRepository
) : ViewModel() {
    private val _uiState: MutableStateFlow<ArtistUiState> = MutableStateFlow(
        ArtistUiState()
    )
    val uiState: StateFlow<ArtistUiState> = _uiState.asStateFlow()

    init {
        loadArtists()
    }

    fun selectArtist(artist: Artist) {
        _uiState.value = _uiState.value.copy(
            selectedArtist = artist
        )
    }
    fun clearSelectedArtist() {
        _uiState.value = _uiState.value.copy(
            selectedArtist = null
        )
    }
    fun getSelectedArtistMusics(): List<Music> {
        return _uiState.value.selectedArtist?.musics.orEmpty()
    }

    private fun loadArtists() {
        _uiState.value = ArtistUiState(
            artists = artistRepository.getArtists()
        )
    }
}

