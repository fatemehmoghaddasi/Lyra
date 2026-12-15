package com.example.lyra.domain.repository

import com.example.data.model.Artist
import com.example.data.repository.sampleMusics
import javax.inject.Inject

class ArtistRepositoryImpl @Inject constructor() : ArtistRepository {
    override fun getArtists(): List<Artist> {
        return listOf(

            Artist(
                id = "eminem1",
                name = "Eminem",
                imageName = "eminem1",
                musics = sampleMusics.filter { it.artist == "Eminem" }
            ),
            Artist(
                id = "adele",
                name = "Adele",
                imageName = "adele",
                musics = sampleMusics.filter { it.artist == "Adele" }
            ),
            Artist(
                id = "billie_eilish",
                name = "Billie Eilish",
                imageName = "billie_eilish",
                musics = sampleMusics.filter { it.artist == "Billie Eilish" }
            ),
            Artist(
                id = "drake",
                name = "Drake",
                imageName = "drake",
                musics = sampleMusics.filter { it.artist == "Drake" }
            ),
            Artist(
                id = "dua_lipa",
                name = "Dua Lipa",
                imageName = "dua_lipa",
                musics = sampleMusics.filter { it.artist == "Dua Lipa" }
            ),
            Artist(
                id = "sam_smith",
                name = "Sam Smith",
                imageName = "sam_smith",
                musics = sampleMusics.filter { it.artist == "Sam Smith" }
            ),
            Artist(
                id = "selina_gomez",
                name = "Selina Gomez",
                imageName = "selina_gomez",
                musics = sampleMusics.filter { it.artist == "Selina Gomez" }
            ),
            Artist(
                id = "taylor_swift",
                name = "Taylor Swift",
                imageName = "taylor_swift",
                musics = sampleMusics.filter { it.artist == "Taylor Swift" }
            ),
            Artist(
                id = "teddy_swims",
                name = "Teddy Swims",
                imageName = "teddy_swims",
                musics = sampleMusics.filter { it.artist == "Teddy Swims" }
            ),
            Artist(
                id = "the_weeknd",
                name = "The Weeknd",
                imageName = "the_weeknd",
                musics = sampleMusics.filter { it.artist == "The Weeknd" }
            ),
            Artist(
                id = "shakira",
                name = "Shakira",
                imageName = "shakira",
                musics = sampleMusics.filter { it.artist == "Shakira" }
            ),

            Artist(
                id = "ed_sheeran",
                name = "Ed Sheeran",
                imageName = "ed_sheeran",
                musics = sampleMusics.filter { it.artist == "Ed Sheeran" }
            )
        )
    }
}
