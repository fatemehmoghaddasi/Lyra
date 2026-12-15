package com.example.lyra.ui.screens.artist

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
                            colors = listOf(
                                Color(0xFF16001F),
                                Color(0xFF08000D),
                                Color.Black
                            )
                        )
                    )
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 140.dp)

            ) {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(520.dp)
                ) {


                    if (imageResId != 0) {

                        Image(
                            painter = painterResource(id = imageResId),
                            contentDescription = artist.name,
                            modifier = Modifier.fillMaxSize(),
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
                            .background(Color(0xFF30203B))
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronLeft,
                            contentDescription = "Back",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    // Gradient over the bottom of the image
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color(0xFF16001F),
                                        Color(0xFF08000D)
                                    )
                                )
                            )
                    )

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
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold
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
                            vertical = 12.dp
                        )
                        .width(160.dp)
                        .height(48.dp)
                        .align(Alignment.CenterHorizontally),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFF014AE)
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
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Artist Music List
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 20.dp,
                            vertical = 8.dp
                        ),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {

                    artist.musics.forEach { music ->

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(65.dp)
                                .clickable {
                                    onMusicClick(music.id)
                                },
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            AsyncImage(
                                model = music.imageUrl,
                                contentDescription = music.title,
                                modifier = Modifier
                                    .size(55.dp)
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
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.SemiBold
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = music.artist,
                                    color = Color.LightGray,
                                    fontSize = 25.sp
                                )
                            }

                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Play song",
                                tint = Color(0xFFF014AE),
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            }
        }

    }


