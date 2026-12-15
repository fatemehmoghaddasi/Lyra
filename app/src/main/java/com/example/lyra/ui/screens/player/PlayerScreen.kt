package com.example.lyra.ui.screens.player


import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.model.Music
import com.example.lyra.playback.PlaybackState
import okhttp3.internal.concurrent.formatDuration
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerScreen(
    musicId: String,
    onBackClick: () -> Unit,
    viewModel: PlayerViewModel
) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val playback = uiState.playbackState

    LaunchedEffect(musicId, uiState.isConnected) {
        if (
            uiState.isConnected &&
            playback.currentMusic?.id != musicId
        ) {
            viewModel.onSongSelected(musicId)
        }
    }

    val amplitude = uiState.amplitude

    var showControls by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF16001F),
                        Color(0xFF08000D),
                        Color.Black
                    )
                )
            )
            .pointerInput(Unit) {
                detectTapGestures {
                    showControls = !showControls
                }
            },
        contentAlignment = Alignment.Center
    ) {
        if (playback.currentMusic != null) {


            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clipToBounds()
            ) {

                AsyncImage(
                    model = playback.currentMusic.imageUrl,
                    contentDescription = playback.currentMusic.title,
                    modifier = Modifier
                        .fillMaxSize(),

                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0x5508000D),
                                    Color(0x9908000D),
                                    Color(0xFF08000D)
                                )
                            )
                        )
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

            NowPlayingSection(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                playback = playback,
                showControls = showControls,
                onPlayPause = viewModel::onPlayPauseClick,
                onNext = viewModel::onNextClick,
                onPrevious = viewModel::onPreviousClick,
                onSeek = viewModel::onSeek,
                controlsEnabled = uiState.isConnected,
                isFavorite = uiState.favoriteMusics.any {
                    it.id == playback.currentMusic.id
                },
                onFavoriteClick = {
                    playback.currentMusic.let { music ->
                        viewModel.onFavoriteClick(music)
                    }

                }
            )
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NowPlayingSection(
    modifier: Modifier = Modifier,
    playback: PlaybackState,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeek: (Long) -> Unit,
    controlsEnabled: Boolean,
    isFavorite: Boolean,
    showControls: Boolean,
    onFavoriteClick: () -> Unit,

    ) {

    val song = playback.currentMusic

    val duration = playback.duration.coerceAtLeast(0L)

    var isSeeking by remember(song?.id) {
        mutableStateOf(false)
    }

    var sliderPosition by remember(song?.id) {
        mutableFloatStateOf(playback.currentPosition.toFloat())
    }

    LaunchedEffect(playback.currentPosition, song?.id) {

        if (!isSeeking) {
            sliderPosition = playback.currentPosition.toFloat()
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // Song Information
        if (showControls) {

            Text(
                text = song?.title ?: "Select a song",
                color = Color.White,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = song?.artist ?: "",
                color = Color(0xFFB9A7C5),
                fontSize = 15.sp
            )

            Spacer(modifier = Modifier.height(28.dp))
        }
        // Waveform Progress

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp)
                .pointerInput(duration) {
                    detectTapGestures { offset ->
                        if (controlsEnabled && song != null && duration > 0) {
                            val progress = (offset.x / size.width).coerceIn(0f, 1f)
                            sliderPosition = progress * duration
                            onSeek(sliderPosition.toLong())
                        }
                    }
                }
                .pointerInput(duration) {
                    detectDragGestures(
                        onDragStart = {
                            isSeeking = true
                        },
                        onDragEnd = {
                            onSeek(sliderPosition.toLong())
                            isSeeking = false
                        },
                        onDragCancel = {
                            isSeeking = false
                        }
                    ) { change, _ ->
                        if (controlsEnabled && song != null && duration > 0) {
                            val progress = (
                                    change.position.x / size.width
                                    ).coerceIn(0f, 1f)

                            sliderPosition = progress * duration
                        }
                    }
                }
        ) {
            val barCount = 110
            val gap = 1.2.dp.toPx()
            val barWidth = (size.width - (barCount - 1) * gap) / barCount

            val progress = if (duration > 0) {
                (sliderPosition / duration.toFloat()).coerceIn(0f, 1f)

            } else {
                0f
            }

            repeat(barCount) { index ->

                val x = index / barCount.toFloat()

                val wave1 = kotlin.math.sin(index * 0.19f)
                val wave2 = kotlin.math.sin(index * 0.43f + 1.5f)
                val wave3 = kotlin.math.sin(index * 0.73f + 2.8f)
                val wave4 = kotlin.math.sin(index * 0.11f + 0.7f)

                val amplitude = (
                        0.45f +
                                wave1 * 0.20f +
                                wave2 * 0.15f +
                                wave3 * 0.10f +
                                wave4 * 0.10f
                        ).coerceIn(0.12f, 1f)

                val barHeight = size.height * (0.12f + amplitude * 0.48f)

                val y = (size.height - barHeight) / 2

                val barColor = if (x <= progress) {
                    Color(0xFFF014AE)
                } else {
                    Color(0xFF55365F)
                }

                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(
                        x = index * (barWidth + gap),
                        y = y
                    ),
                    size = Size(
                        width = barWidth,
                        height = barHeight
                    ),
                    cornerRadius = CornerRadius(
                        x = barWidth / 2,
                        y = barWidth / 2
                    )
                )
            }
        }




        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = formatDuration(sliderPosition.toLong()),
                color = Color.LightGray,
                fontSize = 12.sp
            )

            Text(
                text = formatDuration(duration),
                color = Color.LightGray,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Playback Controls
        if (showControls) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(76.dp)

            ) {
                IconButton(
                    onClick = onFavoriteClick,
                    enabled = controlsEnabled && song != null,
                    modifier = Modifier.align(Alignment.CenterStart)
                ) {
                    Icon(
                        imageVector = if (isFavorite) {
                            Icons.Default.Favorite
                        } else {
                            Icons.Default.FavoriteBorder
                        },
                        contentDescription = "Favorite",
                        tint = if (isFavorite) {
                            Color(0xFFF014AE)
                        } else {
                            Color.White
                        },
                        modifier = Modifier.size(28.dp)
                    )
                }

                IconButton(
                    onClick = onPrevious,
                    enabled = controlsEnabled && song != null,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(x = (-64).dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipPrevious,
                        contentDescription = "Previous",
                        tint = Color.White,
                        modifier = Modifier.size(38.dp)
                    )
                }


                FilledIconButton(
                    onClick = onPlayPause,
                    enabled = controlsEnabled && song != null,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(68.dp),
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = Color(0xFFF014AE),
                        contentColor = Color.White,
                        disabledContainerColor = Color(0xFF55365F)
                    )
                ) {
                    Icon(
                        imageVector = if (playback.isPlaying) {
                            Icons.Default.Pause
                        } else {
                            Icons.Default.PlayArrow
                        },
                        contentDescription = "Play or Pause",
                        modifier = Modifier.size(40.dp)
                    )
                }


                IconButton(
                    onClick = onNext,
                    enabled = controlsEnabled && song != null,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(x = 64.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "Next",
                        tint = Color.White,
                        modifier = Modifier.size(38.dp)
                    )
                }
            }
        }
    }
}


@Composable
private fun PlaylistSongItem(
    song: Music,
    isSelected: Boolean,
    isEnabled: Boolean,
    onClick: () -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    enabled = isEnabled,
                    onClick = onClick
                )
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            AsyncImage(
                model = song.imageUrl,
                contentDescription = song.title,
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(10.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = song.title,
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = song.artist,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (isSelected) {

                Text(
                    text = "Playing",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

private fun formatDuration(milliseconds: Long): String {

    val totalSeconds = milliseconds.coerceAtLeast(0L) / 1000

    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60

    return String.format(
        Locale.US,
        "%02d:%02d",
        minutes,
        seconds
    )
}






