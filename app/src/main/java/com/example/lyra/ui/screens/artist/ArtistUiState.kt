package com.example.lyra.ui.screens.artist

import com.example.data.model.Artist

data class ArtistUiState(
    val artists: List<Artist> = emptyList(),
    val selectedArtist: Artist? = null
)
