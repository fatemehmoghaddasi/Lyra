package com.example.lyra.ui.screens.library

import com.example.data.model.Music

data class LibraryUiState(
    val musics: List<Music> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
