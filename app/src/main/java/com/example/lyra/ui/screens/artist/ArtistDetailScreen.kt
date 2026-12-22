package com.example.lyra.ui.screens.artist

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.lyra.ui.screens.player.PlayerViewModel


@Composable
fun ArtistDetailScreen(
    artistId: String,
    onMusicClick: (String) -> Unit,
    onBackClick: () -> Unit,
    artistViewModel: ArtistViewModel = hiltViewModel(),
    playerViewModel: PlayerViewModel = hiltViewModel()
) {
    val uiState by artistViewModel.uiState.collectAsStateWithLifecycle()

    val artist = uiState.artists.find {
        it.id == artistId
    }

    if (artist != null) {

        val context = LocalContext.current
        val resources = LocalResources.current

        val imageResId = remember(artist.imageName) {
            resources.getIdentifier(
                artist.imageName,
                "drawable",
                context.packageName
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color(0xFF09070D),
                            0.35f to Color(0xFF130D1B),
                            0.70f to Color(0xFF0C0912),
                            1.0f to Color(0xFF07060A)
                        )
                    )
                )
                .verticalScroll(rememberScrollState())
                .padding(bottom = 190.dp)
        ) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(460.dp)
            ) {

                if (imageResId != 0) {
                    Image(
                        painter = painterResource(id = imageResId),
                        contentDescription = artist.name,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                compositingStrategy =
                                    CompositingStrategy.Offscreen
                            }
                            .drawWithContent {
                                drawContent()

                                drawRect(
                                    brush = Brush.verticalGradient(
                                        colorStops = arrayOf(
                                            0.0f to Color.Black,
                                            0.5f to Color.Black,
                                            1.0f to Color.Transparent
                                        )
                                    ),
                                    blendMode = BlendMode.DstIn
                                )
                            },
                        contentScale = ContentScale.Crop
                    )
                }

                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(16.dp, top = 40.dp)
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF30203B).copy(alpha = 0.75f))
                        .border(
                            1.dp,
                            Color.White.copy(alpha = 0.10f),
                            CircleShape
                        )
                ) {
                    Icon(
                        imageVector = Icons.Default.ChevronLeft,
                        contentDescription = "Back",
                        tint = Color(0xFFF0EDF3),
                        modifier = Modifier.size(26.dp)
                    )
                }

                // Artist Name
                Text(
                    text = artist.name,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(
                            start = 24.dp,
                            bottom = 20.dp
                        ),
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            // Play Button
            Button(
                onClick = {
                    artist.musics.firstOrNull()?.let { music ->
                        onMusicClick(music.id)
                    }
                },
                modifier = Modifier
                    .padding(
                        horizontal = 20.dp,
                        vertical = 4.dp
                    )
                    .width(150.dp)
                    .height(46.dp)
                    .align(Alignment.CenterHorizontally),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFB99ACD)
                )
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Play",
                    tint = Color.White
                )

                Spacer(modifier = Modifier.width(6.dp))

                Text(
                    text = "Play",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            // Artist Music List
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 20.dp,
                        vertical = 12.dp
                    ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                artist.musics.forEach { music ->

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(62.dp)
                            .clickable {
                                onMusicClick(music.id)
                            },
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        AsyncImage(
                            model = music.imageUrl,
                            contentDescription = music.title,
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 12.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = music.title,
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Normal
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = music.artist,
                                color = Color.LightGray,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Normal
                            )
                        }

                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Play song",
                            tint = Color(0xFFB99ACD),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }
}

