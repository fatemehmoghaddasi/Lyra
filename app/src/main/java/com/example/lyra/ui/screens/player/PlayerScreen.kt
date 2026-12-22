package com.example.lyra.ui.screens.player


import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.model.Music
import com.example.lyra.R
import com.example.lyra.playback.PlaybackState
import kotlinx.coroutines.launch
import java.util.Locale


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerScreen(
    musicId: String,
    onBackClick: () -> Unit,
    viewModel: PlayerViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle(initialValue = emptyList())

    val playback = uiState.playbackState

    val playerPurple = Color(0xFFB99ACD)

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
    var showLyrics by remember { mutableStateOf(false) }
    var showMoreOptions by remember { mutableStateOf(false) }
    var showPlaylistContent by remember { mutableStateOf(false) }
    var showCreatePlaylist by remember { mutableStateOf(false) }

    val lyricListState = rememberLazyListState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val moreOptionsSheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    val scope = rememberCoroutineScope()

    var pendingDuplicateMessage by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(
        uiState.currentLyricIndex,
        uiState.lyricLines.size,
        showLyrics
    ) {
        val index = uiState.currentLyricIndex

        if (showLyrics && index in uiState.lyricLines.indices) {
            lyricListState.animateScrollToItem(index)
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.addMusicResult.collect { isAdded ->
            if (!isAdded) {
                pendingDuplicateMessage = true
            }
        }
    }

    LaunchedEffect(
        pendingDuplicateMessage,
        showMoreOptions,
        moreOptionsSheetState.isVisible
    ) {
        if (
            pendingDuplicateMessage &&
            !showMoreOptions &&
            !moreOptionsSheetState.isVisible
        ) {
            snackbarHostState.showSnackbar(
                message = "This song is already in this playlist",
                duration = SnackbarDuration.Short
            )

            pendingDuplicateMessage = false
        }
    }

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
                    model = ImageRequest.Builder(context)
                        .data(playback.currentMusic.imageUrl)
                        .crossfade(true)
                        .error(R.drawable.default_music_cover)
                        .fallback(R.drawable.default_music_cover)
                        .build(),
                    contentDescription = playback.currentMusic.title,
                    modifier = Modifier.fillMaxSize(),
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

            if (showLyrics) {

                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(y = (-80).dp)
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp, vertical = 120.dp)
                        .heightIn(max = 320.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0x7708000D))
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        uiState.isLoadingLyrics -> {
                            CircularProgressIndicator(
                                color = playerPurple
                            )
                        }

                        uiState.lyricsError != null -> {
                            Text(
                                text = uiState.lyricsError ?: "",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Normal,
                                textAlign = TextAlign.Center
                            )
                        }

                        uiState.lyricLines.isNotEmpty() -> {
                            LazyColumn(
                                state = lyricListState,
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                itemsIndexed(uiState.lyricLines) { index, line ->

                                    val isCurrentLine =
                                        index == uiState.currentLyricIndex

                                    Text(
                                        text = line.text,
                                        color = if (isCurrentLine) {
                                            playerPurple
                                        } else {
                                            Color.White.copy(alpha = 0.55f)
                                        },
                                        fontSize = if (isCurrentLine) 17.sp else 14.sp,
                                        lineHeight = 25.sp,
                                        fontWeight = FontWeight.Normal,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 12.dp)
                                    )
                                }
                            }
                        }

                        uiState.lyrics?.instrumental == true -> {
                            Text(
                                text = "Instrumental",
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Normal,
                                textAlign = TextAlign.Center
                            )
                        }

                        uiState.lyrics?.plainLyrics != null -> {
                            Text(
                                text = uiState.lyrics?.plainLyrics.orEmpty(),
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Normal,
                                lineHeight = 25.sp,
                                textAlign = TextAlign.Center
                            )
                        }

                        else -> {
                            Text(
                                text = "Synced lyrics not available",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Normal,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        // Back Button
        IconButton(
            onClick = onBackClick,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 16.dp, top = 40.dp)
                .size(44.dp)
                .clip(CircleShape)
                .background(Color(0x5530203B))
        ) {
            Icon(
                imageVector = Icons.Default.ChevronLeft,
                contentDescription = "Back",
                tint = Color.White,
                modifier = Modifier.size(26.dp)
            )

        }

        NowPlayingSection(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 40.dp),
            playback = playback,
            showControls = showControls,
            showLyrics = showLyrics,
            onPlayPause = viewModel::onPlayPauseClick,
            onNext = viewModel::onNextClick,
            onPrevious = viewModel::onPreviousClick,
            onSeek = viewModel::onSeek,
            controlsEnabled = uiState.isConnected,
            isFavorite = uiState.favoriteMusics.any {
                it.id == playback.currentMusic?.id
            },
            onFavoriteClick = {
                playback.currentMusic?.let { music ->
                    viewModel.onFavoriteClick(music)
                }
            },
            onRepeatClick = viewModel::onRepeatClick,
            onLyricsClick = { showLyrics = !showLyrics },
            onMoreOptionsClick = { showMoreOptions = true }
        )

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 160.dp)
        ) { data ->
            Snackbar(
                snackbarData = data,
                shape = RoundedCornerShape(18.dp),
                containerColor = Color(0xFF30203B),
                contentColor = Color.White
            )
        }
    }

    if (showMoreOptions) {

        ModalBottomSheet(
            onDismissRequest = {
                showMoreOptions = false
                showPlaylistContent = false
            },
            sheetState = moreOptionsSheetState,
            containerColor = Color(0xFF292929).copy(alpha = 0.90f),
            contentColor = Color(0xFFF0EDF3),
            tonalElevation = 0.dp,
            dragHandle = {
                BottomSheetDefaults.DragHandle(
                    color = Color.White.copy(alpha = 0.18f)
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Color(0xFF292929).copy(alpha = 0.98f)
                    )
                    .border(
                        1.dp,
                        Color.White.copy(alpha = 0.08f),
                        RoundedCornerShape(20.dp)
                    )
                    .padding(horizontal = 24.dp)
            ) {
                if (!showPlaylistContent) {

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(playback.currentMusic?.imageUrl)
                                .crossfade(true)
                                .error(R.drawable.default_music_cover)
                                .fallback(R.drawable.default_music_cover)
                                .build(),
                            contentDescription = playback.currentMusic?.title,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(10.dp)),
                            contentScale = ContentScale.Crop
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = playback.currentMusic?.title ?: "",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Normal,
                                maxLines = 1
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = playback.currentMusic?.artist ?: "",
                                color = Color(0xFFB9A7C5),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Normal,
                                maxLines = 1
                            )
                        }
                    }


                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showPlaylistContent = true
                            }
                            .padding(vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlaylistAdd,
                            contentDescription = "Add to Playlist",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )

                        Spacer(modifier = Modifier.width(16.dp))

                        Text(
                            text = "Add to Playlist",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Normal
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val music = playback.currentMusic

                                if (music != null) {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "${music.title} - ${music.artist}\n${music.audioUrl}"
                                        )
                                    }

                                    context.startActivity(
                                        Intent.createChooser(shareIntent, "Share Music")
                                    )
                                }

                                showMoreOptions = false
                            }
                            .padding(vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )

                        Spacer(modifier = Modifier.width(16.dp))

                        Text(
                            text = "Share",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Normal
                        )
                    }
                } else {

                    Text(
                        text = "Choose a Playlist",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Normal,
                        modifier = Modifier.padding(vertical = 20.dp)
                    )

                    if (playlists.isEmpty()) {
                        Text(
                            text = "No playlists yet",
                            color = Color.LightGray,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Normal,
                            modifier = Modifier.padding(vertical = 16.dp)
                        )
                    } else {
                        playlists.forEach { playlist ->
                            Text(
                                text = playlist.name,
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Normal,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        val music = playback.currentMusic

                                        if (music != null) {
                                            viewModel.addMusicToPlaylist(
                                                playlistId = playlist.id,
                                                musicId = music.id
                                            )

                                            scope.launch {
                                                moreOptionsSheetState.hide()

                                                showMoreOptions = false
                                                showPlaylistContent = false
                                            }
                                        }
                                    }
                                    .padding(vertical = 16.dp)
                            )
                        }
                    }
                }
            }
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
    onRepeatClick: () -> Unit,
    onSeek: (Long) -> Unit,
    controlsEnabled: Boolean,
    isFavorite: Boolean,
    showControls: Boolean,
    showLyrics: Boolean,
    onFavoriteClick: () -> Unit,
    onLyricsClick: () -> Unit,
    onMoreOptionsClick: () -> Unit,
) {
    val song = playback.currentMusic

    val playerPurple = Color(0xFFB99ACD)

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
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = song?.artist ?: "",
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFFB9A7C5),
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))
        }

        // Waveform Progress
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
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
                    playerPurple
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
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal
            )

            Text(
                text = formatDuration(duration),
                color = Color.LightGray,
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Playback Controls
        if (showControls) {

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {

                // First Row: Main Playback Controls
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    // Repeat
                    IconButton(
                        onClick = onRepeatClick,
                        enabled = controlsEnabled && song != null
                    ) {
                        Icon(
                            imageVector = Icons.Default.RepeatOne,
                            contentDescription = "Repeat One",
                            tint = if (playback.isRepeatOne) {
                                playerPurple
                            } else {
                                Color.White
                            },
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    // Previous
                    IconButton(
                        onClick = onPrevious,
                        enabled = controlsEnabled && song != null
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipPrevious,
                            contentDescription = "Previous",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    // Play / Pause
                    FilledIconButton(
                        onClick = onPlayPause,
                        enabled = controlsEnabled && song != null,
                        modifier = Modifier.size(56.dp),
                        shape = CircleShape,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = playerPurple,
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
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    // Next
                    IconButton(
                        onClick = onNext,
                        enabled = controlsEnabled && song != null
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipNext,
                            contentDescription = "Next",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    // Favorite
                    IconButton(
                        onClick = onFavoriteClick,
                        enabled = controlsEnabled && song != null
                    ) {
                        Icon(
                            imageVector = if (isFavorite) {
                                Icons.Default.Favorite
                            } else {
                                Icons.Default.FavoriteBorder
                            },
                            contentDescription = "Favorite",
                            tint = if (isFavorite) {
                                playerPurple
                            } else {
                                Color.White
                            },
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                // Second Row: Lyrics and More Options
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    // Lyrics
                    IconButton(
                        onClick = onLyricsClick,
                        enabled = song != null
                    ) {
                        Box(
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.ChatBubbleOutline,
                                contentDescription = "Lyrics",
                                tint = if (showLyrics) {
                                    playerPurple
                                } else {
                                    Color.White
                                },
                                modifier = Modifier.size(24.dp)
                            )

                            Icon(
                                imageVector = Icons.Default.FormatQuote,
                                contentDescription = null,
                                tint = if (showLyrics) {
                                    playerPurple
                                } else {
                                    Color.White
                                },
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    // More Options
                    IconButton(
                        onClick = { onMoreOptionsClick() },
                        enabled = song != null
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreHoriz,
                            contentDescription = "More Options",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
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
    val context = LocalContext.current

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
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
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(song.imageUrl)
                    .crossfade(true)
                    .error(R.drawable.default_music_cover)
                    .fallback(R.drawable.default_music_cover)
                    .build(),
                contentDescription = song.title,
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(10.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(10.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = song.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = song.artist,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (isSelected) {

                Text(
                    text = "Playing",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal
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

