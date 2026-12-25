package com.example.lyra.ui.screens.home

import android.annotation.SuppressLint
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.lyra.PlaylistCover
import com.example.lyra.R
import com.example.lyra.domain.toProfileImageUrl
import com.example.lyra.ui.screens.artist.ArtistViewModel
import com.example.lyra.ui.screens.player.PlayerViewModel
import com.example.lyra.ui.screens.playlist.PlaylistViewModel
import com.google.firebase.auth.FirebaseAuth
import java.time.LocalTime
@SuppressLint("DiscouragedApi")
@Composable
fun HomeScreen(
    onMusicClick: (String) -> Unit,
    onArtistClick: (String) -> Unit,
    onSeeAllArtistsClick: () -> Unit,
    onSeeAllRecentlyPlayedClick: () -> Unit,
    onPlaylistClick: (Int) -> Unit,
    onProfileClick: () -> Unit = {},
    onSearchClick: () -> Unit = {},
    artistViewModel: ArtistViewModel = hiltViewModel(),
    playerViewModel: PlayerViewModel = hiltViewModel(),
    profileViewModel: HomeProfileViewModel = hiltViewModel()
) {
    val uiState by artistViewModel.uiState.collectAsStateWithLifecycle()
    val playerUiState by playerViewModel.uiState.collectAsStateWithLifecycle()
    val recentlyPlayedPlaylists by playerViewModel.recentlyPlayedPlaylists.collectAsStateWithLifecycle()

    val playlistViewModel: PlaylistViewModel = hiltViewModel()

    val context = LocalContext.current
    val resources = LocalResources.current

    val profile by profileViewModel.profile.collectAsStateWithLifecycle()

    val currentUser = remember {
        FirebaseAuth.getInstance().currentUser
    }

    val userName = profile?.fullName
        ?.takeIf { it.isNotBlank() }
        ?: currentUser?.displayName
            ?.takeIf { it.isNotBlank() }
        ?: "User"

    val profileImageUrl = profile?.photoUrl
        ?.takeIf { it.isNotBlank() }

    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner, profileViewModel) {

        val observer = LifecycleEventObserver { _, event ->

            if (event == Lifecycle.Event.ON_RESUME) {
                profileViewModel.loadProfile()
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val greeting = when (LocalTime.now().hour) {
        in 5..11 -> "Good Morning,"
        in 12..16 -> "Good Afternoon,"
        in 17..20 -> "Good Evening,"
        else -> "Good Night,"
    }

    Box(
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
    ) {

        // Dark Lavender Ambient Bubbles

        Box(
            modifier = Modifier
                .offset(x = (-100).dp, y = 80.dp)
                .size(250.dp)
                .blur(75.dp)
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
                .align(Alignment.TopEnd)
                .offset(x = 100.dp, y = 300.dp)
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
                .offset(x = (-110).dp, y = 80.dp)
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
                .verticalScroll(rememberScrollState())
                .padding(bottom = 210.dp)
        ) {

            // Home Header

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 28.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                // Profile Avatar

                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF493451))
                        .border(
                            width = 1.dp,
                            color = Color(0x558F75A8),
                            shape = CircleShape
                        )
                        .clickable {
                            onProfileClick()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = userName.firstOrNull()?.uppercase() ?: "U",
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color(0xFFF0EAF4)
                    )

                    if (!profileImageUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = profileImageUrl.toProfileImageUrl(),
                            contentDescription = "Profile",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                            onError = {},
                            onSuccess = {}
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))

                // Greeting and UserName

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = greeting,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color(0xFFAAA0B2)
                    )

                    Spacer(modifier = Modifier.height(3.dp))

                    Text(
                        text = userName,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFE8E0ED),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Glassmorphism Search Button

                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.07f))
                        .border(
                            width = 1.dp,
                            color = Color.White.copy(alpha = 0.13f),
                            shape = CircleShape
                        )
                        .clickable {
                            onSearchClick()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = Color(0xFFE8E0ED),
                        modifier = Modifier.size(23.dp)
                    )
                }
            }

            // Artists Header

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Artists",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color(0xFFE8E0ED)
                )

                Spacer(modifier = Modifier.weight(1f))

                TextButton(
                    onClick = { onSeeAllArtistsClick() },
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        text = "See All",
                        color = Color(0xFFE8E0ED),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal
                    )
                }
            }

            // Artists List

            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                items(uiState.artists) { artist ->

                    val imageResId = remember(artist.imageName) {
                        resources.getIdentifier(
                            artist.imageName,
                            "drawable",
                            context.packageName
                        )
                    }

                    Column(
                        modifier = Modifier.clickable {
                            onArtistClick(artist.id)
                        },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        if (imageResId != 0) {
                            Image(
                                painter = painterResource(id = imageResId),
                                contentDescription = artist.name,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .border(
                                        width = 1.dp,
                                        color = Color(0x558F75A8),
                                        shape = CircleShape
                                    ),
                                contentScale = ContentScale.Crop
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = artist.name,
                            color = Color(0xFFE0D9E6),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Normal
                        )
                    }
                }
            }

            // Recently Played Header

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recently Played",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color(0xFFE8E0ED)
                )

                Spacer(modifier = Modifier.weight(1f))

                TextButton(
                    onClick = { onSeeAllRecentlyPlayedClick() },
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        text = "See All",
                        color = Color(0xFFE8E0ED),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal
                    )
                }
            }

            // Recently Played Playlists

            if (recentlyPlayedPlaylists.isNotEmpty()) {

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(
                        items = recentlyPlayedPlaylists,
                        key = { "playlist_${it.playlistId}" }
                    ) { playlist ->

                        val playlistMusics by remember(playlist.playlistId) {
                            playlistViewModel.getPlaylistMusic(playlist.playlistId)
                        }.collectAsStateWithLifecycle(
                            initialValue = emptyList()
                        )

                        Column(
                            modifier = Modifier
                                .width(104.dp)
                                .clickable {
                                    onPlaylistClick(playlist.playlistId)
                                },
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            PlaylistCover(
                                imageUri = playlist.imageUri,
                                musics = playlistMusics,
                                modifier = Modifier
                                    .size(104.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )

                            Spacer(modifier = Modifier.height(7.dp))

                            Text(
                                text = playlist.name,
                                color = Color(0xFFE0D9E6),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }

            // Recently Played Music List

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                playerUiState.recentlyPlayedMusics.forEach { music ->

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(68.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                color = Color.Transparent,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .border(
                                width = 1.dp,
                                color = Color.White.copy(alpha = 0.06f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable {
                                onMusicClick(music.id)
                            }
                            .padding(
                                horizontal = 10.dp,
                                vertical = 5.dp
                            ),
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
                                .size(58.dp)
                                .clip(RoundedCornerShape(10.dp)),
                            contentScale = ContentScale.Crop
                        )

                        Column(
                            modifier = Modifier
                                .padding(start = 10.dp)
                                .weight(1f),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = music.title,
                                color = Color(0xFFE8E0ED),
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
                    }
                }
            }
        }
    }
}
