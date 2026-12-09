package com.example.lyra.domain.repository

import com.example.data.model.Artist

interface ArtistRepository {
    fun getArtists(): List<Artist>
}
