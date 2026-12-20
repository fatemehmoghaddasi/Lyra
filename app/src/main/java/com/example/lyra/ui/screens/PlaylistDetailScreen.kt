package com.example.lyra.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.data.model.Music
import com.example.lyra.R
import com.example.lyra.ui.screens.playlist.PlaylistViewModel
import com.example.lyra.ui.theme.KalamFontFamily
import com.example.lyra.ui.theme.LyraPurple
import com.example.lyra.ui.theme.SheetBackground


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistDetailScreen(
    playlistId: Int,
    onBackClick: () -> Unit,
    onViewArtist: (String) -> Unit = {},
    viewModel: PlaylistViewModel = hiltViewModel()
) {
    val context = LocalContext.current

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->

        uri?.let {
            try {
                context.contentResolver.takePersistableUriPermission(
                    it,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
            }

            viewModel.updatePlaylistCover(
                playlistId = playlistId,
                imageUri = it.toString()
            )
        }
    }

    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val playlist = playlists.find { it.id == playlistId }

    val musics by viewModel.getPlaylistMusic(playlistId)
        .collectAsStateWithLifecycle(initialValue = emptyList())

    val allMusicsFlow = remember {
        viewModel.getAllMusicsFlow()
    }

    val allMusics by allMusicsFlow.collectAsStateWithLifecycle(
        initialValue = emptyList()
    )

    var showPlaylistOptionsSheet by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var showAddSongsSheet by remember { mutableStateOf(false) }
    var showSongOptionsSheet by remember { mutableStateOf(false) }

    var selectedMusic by remember {
        mutableStateOf<Music?>(null)
    }

    var editedPlaylistName by remember {
        mutableStateOf("")
    }

    val playlistOptionsSheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    val addSongsSheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    val songOptionsSheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        if (playlist != null) {

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 190.dp)
            ) {

                // Playlist header
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(370.dp)
                    ) {

                        AsyncImage(
                            model = playlist.imageUri
                                ?: R.drawable.playlist_default,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color(0x55303030),
                                            Color(0xAA111111),
                                            Color.Black
                                        )
                                    )
                                )
                        )

                        // Top bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    start = 12.dp,
                                    end = 12.dp,
                                    top = 40.dp
                                ),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            IconButton(
                                onClick = onBackClick,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x5530203B))
                            ) {
                                Icon(
                                    Icons.Default.ChevronLeft,
                                    contentDescription = "Back",
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp)
                                )
                            }

                            IconButton(
                                onClick = {
                                    showPlaylistOptionsSheet = true
                                }
                            ) {
                                Icon(
                                    Icons.Default.MoreVert,
                                    contentDescription = "Playlist options",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        // Playlist title
                        Text(
                            text = playlist.name,
                            color = Color.White,
                            fontFamily = KalamFontFamily,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Normal,
                            maxLines = 1,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 30.dp)
                        )
                    }
                }

                // Songs header and playback controls
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = 16.dp,
                                end = 16.dp,
                                top = 24.dp,
                                bottom = 16.dp
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Text(
                            text = "Songs",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Normal,
                            modifier = Modifier.weight(1f)
                        )

                        IconButton(
                            onClick = {
                                viewModel.shufflePlaylist(musics)
                            }
                        ) {
                            Icon(
                                Icons.Default.Shuffle,
                                contentDescription = "Shuffle",
                                tint = LyraPurple,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        IconButton(
                            onClick = {
                                viewModel.playPlaylist(musics)
                            },
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(LyraPurple)
                        ) {
                            Icon(
                                Icons.Default.PlayArrow,
                                contentDescription = "Play",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }

                // Playlist songs
                items(
                    items = musics,
                    key = { it.id }
                ) { music ->

                    val songFavoriteFlow = remember(music.id) {
                        viewModel.isMusicFavorite(music.id)
                    }

                    val isSongFavorite by songFavoriteFlow
                        .collectAsStateWithLifecycle(initialValue = false)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = 12.dp,
                                vertical = 5.dp
                            )
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF211829))
                            .clickable {
                                val index = musics.indexOf(music)
                                viewModel.playPlaylist(musics, index)
                            }
                            .padding(8.dp),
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
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )

                        Spacer(Modifier.width(10.dp))

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = music.title,
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(Modifier.height(5.dp))

                            Text(
                                text = music.artist,
                                color = Color.LightGray,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Song favorite button
                        IconButton(
                            onClick = {
                                viewModel.toggleFavoriteMusic(
                                    music,
                                    isSongFavorite
                                )
                            }
                        ) {
                            Icon(
                                imageVector = if (isSongFavorite) {
                                    Icons.Default.Favorite
                                } else {
                                    Icons.Default.FavoriteBorder
                                },
                                contentDescription = "Favorite song",
                                tint = if (isSongFavorite) {
                                    LyraPurple
                                } else {
                                    Color.LightGray
                                },
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        // Remove song button
                        IconButton(
                            onClick = {
                                viewModel.removeMusicFromPlaylist(
                                    playlistId,
                                    music.id
                                )
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.RemoveCircleOutline,
                                contentDescription = "Remove from playlist",
                                tint = Color.LightGray,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        // Song three-dot menu
                        IconButton(
                            onClick = {
                                selectedMusic = music
                                showSongOptionsSheet = true
                            }
                        ) {
                            Icon(
                                Icons.Default.MoreVert,
                                contentDescription = "Song options",
                                tint = Color.LightGray,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            // Playlist options bottom sheet
            if (showPlaylistOptionsSheet) {
                ModalBottomSheet(
                    onDismissRequest = {
                        showPlaylistOptionsSheet = false
                    },
                    sheetState = playlistOptionsSheetState,
                    containerColor = SheetBackground,
                    contentColor = Color.White,
                    dragHandle = {
                        BottomSheetDefaults.DragHandle(
                            color = Color.Gray
                        )
                    }
                ) {

                    SheetOption(
                        icon = Icons.Default.Add,
                        title = "Add songs",
                        onClick = {
                            showPlaylistOptionsSheet = false
                            showAddSongsSheet = true
                        }
                    )

                    SheetOption(
                        icon = Icons.Default.Edit,
                        title = "Rename playlist",
                        onClick = {
                            editedPlaylistName = playlist.name
                            showPlaylistOptionsSheet = false
                            showRenameDialog = true
                        }
                    )

                    SheetOption(
                        icon = Icons.Default.Image,
                        title = "Edit Cover",
                        onClick = {
                            showPlaylistOptionsSheet = false

                            imagePicker.launch(
                                PickVisualMediaRequest(
                                    ActivityResultContracts.PickVisualMedia.ImageOnly
                                )
                            )
                        }
                    )

                    SheetOption(
                        icon = Icons.Default.Delete,
                        title = "Delete Playlist",
                        onClick = {
                            showPlaylistOptionsSheet = false
                            showDeleteDialog = true
                        }
                    )

                    SheetOption(
                        icon = Icons.Default.Share,
                        title = "Share",
                        onClick = {
                            showPlaylistOptionsSheet = false

                            val songsText = musics.joinToString(
                                separator = "\n"
                            ) {
                                "${it.title} - ${it.artist}"
                            }

                            val shareText = buildString {
                                append(playlist.name)
                                append("\n\n")
                                if (songsText.isNotBlank()) {
                                    append(songsText)
                                } else {
                                    append("My playlist on Lyra")
                                }
                            }

                            val shareIntent = Intent(
                                Intent.ACTION_SEND
                            ).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    shareText
                                )
                            }

                            context.startActivity(
                                Intent.createChooser(
                                    shareIntent,
                                    "Share playlist"
                                )
                            )
                        }
                    )

                    Spacer(Modifier.height(24.dp))
                }
            }

            // Add songs bottom sheet
            if (showAddSongsSheet) {
                ModalBottomSheet(
                    onDismissRequest = {
                        showAddSongsSheet = false
                    },
                    sheetState = addSongsSheetState,
                    containerColor = SheetBackground,
                    contentColor = Color.White
                ) {

                    Text(
                        text = "Add songs",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color.White,
                        modifier = Modifier.padding(
                            start = 20.dp,
                            bottom = 16.dp
                        )
                    )

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 500.dp),
                        contentPadding = PaddingValues(
                            start = 12.dp,
                            end = 12.dp,
                            bottom = 30.dp
                        )
                    ) {
                        items(
                            items = allMusics,
                            key = { it.id }
                        ) { music ->

                            val alreadyAdded = musics.any {
                                it.id == music.id
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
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
                                        .clip(RoundedCornerShape(8.dp)),
                                    contentScale = ContentScale.Crop
                                )

                                Spacer(Modifier.width(12.dp))

                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = music.title,
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Normal,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Text(
                                        text = music.artist,
                                        color = Color.LightGray,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Normal,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                TextButton(
                                    // enabled = !alreadyAdded,
                                    onClick = {
                                        viewModel.addMusicToPlaylist(
                                            playlistId,
                                            music.id
                                        )
                                    }
                                ) {
                                    Text(
                                        text = if (alreadyAdded) {
                                            "Added"
                                        } else {
                                            "Add"
                                        },
                                        color = if (alreadyAdded) {
                                            Color.Gray
                                        } else {
                                            LyraPurple
                                        },
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Song options bottom sheet
            val currentSelectedMusic = selectedMusic

            if (showSongOptionsSheet && currentSelectedMusic != null) {

                val selectedFavoriteFlow = remember(currentSelectedMusic.id) {
                    viewModel.isMusicFavorite(currentSelectedMusic.id)
                }

                val isSelectedFavorite by selectedFavoriteFlow
                    .collectAsStateWithLifecycle(initialValue = false)

                ModalBottomSheet(
                    onDismissRequest = {
                        showSongOptionsSheet = false
                        selectedMusic = null
                    },
                    sheetState = songOptionsSheetState,
                    containerColor = SheetBackground,
                    contentColor = Color.White
                ) {

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(currentSelectedMusic.imageUrl)
                                .crossfade(true)
                                .error(R.drawable.default_music_cover)
                                .fallback(R.drawable.default_music_cover)
                                .build(),
                            contentDescription = currentSelectedMusic.title,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )

                        Spacer(Modifier.width(12.dp))

                        Column {
                            Text(
                                text = currentSelectedMusic.title,
                                color = Color.White,
                                fontWeight = FontWeight.Normal,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Text(
                                text = currentSelectedMusic.artist,
                                color = Color.LightGray,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    HorizontalDivider(
                        color = Color.White.copy(alpha = 0.15f),
                        modifier = Modifier.padding(vertical = 8.dp)
                    )

                    SheetOption(
                        icon = if (isSelectedFavorite) {
                            Icons.Default.Favorite
                        } else {
                            Icons.Default.FavoriteBorder
                        },
                        title = if (isSelectedFavorite) "Liked" else "Like",
                        tint = LyraPurple,
                        onClick = {
                            viewModel.toggleFavoriteMusic(
                                currentSelectedMusic,
                                isSelectedFavorite
                            )
                        }
                    )

                    SheetOption(
                        icon = Icons.Default.RemoveCircleOutline,
                        title = "Remove from this Playlist",
                        onClick = {
                            viewModel.removeMusicFromPlaylist(
                                playlistId,
                                currentSelectedMusic.id
                            )
                            showSongOptionsSheet = false
                            selectedMusic = null
                        }
                    )

                    SheetOption(
                        icon = Icons.Default.Share,
                        title = "Share",
                        onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "${currentSelectedMusic.title} - ${currentSelectedMusic.artist}\n${currentSelectedMusic.audioUrl}"
                                )
                            }

                            context.startActivity(
                                Intent.createChooser(
                                    shareIntent,
                                    "Share music"
                                )
                            )
                        }
                    )

                    SheetOption(
                        icon = Icons.Default.Person,
                        title = "View Artist",
                        onClick = {
                            val artistId = viewModel.getArtistIdByName(
                                currentSelectedMusic.artist
                            )

                            showSongOptionsSheet = false
                            selectedMusic = null

                            if (artistId != null) {
                                onViewArtist(artistId)
                            }
                        }
                    )

                    Spacer(Modifier.height(24.dp))
                }
            }

            // Rename playlist dialog
            if (showRenameDialog) {
                AlertDialog(
                    onDismissRequest = {
                        showRenameDialog = false
                    },
                    title = {
                        Text(
                            "Rename playlist",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Normal
                        )
                    },
                    text = {
                        OutlinedTextField(
                            value = editedPlaylistName,
                            onValueChange = {
                                editedPlaylistName = it
                            },
                            singleLine = true,
                            label = {
                                Text(
                                    "Playlist name",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Normal
                                )
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = LyraPurple,
                                unfocusedBorderColor = Color.Gray,
                                focusedLabelColor = LyraPurple,
                                unfocusedLabelColor = Color.LightGray,
                                cursorColor = LyraPurple
                            )
                        )
                    },
                    confirmButton = {
                        TextButton(
                            enabled = editedPlaylistName.isNotBlank(),
                            onClick = {
                                viewModel.updatePlaylistName(
                                    playlistId,
                                    editedPlaylistName.trim()
                                )
                                showRenameDialog = false
                            }
                        ) {
                            Text(
                                "Save",
                                color = LyraPurple,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Normal
                            )
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                showRenameDialog = false
                            }
                        ) {
                            Text(
                                "Cancel",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Normal
                            )
                        }
                    },
                    containerColor = Color(0xFF30203B),
                    titleContentColor = Color.White,
                    textContentColor = Color.White
                )
            }

            // Delete playlist dialog
            if (showDeleteDialog) {
                AlertDialog(
                    onDismissRequest = {
                        showDeleteDialog = false
                    },
                    title = {
                        Text(
                            "Delete playlist?",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Normal
                        )
                    },
                    text = {
                        Text(
                            "Are you sure you want to delete \"${playlist.name}\"?",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Normal
                        )
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                viewModel.deletePlaylist(playlist)
                                showDeleteDialog = false
                                onBackClick()
                            }
                        ) {
                            Text(
                                "Delete",
                                color = Color(0xFFFF7777),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Normal
                            )
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                showDeleteDialog = false
                            }
                        ) {
                            Text(
                                "Cancel",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Normal
                            )
                        }
                    },
                    containerColor = Color(0xFF30203B),
                    titleContentColor = Color.White,
                    textContentColor = Color.LightGray
                )
            }
        }
    }
}

@Composable
private fun SheetOption(
    icon: ImageVector,
    title: String,
    tint: Color = Color.White,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(
                horizontal = 24.dp,
                vertical = 18.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )

        Spacer(Modifier.width(20.dp))

        Text(
            text = title,
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Normal
        )
    }
}

