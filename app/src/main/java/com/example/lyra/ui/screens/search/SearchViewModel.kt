package com.example.lyra.ui.screens.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.Artist
import com.example.data.model.Music
import com.example.lyra.domain.repository.ArtistRepository
import com.example.lyra.domain.repository.LocalMusicRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val artistRepository: ArtistRepository,
    private val localMusicRepository: LocalMusicRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private var allArtists: List<Artist> = emptyList()
    private var allMusics: List<Music> = emptyList()

    private var allLocalMusics: List<Music> = emptyList()

    private var isLocalMusicLoaded = false

    init {
        loadCatalog()
    }

    private fun loadCatalog() {
        try {
            allArtists = artistRepository.getArtists()

            allMusics = allArtists
                .flatMap { artist -> artist.musics }
                .distinctBy { music -> music.id }

        } catch (exception: Exception) {
            _uiState.update {
                it.copy(
                    errorMessage = exception.message
                        ?: "Could not load music catalog"
                )
            }
        }
    }

    fun onQueryChange(query: String) {
        _uiState.update {
            it.copy(query = query)
        }

        updateSearchResults(query)
    }

    private fun updateSearchResults(query: String) {
        val searchQuery = query.trim()

        _uiState.update { currentState ->

            if (searchQuery.isBlank()) {
                currentState.copy(
                    artists = emptyList(),
                    musics = emptyList(),
                    localMusics = emptyList()
                )
            } else {
                currentState.copy(
                    artists = allArtists.filter { artist ->
                        artist.name.contains(
                            searchQuery,
                            ignoreCase = true
                        )
                    },

                    musics = allMusics.filter { music ->
                        music.title.contains(
                            searchQuery,
                            ignoreCase = true
                        ) || music.artist.contains(
                            searchQuery,
                            ignoreCase = true
                        )
                    },

                    localMusics = allLocalMusics.filter { music ->
                        music.title.contains(
                            searchQuery,
                            ignoreCase = true
                        ) || music.artist.contains(
                            searchQuery,
                            ignoreCase = true
                        )
                    }
                )
            }
        }
    }

    fun loadLocalMusics() {

        if (isLocalMusicLoaded || _uiState.value.isLoading) {
            return
        }

        viewModelScope.launch {

            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            try {
                val localMusics = withContext(Dispatchers.IO) {
                    localMusicRepository.getLocalMusics()
                }

                allLocalMusics = localMusics
                isLocalMusicLoaded = true

                updateSearchResults(_uiState.value.query)

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = null
                    )
                }

            } catch (exception: SecurityException) {

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Music permission is required to search local music."
                    )
                }

            } catch (exception: Exception) {

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = exception.message
                            ?: "Could not load local music"
                    )
                }
            }
        }
    }
    fun clearLocalMusics() {
        allLocalMusics = emptyList()
        isLocalMusicLoaded = false

        _uiState.update {
            it.copy(
                localMusics = emptyList(),
                isLoading = false,
                errorMessage = null
            )
        }
    }

    fun clearSearch() {
        onQueryChange("")
    }

    fun clearError() {
        _uiState.update {
            it.copy(errorMessage = null)
        }
    }
}