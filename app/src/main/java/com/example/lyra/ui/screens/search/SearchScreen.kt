package com.example.lyra.ui.screens.search


import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.lyra.ui.theme.LyraAccountColors
import com.example.lyra.util.AudioPermission
private val SearchBackground = LyraAccountColors.SearchBackground
private val SearchSurface = LyraAccountColors.SearchSurface
private val SearchPrimary = LyraAccountColors.SearchPrimary
private val SearchSecondary = LyraAccountColors.SearchSecondary
private val SearchAccent = LyraAccountColors.SearchAccent

@Composable
fun SearchScreen(
    onBackClick: () -> Unit,
    onMusicClick: (String) -> Unit,
    onArtistClick: (String) -> Unit,
    viewModel: SearchViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val musicPermission: String = AudioPermission.getPermission()

    var hasMusicPermission by remember(context) {
        mutableStateOf(
            AudioPermission.isGranted(context)
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasMusicPermission = isGranted
    }

    LaunchedEffect(hasMusicPermission) {
        if (hasMusicPermission) {
            viewModel.loadLocalMusics()
        }
    }

    DisposableEffect(lifecycleOwner, context) {

        val observer = LifecycleEventObserver { _, event ->

            if (event == Lifecycle.Event.ON_RESUME) {
                hasMusicPermission = AudioPermission.isGranted(context)

                if (!hasMusicPermission) {
                    viewModel.clearLocalMusics()
                }
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SearchBackground)
            .padding(horizontal = 20.dp)
    ) {

        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 18.dp, bottom = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .size(42.dp)
                    .background(
                        Color.White.copy(alpha = 0.07f),
                        CircleShape
                    )
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.09f),
                        shape = CircleShape
                    )
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronLeft,
                    contentDescription = "Back",
                    tint = SearchPrimary,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Text(
                text = "Search",
                color = SearchPrimary,
                fontSize = 23.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        // Search Field
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Color.White.copy(alpha = 0.055f)
                )
                .border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = 0.09f),
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = SearchSecondary,
                modifier = Modifier.size(22.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (uiState.query.isEmpty()) {
                    Text(
                        text = "Songs, artists...",
                        color = SearchSecondary,
                        fontSize = 14.sp
                    )
                }

                BasicTextField(
                    value = uiState.query,
                    onValueChange = viewModel::onQueryChange,
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(
                        color = SearchPrimary,
                        fontSize = 14.sp
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (uiState.query.isNotEmpty()) {
                IconButton(
                    onClick = viewModel::clearSearch
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Clear search",
                        tint = SearchSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        if (uiState.query.isBlank()) {

            Text(
                text = "Find your music",
                color = SearchPrimary,
                fontSize = 19.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Search for your favorite songs and artists.",
                color = SearchSecondary,
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (!hasMusicPermission) {
                LocalMusicPermissionCard(
                    onClick = {
                        permissionLauncher.launch(musicPermission)
                    }
                )
            }

        } else {

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 210.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                // Artists
                if (uiState.artists.isNotEmpty()) {
                    item {
                        SearchSectionTitle("Artists")
                    }

                    items(
                        items = uiState.artists,
                        key = { "artist_${it.id}" }
                    ) { artist ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    onArtistClick(artist.id)
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(SearchSurface),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = SearchAccent,
                                    modifier = Modifier.size(25.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column {
                                Text(
                                    text = artist.name,
                                    color = SearchPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium
                                )

                                Text(
                                    text = "Artist",
                                    color = SearchSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                // Lyra songs
                if (uiState.musics.isNotEmpty()) {
                    item {
                        SearchSectionTitle("Lyra Music")
                    }

                    items(
                        items = uiState.musics,
                        key = { "music_${it.id}" }
                    ) { music ->
                        SearchMusicItem(
                            title = music.title,
                            artist = music.artist,
                            imageUrl = music.imageUrl,
                            onClick = {
                                onMusicClick(music.id)
                            }
                        )
                    }
                }

                // Local songs
                if (uiState.localMusics.isNotEmpty()) {
                    item {
                        SearchSectionTitle("Offline Music")
                    }

                    items(
                        items = uiState.localMusics,
                        key = { "local_${it.id}" }
                    ) { music ->
                        SearchMusicItem(
                            title = music.title,
                            artist = music.artist,
                            imageUrl = music.imageUrl,
                            onClick = {
                                onMusicClick(music.id)
                            }
                        )
                    }
                }

                // Loading
                if (uiState.isLoading) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = SearchAccent,
                                modifier = Modifier.size(28.dp),
                                strokeWidth = 2.dp
                            )
                        }
                    }
                }

                // Permission
                if (!hasMusicPermission) {
                    item {
                        LocalMusicPermissionCard(
                            onClick = {
                                permissionLauncher.launch(musicPermission)
                            }
                        )
                    }
                }

                // Empty result
                if (
                    uiState.artists.isEmpty() &&
                    uiState.musics.isEmpty() &&
                    uiState.localMusics.isEmpty() &&
                    !uiState.isLoading
                ) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 40.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = SearchSecondary,
                                modifier = Modifier.size(42.dp)
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "No results found",
                                color = SearchPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium
                            )

                            Text(
                                text = "Try searching for something else.",
                                color = SearchSecondary,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                if (uiState.errorMessage != null) {
                    item {
                        Text(
                            text = uiState.errorMessage.orEmpty(),
                            color = Color(0xFFE6A0A0),
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchSectionTitle(
    title: String
) {
    Text(
        text = title,
        color = SearchPrimary,
        fontSize = 17.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(
            top = 12.dp,
            bottom = 4.dp
        )
    )
}

@Composable
private fun SearchMusicItem(
    title: String,
    artist: String,
    imageUrl: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = imageUrl,
            contentDescription = title,
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(SearchSurface)
        )

        Spacer(modifier = Modifier.width(14.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                color = SearchPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = artist,
                color = SearchSecondary,
                fontSize = 12.sp,
                maxLines = 1
            )
        }

        Icon(
            imageVector = Icons.Default.MusicNote,
            contentDescription = null,
            tint = SearchAccent,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun LocalMusicPermissionCard(
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SearchSurface)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.MusicNote,
            contentDescription = null,
            tint = SearchAccent,
            modifier = Modifier.size(26.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = "Search offline music",
                color = SearchPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Allow access to find music on your device.",
                color = SearchSecondary,
                fontSize = 12.sp
            )
        }
    }
}
