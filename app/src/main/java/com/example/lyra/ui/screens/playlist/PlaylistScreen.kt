package com.example.lyra.ui.screens.playlist

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.lyra.PlaylistCover
import com.example.lyra.ui.theme.KalamFontFamily

@Composable
fun PlaylistScreen(
    onPlaylistClick: (Int) -> Unit,
    viewModel: PlaylistViewModel = hiltViewModel()
) {
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()

    var showCreateDialog by remember {
        mutableStateOf(false)
    }

    var playlistName by remember {
        mutableStateOf("")
    }

    var selectedImageUri by remember {
        mutableStateOf<Uri?>(null)
    }

    val context = LocalContext.current

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    LaunchedEffect(Unit) {
        viewModel.createPlaylistResult.collect { isCreated ->
            if (isCreated) {
                showCreateDialog = false
                playlistName = ""
                selectedImageUri = null
            } else {
                snackbarHostState.showSnackbar(
                    message = "You already have a playlist with this name."
                )
            }
        }
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        selectedImageUri = uri

        uri?.let {
            try {
                context.contentResolver.takePersistableUriPermission(
                    it,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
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

        // Ambient Background Bubbles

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

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {

            Spacer(
                modifier = Modifier.height(46.dp)
            )

            // Header

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Your Playlists",
                    color = Color(0xFFF0EDF3),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Normal
                )

                IconButton(
                    onClick = {
                        showCreateDialog = true
                    },
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(
                            Color.White.copy(alpha = 0.05f)
                        )
                        .border(
                            1.dp,
                            Color.White.copy(alpha = 0.12f),
                            CircleShape
                        )
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Create Playlist",
                        tint = Color.White,
                        modifier = Modifier.size(23.dp)
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(24.dp)
            )

            // Two-column Playlist Grid

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                contentPadding = PaddingValues(
                    top = 8.dp,
                    bottom = 210.dp
                )
            ) {

                items(
                    items = playlists,
                    key = { it.id }
                ) { playlist ->

                    val playlistMusicsFlow = remember(playlist.id) {
                        viewModel.getPlaylistMusic(playlist.id)
                    }

                    val playlistMusics by playlistMusicsFlow
                        .collectAsStateWithLifecycle(
                            initialValue = emptyList()
                        )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(0.85f)
                            .clip(
                                RoundedCornerShape(18.dp)
                            )
                            .background(
                                Color(0xFF302D34)
                            )
                            .clickable {
                                onPlaylistClick(playlist.id)
                            }
                    ) {

                        PlaylistCover(
                            imageUri = playlist.imageUri,
                            musics = playlistMusics,
                            modifier = Modifier.fillMaxSize()
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color.Black.copy(alpha = 0.35f),
                                            Color.Black.copy(alpha = 0.65f)
                                        )
                                    )
                                )
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = playlist.name,
                                color = Color.White,
                                fontSize = 18.sp,
                                fontFamily = KalamFontFamily,
                                fontWeight = FontWeight.Normal,
                                maxLines = 2,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        // Create Playlist Dialog

        if (showCreateDialog) {

            Dialog(
                onDismissRequest = {
                    showCreateDialog = false
                    playlistName = ""
                    selectedImageUri = null
                },
                properties = DialogProperties(
                    usePlatformDefaultWidth = false
                )
            ) {

                Box(
                    modifier = Modifier.fillMaxSize()
                ) {

                    // Dialog Card

                    Surface(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .fillMaxWidth(0.88f)
                            .widthIn(max = 420.dp),
                        shape = RoundedCornerShape(28.dp),
                        color = Color(0xFF292929).copy(alpha = 0.98f)
                    ) {

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {

                            // Dialog Title

                            Text(
                                text = "Create Playlist",
                                color = Color(0xFFF0EDF3),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Normal,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 16.dp)
                            )

                            // Shared Control Dimensions

                            val textFieldHeight = 60.dp
                            val buttonHeight = 50.dp
                            val controlShape = RoundedCornerShape(16.dp)

                            // Playlist Name TextField

                            OutlinedTextField(
                                value = playlistName,
                                onValueChange = {
                                    playlistName = it
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(textFieldHeight),
                                label = {
                                    Text(
                                        text = "Playlist Name",
                                        fontFamily = KalamFontFamily,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Normal
                                    )
                                },
                                textStyle = LocalTextStyle.current.copy(
                                    fontFamily = KalamFontFamily,
                                    fontSize = 16.sp,
                                    color = Color.White
                                ),
                                singleLine = true,
                                shape = controlShape,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedLabelColor = Color(0xFFB36ACB),
                                    unfocusedLabelColor = Color(0xFFAAA0B2),
                                    cursorColor = Color(0xFFB36ACB),
                                    focusedBorderColor = Color(0xFFB36ACB),
                                    unfocusedBorderColor = Color.Gray
                                )
                            )

                            Spacer(
                                modifier = Modifier.height(12.dp)
                            )

                            // Choose Cover Button

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(buttonHeight)
                                    .clip(controlShape)
                                    .border(
                                        width = 1.dp,
                                        color = Color(0xFFB36ACB),
                                        shape = controlShape
                                    )
                                    .clickable {
                                        imagePicker.launch(
                                            PickVisualMediaRequest(
                                                ActivityResultContracts.PickVisualMedia.ImageOnly
                                            )
                                        )
                                    },
                                contentAlignment = Alignment.Center
                            ) {

                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AddPhotoAlternate,
                                        contentDescription = null,
                                        modifier = Modifier.size(21.dp),
                                        tint = Color(0xFFE0B0F0)
                                    )

                                    Spacer(
                                        Modifier.width(10.dp)
                                    )

                                    Text(
                                        text = if (selectedImageUri == null) {
                                            "Choose Playlist Cover"
                                        } else {
                                            "Change Playlist Cover"
                                        },
                                        fontSize = 12.sp,
                                        color = Color(0xFFE0B0F0),
                                        fontWeight = FontWeight.Normal
                                    )
                                }
                            }

                            selectedImageUri?.let { uri ->

                                Spacer(
                                    modifier = Modifier.height(16.dp)
                                )

                                AsyncImage(
                                    model = uri,
                                    contentDescription = "Playlist Cover",
                                    modifier = Modifier
                                        .size(140.dp)
                                        .clip(
                                            RoundedCornerShape(18.dp)
                                        )
                                        .border(
                                            2.dp,
                                            Color(0xFFB36ACB),
                                            RoundedCornerShape(18.dp)
                                        ),
                                    contentScale = ContentScale.Crop
                                )

                                Spacer(
                                    modifier = Modifier.height(8.dp)
                                )

                                Text(
                                    text = "Cover selected successfully",
                                    color = Color(0xFFE0B0F0),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Normal
                                )
                            }

                            Spacer(
                                modifier = Modifier.height(24.dp)
                            )


                            // Dialog Buttons

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(
                                    16.dp,
                                    Alignment.End
                                ),
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                TextButton(
                                    onClick = {
                                        showCreateDialog = false
                                        playlistName = ""
                                        selectedImageUri = null
                                    }
                                ) {
                                    Text(
                                        "Cancel",
                                        color = Color.White,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Normal
                                    )
                                }

                                TextButton(
                                    onClick = {
                                        if (playlistName.isNotBlank()) {
                                            viewModel.createPlaylist(
                                                name = playlistName,
                                                imageUri = selectedImageUri?.toString()
                                            )
                                        }
                                    }
                                ) {
                                    Text(
                                        "Create",
                                        color = Color(0xFFB36ACB),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }

                    // Snackbar - Bottom of the Screen

                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(
                                horizontal = 20.dp,
                                vertical = 100.dp
                            ),
                        snackbar = { data ->
                            Surface(
                                color = Color(0xFF292929),
                                shape = RoundedCornerShape(14.dp),
                                shadowElevation = 8.dp
                            ) {
                                Text(
                                    text = data.visuals.message,
                                    color = Color(0xFFF0EDF3),
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(
                                            horizontal = 16.dp,
                                            vertical = 14.dp
                                        )
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}

