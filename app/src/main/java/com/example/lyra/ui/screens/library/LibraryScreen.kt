package com.example.lyra.ui.screens.library

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.lyra.R
import com.example.lyra.ui.screens.player.PlayerViewModel
@Composable
fun LibraryScreen(
    onMusicClick: (String) -> Unit,
    viewModel: LibraryViewModel = hiltViewModel(),
    playerViewModel: PlayerViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val listState = rememberLazyListState()

    var selectedMusicIds by remember {
        mutableStateOf(setOf<String>())
    }

    var showDeleteConfirmation by remember {
        mutableStateOf(false)
    }

    val isSelectionMode = selectedMusicIds.isNotEmpty()

    val permission = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
    }

    val hasPermission = remember {
        ContextCompat.checkSelfPermission(
            context,
            permission
        ) == PackageManager.PERMISSION_GRANTED
    }

    LaunchedEffect(hasPermission) {
        if (hasPermission) {
            viewModel.loadLocalMusics()
        }
    }

    BackHandler(
        enabled = isSelectionMode && !showDeleteConfirmation
    ) {
        selectedMusicIds = emptySet()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF271033),
                        Color(0xFF100B16),
                        Color.Black
                    )
                )
            )
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            state = listState,
            contentPadding = PaddingValues(
                top = 30.dp,
                bottom = 190.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isSelectionMode) {
                            "${selectedMusicIds.size} selected"
                        } else {
                            "Offline Library"
                        },
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color.White,
                        style = MaterialTheme.typography.headlineMedium,
                        modifier = Modifier.weight(1f)
                    )

                    if (isSelectionMode) {
                        TextButton(
                            onClick = {
                                selectedMusicIds =
                                    if (selectedMusicIds.size == uiState.musics.size) {
                                        emptySet()
                                    } else {
                                        uiState.musics.map { it.id }.toSet()
                                    }
                            }
                        ) {
                            Text(
                                text = if (
                                    selectedMusicIds.size == uiState.musics.size
                                ) {
                                    "Deselect All"
                                } else {
                                    "Select All"
                                },
                                color = Color(0xFFB36ACB),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Normal
                            )
                        }

                        IconButton(
                            onClick = {
                                showDeleteConfirmation = true
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Remove selected songs from Lyra",
                                tint = Color.White,
                                modifier = Modifier.size(23.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            when {
                !hasPermission -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(400.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Permission required to access your music",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Normal,
                                color = Color.White
                            )
                        }
                    }
                }

                uiState.isLoading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(400.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }

                uiState.errorMessage != null -> {
                    item {
                        Text(
                            text = uiState.errorMessage!!,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Normal
                        )
                    }
                }

                uiState.musics.isEmpty() -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(400.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No music found on your device",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Normal,
                                color = Color.White
                            )
                        }
                    }
                }

                else -> {
                    items(
                        items = uiState.musics,
                        key = { it.id }
                    ) { music ->

                        val isSelected = music.id in selectedMusicIds

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(72.dp)
                                .then(
                                    if (isSelected) {
                                        Modifier.shadow(
                                            elevation = 12.dp,
                                            shape = RoundedCornerShape(12.dp),
                                            ambientColor = Color(0xFF080808),
                                            spotColor = Color(0xFF080808)
                                        )
                                    } else {
                                        Modifier
                                    }
                                )
                                .background(
                                    color = if (isSelected) {
                                        Color(0x223B1748)
                                    } else {
                                        Color.Transparent
                                    },
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .border(
                                    width = if (isSelected) 1.dp else 0.dp,
                                    color = if (isSelected) {
                                        Color(0x557A4B8A)
                                    } else {
                                        Color.Transparent
                                    },
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .combinedClickable(
                                    onClick = {
                                        if (isSelectionMode) {
                                            selectedMusicIds =
                                                if (isSelected) {
                                                    selectedMusicIds - music.id
                                                } else {
                                                    selectedMusicIds + music.id
                                                }
                                        } else {
                                            onMusicClick(music.id)
                                        }
                                    },
                                    onLongClick = {
                                        selectedMusicIds =
                                            selectedMusicIds + music.id
                                    }
                                )
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            // Selection circle - LEFT
                            if (isSelectionMode) {
                                Icon(
                                    imageVector = if (isSelected) {
                                        Icons.Default.CheckCircle
                                    } else {
                                        Icons.Default.RadioButtonUnchecked
                                    },
                                    contentDescription = if (isSelected) {
                                        "Selected"
                                    } else {
                                        "Not selected"
                                    },
                                    tint = if (isSelected) {
                                        Color(0xFFD49AE8)
                                    } else {
                                        Color.Gray
                                    },
                                    modifier = Modifier.size(22.dp)
                                )

                                Spacer(
                                    modifier = Modifier.width(10.dp)
                                )
                            }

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

                            Spacer(modifier = Modifier.width(10.dp))

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = music.title,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Text(
                                    text = music.artist,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = Color.White,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Icon(
                                imageVector = Icons.Default.MusicNote,
                                contentDescription = "Play music",
                                tint = Color.White,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                }
            }
        }

        // Delete confirmation dialog
        if (showDeleteConfirmation) {
            AlertDialog(
                onDismissRequest = {
                    showDeleteConfirmation = false
                },
                title = {
                    Text(
                        text = "Remove selected songs?",
                        color = Color.White,
                        fontWeight = FontWeight.Normal,
                        fontSize = 18.sp
                    )
                },
                text = {
                    Text(
                        text = "Are you sure you want to remove ${selectedMusicIds.size} selected songs from your Lyra library?",
                        color = Color.LightGray,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Normal
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.hideMusics(selectedMusicIds.toList())
                            selectedMusicIds = emptySet()
                            showDeleteConfirmation = false
                        }
                    ) {
                        Text(
                            text = "Remove",
                            color = Color(0xFFB36ACB),
                            fontWeight = FontWeight.Normal
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showDeleteConfirmation = false
                        }
                    ) {
                        Text(
                            text = "Cancel",
                            color = Color.LightGray,
                            fontWeight = FontWeight.Normal
                        )
                    }
                },
                containerColor = Color(0xFF211729),
                shape = RoundedCornerShape(20.dp)
            )
        }
    }
}

