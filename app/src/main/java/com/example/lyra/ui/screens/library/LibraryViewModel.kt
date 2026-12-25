package com.example.lyra.ui.screens.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lyra.domain.repository.LocalMusicRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val localMusicRepository: LocalMusicRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LibraryUiState())
    val uiState: StateFlow<LibraryUiState> = _uiState.asStateFlow()

    fun loadLocalMusics() {
        if (_uiState.value.isLoading) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            try {
                val musics = withContext(Dispatchers.IO) {
                    localMusicRepository.getLocalMusics()
                }

                _uiState.update {
                    it.copy(
                        musics = musics,
                        isLoading = false,
                        errorMessage = null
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
        _uiState.update {
            it.copy(
                musics = emptyList(),
                isLoading = false,
                errorMessage = null
            )
        }
    }

    fun hideMusics(musicIds: List<String>) {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    localMusicRepository.hideMusics(musicIds)
                }

                loadLocalMusics()

            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        errorMessage = exception.message
                            ?: "Could not hide selected music"
                    )
                }
            }
        }
    }
}

