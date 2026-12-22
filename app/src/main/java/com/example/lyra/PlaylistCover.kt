package com.example.lyra

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.model.Music


@Composable
fun PlaylistCover(
    imageUri: String?,
    musics: List<Music>,
    modifier: Modifier = Modifier
) {

    // Manual cover always has priority
    if (!imageUri.isNullOrBlank()) {

        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(imageUri)
                .crossfade(true)
                .build(),
            contentDescription = "Playlist Cover",
            modifier = modifier,
            contentScale = ContentScale.Crop
        )

        return
    }

    // Empty playlist: show an empty background
    if (musics.isEmpty()) {
        Box(
            modifier = modifier
                .background(Color(0xFF302D34))
        )

        return
    }

    // One song: use its cover across the whole area
    if (musics.size == 1) {

        PlaylistCoverCell(
            music = musics[0],
            modifier = modifier
        )

        return
    }

    // Two, three or four songs: 2x2 grid
    Column(
        modifier = modifier
    ) {

        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {

            PlaylistCoverCell(
                music = musics.getOrNull(0),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )

            PlaylistCoverCell(
                music = musics.getOrNull(1),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }

        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {

            PlaylistCoverCell(
                music = musics.getOrNull(2),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )

            PlaylistCoverCell(
                music = musics.getOrNull(3),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }
    }
}


// Individual image inside the 2x2 grid
@Composable
fun PlaylistCoverCell(
    music: Music?,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(Color(0xFF211829))
    ) {

        if (music != null && music.imageUrl.isNotBlank()) {

            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(music.imageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = music.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
    }
}
