package com.example.lyra.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.local.entity.PlaylistEntity
import com.example.data.model.Music
import com.example.lyra.PlaylistCover
import com.example.lyra.R
import com.example.lyra.ui.screens.player.PlayerViewModel
import com.example.lyra.ui.screens.playlist.PlaylistViewModel
import kotlinx.coroutines.launch


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoriteScreen(
    onMusicClick: (Music) -> Unit,
    onBackClick: () -> Unit,
    onViewArtist: (String) -> Unit,
    onPlaylistClick: (Int) -> Unit,
    viewModel: PlayerViewModel = hiltViewModel(),
    playlistViewModel: PlaylistViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val favoriteMusics = uiState.favoriteMusics

    val playlists by viewModel.playlists.collectAsStateWithLifecycle(
        initialValue = emptyList()
    )

    val allPlaylists by playlistViewModel.playlists.collectAsStateWithLifecycle()
    val favoritePlaylistIds by playlistViewModel.favoritePlaylistIds
        .collectAsStateWithLifecycle()

    val favoritePlaylists = allPlaylists.filter {
        it.id in favoritePlaylistIds
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var selectedMusic by remember { mutableStateOf<Music?>(null) }
    var showPlaylistContent by remember { mutableStateOf(false) }

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    LaunchedEffect(viewModel) {
        viewModel.addMusicResult.collect { result ->
            if (!result) {
                snackbarHostState.showSnackbar(
                    message = "This song is already in this playlist"
                )
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0xFF09070D),
                        0.35f to Color(0xFF130D1B),
                        0.70f to Color(0xFF0C0912),
                        1.0f to Color(0xFF07060A)
                    )
                )
            )
    ) {

        // Background ambient bubbles

        Box(
            modifier = Modifier
                .offset(x = (-110).dp, y = 100.dp)
                .size(270.dp)
                .blur(80.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0x665B347D),
                            Color(0x33502A70),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
        )

        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = 120.dp, y = (-40).dp)
                .size(280.dp)
                .blur(85.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0x554B326A),
                            Color(0x22442A60),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = (-100).dp, y = 100.dp)
                .size(260.dp)
                .blur(80.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0x55452B65),
                            Color(0x22452B65),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(bottom = 210.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // Header

            item {
                Spacer(modifier = Modifier.height(56.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.05f))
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
                            modifier = Modifier.size(25.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = "Your Favorites",
                        color = Color(0xFFF0EDF3),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Normal
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "${favoriteMusics.size} liked songs",
                    color = Color(0xFFAAA0B2),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal
                )

                Spacer(modifier = Modifier.height(12.dp))
            }

            // Liked Playlists

            if (favoritePlaylists.isNotEmpty()) {

                item {
                    Text(
                        text = "Liked Playlists",
                        color = Color(0xFFF0EDF3),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Normal,
                        modifier = Modifier.padding(
                            top = 8.dp,
                            bottom = 4.dp
                        )
                    )
                }

                items(
                    items = favoritePlaylists,
                    key = { "favorite_playlist_${it.id}" }
                ) { playlist ->

                    FavoritePlaylistItem(
                        playlist = playlist,
                        playlistViewModel = playlistViewModel,
                        onClick = {
                            onPlaylistClick(playlist.id)
                        }
                    )
                }
            }
            item {
                Text(
                    text = "Liked Songs",
                    color = Color(0xFFF0EDF3),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Normal,
                    modifier = Modifier.padding(
                        top = 12.dp,
                        bottom = 4.dp
                    )
                )
            }
            // Favorite Songs

            if (favoriteMusics.isEmpty()) {

                item {
                    Box(
                        modifier = Modifier
                            .fillParentMaxSize()
                            .padding(bottom = 70.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.MusicNote,
                                contentDescription = null,
                                tint = Color(0xFFB99ACD),
                                modifier = Modifier.size(52.dp)
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "No favorites yet",
                                color = Color(0xFFF0EDF3),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Normal
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "Songs you like will appear here.",
                                color = Color(0xFFAAA0B2),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Normal
                            )
                        }
                    }
                }

            } else {

                items(
                    items = favoriteMusics,
                    key = { it.id }
                ) { music ->

                    FavoriteMusicItem(
                        music = music,
                        context = context,
                        onClick = {
                            onMusicClick(music)
                        },
                        onFavoriteClick = {
                            viewModel.onFavoriteClick(music)
                        },
                        onMoreClick = {
                            selectedMusic = music
                            showPlaylistContent = false
                        }
                    )
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 150.dp)
        )

        // Bottom Sheet

        if (selectedMusic != null) {

            ModalBottomSheet(
                onDismissRequest = {
                    selectedMusic = null
                    showPlaylistContent = false
                },
                sheetState = sheetState,
                containerColor = Color(0xFF292929).copy(alpha = 0.90f),
                contentColor = Color(0xFFF0EDF3),
                tonalElevation = 0.dp,

                dragHandle = {
                    BottomSheetDefaults.DragHandle(
                        color = Color.White.copy(alpha = 0.05f)
                    )
                }
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = Color(0xFF292929).copy(alpha = 0.98f),
                            shape = RoundedCornerShape(
                                topStart = 28.dp,
                                topEnd = 28.dp
                            )
                        )
                        .border(
                            width = 1.dp,
                            color = Color.White.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(
                                topStart = 28.dp,
                                topEnd = 28.dp
                            )
                        )
                        .padding(bottom = 24.dp)
                ) {

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = 20.dp,
                                vertical = 12.dp
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(selectedMusic?.imageUrl)
                                .crossfade(true)
                                .error(R.drawable.default_music_cover)
                                .fallback(R.drawable.default_music_cover)
                                .build(),
                            contentDescription = selectedMusic?.title,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(10.dp)),
                            contentScale = ContentScale.Crop
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 12.dp)
                        ) {

                        Text(
                                text = selectedMusic?.title.orEmpty(),
                                color = Color(0xFFF0EDF3),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Normal,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = selectedMusic?.artist.orEmpty(),
                                color = Color(0xFFAAA0B2),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (showPlaylistContent) {

                        Text(
                            text = "Choose a Playlist",
                            color = Color(0xFFF0EDF3),
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Normal,
                            modifier = Modifier.padding(
                                horizontal = 24.dp,
                                vertical = 12.dp
                            )
                        )

                        if (playlists.isEmpty()) {

                            Text(
                                text = "No playlists yet",
                                color = Color(0xFFAAA0B2),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Normal,
                                modifier = Modifier.padding(
                                    horizontal = 24.dp,
                                    vertical = 20.dp
                                )
                            )

                        } else {

                            playlists.forEach { playlist ->

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            val music = selectedMusic

                                            if (music != null) {

                                                viewModel.addMusicToPlaylist(
                                                    playlistId = playlist.id,
                                                    musicId = music.id
                                                )

                                                scope.launch {
                                                    sheetState.hide()
                                                    selectedMusic = null
                                                    showPlaylistContent = false
                                                }
                                            }
                                        }
                                        .padding(
                                            horizontal = 24.dp,
                                            vertical = 16.dp
                                        ),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {

                                Icon(
                                        imageVector = Icons.Default.QueueMusic,
                                        contentDescription = null,
                                        tint = Color(0xFFD4C5DF),
                                        modifier = Modifier.size(22.dp)
                                    )

                                    Spacer(modifier = Modifier.width(16.dp))

                                    Text(
                                        text = playlist.name,
                                        color = Color(0xFFF0EDF3),
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Normal
                                    )
                                }
                            }
                        }

                    } else {

                        // Add to Playlist

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showPlaylistContent = true
                                }
                                .padding(
                                    horizontal = 24.dp,
                                    vertical = 16.dp
                                ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                        Icon(
                                imageVector = Icons.Default.PlaylistAdd,
                                contentDescription = null,
                                tint = Color(0xFFD4C5DF),
                                modifier = Modifier.size(24.dp)
                            )

                            Spacer(modifier = Modifier.width(20.dp))

                            Text(
                                text = "Add to Playlist",
                                color = Color(0xFFF0EDF3),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Normal
                            )
                        }

                        // Share

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {

                                    val music = selectedMusic

                                    if (music != null) {

                                        val shareIntent = Intent(
                                            Intent.ACTION_SEND
                                        ).apply {
                                            type = "text/plain"

                                            putExtra(
                                                Intent.EXTRA_TEXT,
                                                "${music.title} - ${music.artist}\n${music.audioUrl}"
                                            )
                                        }

                                        context.startActivity(
                                            Intent.createChooser(
                                                shareIntent,
                                                "Share Music"
                                            )
                                        )
                                    }

                                    selectedMusic = null
                                }
                                .padding(
                                    horizontal = 24.dp,
                                    vertical = 16.dp
                                ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                        Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = null,
                                tint = Color(0xFFD4C5DF),
                                modifier = Modifier.size(24.dp)
                            )

                            Spacer(modifier = Modifier.width(20.dp))

                            Text(
                                text = "Share",
                                color = Color(0xFFF0EDF3),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Normal
                            )
                        }

                        // Go to Artist

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {

                                    val artistId = selectedMusic
                                        ?.artist
                                        ?.let { getArtistId(it) }

                                    selectedMusic = null

                                    if (artistId != null) {
                                        onViewArtist(artistId)
                                    }
                                }
                                .padding(
                                    horizontal = 24.dp,
                                    vertical = 16.dp
                                ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                        Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = null,
                                tint = Color(0xFFD4C5DF),
                                modifier = Modifier.size(24.dp)
                            )

                            Spacer(modifier = Modifier.width(20.dp))

                            Text(
                                text = "Go to Artist",
                                color = Color(0xFFF0EDF3),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }
    }
}

// Artist ID

private fun getArtistId(artistName: String): String {

    val id = artistName
        .trim()
        .lowercase()
        .replace(" ", "_")

    return if (id == "eminem") "eminem1" else id
}

// Favorite Music Item

@Composable
private fun FavoriteMusicItem(
    music: Music,
    context: Context,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onMoreClick: () -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.Transparent)
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.06f),
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(music.imageUrl)
                .crossfade(true)
                .error(R.drawable.default_music_cover)
                .fallback(R.drawable.default_music_cover)
                .build(),
            contentDescription = music.title,
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(12.dp)),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp)
        ) {

        Text(
                text = music.title,
                color = Color(0xFFF0EDF3),
                fontSize = 15.sp,
                fontWeight = FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = music.artist,
                color = Color(0xFFAAA0B2),
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        IconButton(onClick = onClick) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = "Play",
                tint = Color(0xFFE8E0ED),
                modifier = Modifier.size(24.dp)
            )
        }

        IconButton(onClick = onFavoriteClick) {
            Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = "Remove from favorites",
                tint = Color(0xFFB99ACD),
                modifier = Modifier.size(22.dp)
            )
        }

        IconButton(onClick = onMoreClick) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = "More options",
                tint = Color(0xFFAAA0B2),
                modifier = Modifier.size(23.dp)
            )
        }
    }
}

// Favorite Playlist Item

@Composable
private fun FavoritePlaylistItem(
    playlist: PlaylistEntity,
    playlistViewModel: PlaylistViewModel,
    onClick: () -> Unit
) {

    val musics by remember(playlist.id) {
        playlistViewModel.getPlaylistMusic(playlist.id)
    }.collectAsStateWithLifecycle(
        initialValue = emptyList()
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White.copy(alpha = 0.025f))
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.07f),
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        PlaylistCover(
            imageUri = playlist.imageUri,
            musics = musics,
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(12.dp))
        )

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = playlist.name,
            color = Color(0xFFF0EDF3),
            fontSize = 15.sp,
            fontWeight = FontWeight.Normal,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = Color(0xFFAAA0B2),
            modifier = Modifier.size(22.dp)
        )
    }
}

