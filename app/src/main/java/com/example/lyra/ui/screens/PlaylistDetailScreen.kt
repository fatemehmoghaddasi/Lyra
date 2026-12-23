package com.example.lyra.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.DeleteOutline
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
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.model.Music
import com.example.lyra.PlaylistCover
import com.example.lyra.R
import com.example.lyra.ui.screens.playlist.PlaylistViewModel
import com.example.lyra.ui.theme.KalamFontFamily
import com.example.lyra.ui.theme.LyraPurple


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

    val playlistFavoriteFlow = remember(playlistId) {
        viewModel.isPlaylistFavorite(playlistId)
    }

    val isPlaylistFavorite by playlistFavoriteFlow
        .collectAsStateWithLifecycle(initialValue = false)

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

    val primaryText = Color(0xFFF0EDF3)
    val secondaryText = Color(0xFFC8C3CE)

    val sheetColor = Color(0xFF202020).copy(alpha = 1f)
    val sheetHandleColor = Color.White.copy(alpha = 0.12f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF191919))
    ) {

        if (playlist != null) {

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 210.dp)
            ) {

                // Playlist header
                item {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(370.dp)
                    ) {

                        PlaylistCover(
                            imageUri = playlist.imageUri,
                            musics = musics,
                            modifier = Modifier.fillMaxSize()
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(230.dp)
                                .align(Alignment.BottomCenter)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color(0xFF191919).copy(alpha = 0.25f),
                                            Color(0xFF191919).copy(alpha = 0.60f),
                                            Color(0xFF191919)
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
                                    .background(
                                        Color.White.copy(alpha = 0.05f)
                                    )
                                    .border(
                                        1.dp,
                                        Color.White.copy(alpha = 0.10f),
                                        CircleShape
                                    )
                            ) {
                                Icon(
                                    Icons.Default.ChevronLeft,
                                    contentDescription = "Back",
                                    tint = primaryText,
                                    modifier = Modifier.size(26.dp)
                                )
                            }

                            IconButton(
                                onClick = {
                                    showPlaylistOptionsSheet = true
                                },
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Color.White.copy(alpha = 0.05f)
                                    )
                                    .border(
                                        1.dp,
                                        Color.White.copy(alpha = 0.10f),
                                        CircleShape
                                    )
                            ) {
                                Icon(
                                    Icons.Default.MoreVert,
                                    contentDescription = "Playlist options",
                                    tint = primaryText,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        // Playlist title
                        Text(
                            text = playlist.name,
                            color = primaryText,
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
                            color = primaryText,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Normal,
                            modifier = Modifier.weight(1f)
                        )

                        // Favorite playlist button
                        IconButton(
                            onClick = {
                                viewModel.toggleFavoritePlaylist(
                                    playlistId,
                                    isPlaylistFavorite
                                )
                            },
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(
                                    Color.White.copy(alpha = 0.06f)
                                )
                                .border(
                                    1.dp,
                                    Color.White.copy(alpha = 0.12f),
                                    CircleShape
                                )
                        ) {
                            Icon(
                                imageVector = if (isPlaylistFavorite) {
                                    Icons.Default.Star
                                } else {
                                    Icons.Default.StarBorder
                                },
                                contentDescription = "Favorite playlist",
                                tint = if (isPlaylistFavorite) {
                                    Color(0xFFE9DDF2)
                                } else {
                                    secondaryText
                                },
                                modifier = Modifier.size(23.dp)
                            )
                        }

                        Spacer(Modifier.width(12.dp))

                        // Shuffle button
                        IconButton(
                            onClick = {
                                viewModel.shufflePlaylist(
                                    playlist = playlist,
                                    musics = musics
                                )
                            },
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF292929))
                                .border(
                                    1.dp,
                                    color = Color.White.copy(alpha = 0.12f),
                                    CircleShape
                                )
                        ) {
                            Icon(
                                Icons.Default.Shuffle,
                                contentDescription = "Shuffle",
                                tint = primaryText,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(Modifier.width(12.dp))

                        // Play button
                        IconButton(
                            onClick = {
                                viewModel.playPlaylist(
                                    playlist = playlist,
                                    musics = musics
                                )
                            },
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFB99ACD))
                                .border(
                                    1.dp,
                                    color = Color(0xFFB99ACD),
                                    CircleShape
                                )
                        ) {
                            Icon(
                                Icons.Default.PlayArrow,
                                contentDescription = "Play",
                                tint = primaryText,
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
                            .background(
                                Color(0xFF292929).copy(alpha = 0.25f)
                            )
                            .border(
                                1.dp,
                                Color.White.copy(alpha = 0.17f),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                val index = musics.indexOf(music)
                                viewModel.playPlaylist(
                                    playlist = playlist,
                                    musics = musics,
                                    startIndex = index
                                )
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
                                color = primaryText,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(Modifier.height(5.dp))

                            Text(
                                text = music.artist,
                                color = secondaryText,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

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
                                    Color(0xFFB99ACD)
                                } else {
                                    secondaryText
                                },
                                modifier = Modifier.size(22.dp)
                            )
                        }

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
                                tint = secondaryText,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        IconButton(
                            onClick = {
                                selectedMusic = music
                                showSongOptionsSheet = true
                            }
                        ) {
                            Icon(
                                Icons.Default.MoreVert,
                                contentDescription = "Song options",
                                tint = secondaryText,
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
                    containerColor = sheetColor,
                    contentColor = primaryText,
                    tonalElevation = 0.dp,
                    dragHandle = {
                        BottomSheetDefaults.DragHandle(
                            color = sheetHandleColor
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
                    // Delete custom playlist cover
                    if (!playlist.imageUri.isNullOrBlank()) {
                        SheetOption(
                            icon = Icons.Default.DeleteOutline,
                            title = "Delete Cover",
                            tint = Color(0xFFFF7777),
                            onClick = {
                                viewModel.updatePlaylistCover(
                                    playlistId = playlistId,
                                    imageUri = null
                                )
                                showPlaylistOptionsSheet = false
                            }
                        )
                    }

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
                    containerColor = sheetColor,
                    contentColor = primaryText,
                    tonalElevation = 0.dp,
                    dragHandle = {
                        BottomSheetDefaults.DragHandle(
                            color = sheetHandleColor
                        )
                    }
                ) {

                    Text(
                        text = "Add songs",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Normal,
                        color = primaryText,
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
                                        color = primaryText,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Normal,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Text(
                                        text = music.artist,
                                        color = secondaryText,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Normal,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                TextButton(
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
                                            primaryText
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
                    containerColor = sheetColor,
                    contentColor = primaryText,
                    tonalElevation = 0.dp,
                    dragHandle = {
                        BottomSheetDefaults.DragHandle(
                            color = sheetHandleColor
                        )
                    }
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

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = currentSelectedMusic.title,
                                color = primaryText,
                                fontWeight = FontWeight.Normal,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Text(
                                text = currentSelectedMusic.artist,
                                color = secondaryText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    HorizontalDivider(
                        color = Color.White.copy(alpha = 0.12f),
                        modifier = Modifier.padding(vertical = 8.dp)
                    )

                    SheetOption(
                        icon = if (isSelectedFavorite) {
                            Icons.Default.Favorite
                        } else {
                            Icons.Default.FavoriteBorder
                        },
                        title = if (isSelectedFavorite) "Liked" else "Like",
                        tint = Color(0xFFB99ACD),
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
                                focusedTextColor = primaryText,
                                unfocusedTextColor = primaryText,
                                focusedBorderColor = LyraPurple,
                                unfocusedBorderColor = Color.Gray,
                                focusedLabelColor = LyraPurple,
                                unfocusedLabelColor = secondaryText,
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
                                color = secondaryText,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Normal
                            )
                        }
                    },
                    containerColor = Color(0xFF292929).copy(alpha = 0.82f),
                    tonalElevation = 0.dp,
                    titleContentColor = primaryText,
                    textContentColor = primaryText
                )
            }

            // Delete playlist dialog

            if (showDeleteDialog) {

                Dialog(
                    onDismissRequest = {
                        showDeleteDialog = false
                    }
                ) {
                    Surface(
                        modifier = Modifier.width(320.dp),
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFF292929)
                    ) {
                        Column(
                            modifier = Modifier.padding(
                                start = 20.dp,
                                end = 20.dp,
                                top = 24.dp,
                                bottom = 16.dp
                            )
                        ) {
                            Text(
                                text = "Are you sure you want to delete \"${playlist.name}\"?",
                                color = secondaryText,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Normal,
                                textAlign = TextAlign.Center,
                                lineHeight = 19.sp,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    onClick = {
                                        showDeleteDialog = false
                                    }
                                ) {
                                    Text(
                                        text = "Cancel",
                                        color = secondaryText,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Normal
                                    )
                                }

                                TextButton(
                                    onClick = {
                                        viewModel.deletePlaylist(playlist)
                                        showDeleteDialog = false
                                        onBackClick()
                                    }
                                ) {
                                    Text(
                                        text = "Delete",
                                        color = Color(0xFFFF7777),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }
                }
            }

        }
    }
}

@Composable
private fun SheetOption(
    icon: ImageVector,
    title: String,
    tint: Color = Color(0xFFF0EDF3),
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
            color = Color(0xFFF0EDF3),
            fontSize = 14.sp,
            fontWeight = FontWeight.Normal
        )
    }
}
