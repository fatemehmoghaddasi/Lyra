package com.example.lyra.ui.screens.search

import com.example.data.model.Artist
import com.example.data.model.Music

data class SearchUiState(
    val query: String = "",
    val artists: List<Artist> = emptyList(),
    val musics: List<Music> = emptyList(),
    val localMusics: List<Music> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
