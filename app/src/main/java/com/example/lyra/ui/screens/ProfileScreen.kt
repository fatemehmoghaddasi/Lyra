package com.example.lyra.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.lyra.PlaylistCover
import com.example.lyra.ui.screens.editprofile.EditProfileViewModel
import com.example.lyra.ui.screens.playlist.PlaylistViewModel
import com.example.lyra.ui.theme.LyraAccountColors
import com.google.firebase.auth.FirebaseAuth

@Composable
fun ProfileScreen(
    onBackClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onPlaylistClick: (Int) -> Unit,
    viewModel: PlaylistViewModel = hiltViewModel(),
    profileViewModel: EditProfileViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val currentUser = FirebaseAuth.getInstance().currentUser

    val playlists by viewModel.playlists.collectAsStateWithLifecycle()

    val profileRepository = profileViewModel.profileRepository

    var userName by remember {
        mutableStateOf(
            currentUser?.displayName
                ?.takeIf { it.isNotBlank() } ?: "User"
        )
    }

    var profileImage by remember {
        mutableStateOf(
            currentUser?.photoUrl?.toString().orEmpty()
        )
    }

    LaunchedEffect(currentUser?.uid) {
        try {
            val profile = profileRepository.getProfile()

            if (profile != null) {
                userName = profile.fullName
                    .takeIf { it.isNotBlank() } ?: userName

                profileImage = profile.photoUrl
                    .takeIf { it.isNotBlank() } ?: profileImage
            }
        } catch (e: Exception) {
            // Keep Firebase Authentication fallback values.
        }
    }

    val randomColor = remember(currentUser?.uid) {
        LyraAccountColors.getProfileBackground(currentUser?.uid)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {

            // Profile Header

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                randomColor,
                                randomColor.copy(alpha = 0.85f),
                                Color.Black
                            )
                        )
                    )
            ) {

                // Settings Button

                IconButton(
                    onClick = onSettingsClick,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 32.dp, end = 16.dp)
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.25f))
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Settings",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }

                // Profile Information

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(
                            start = 24.dp,
                            end = 24.dp,
                            bottom = 28.dp
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    // User Avatar

                    Box(
                        modifier = Modifier
                            .size(112.dp)
                            .clip(CircleShape)
                            .background(randomColor)
                            .border(
                                2.dp,
                                Color.White.copy(alpha = 0.35f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (profileImage.isNotBlank()) {
                            AsyncImage(
                                model = profileImage,
                                contentDescription = "Profile Picture",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Text(
                                text = userName.firstOrNull()?.uppercase() ?: "U",
                                color = Color.White,
                                fontSize = 46.sp,
                                fontWeight = FontWeight.Light
                            )
                        }
                    }

                    Text(
                        text = userName,
                        color = Color.White,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Light
                    )

                    Text(
                        text = "Lyra Member",
                        color = Color.White.copy(alpha = 0.65f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Light
                    )
                }
            }

            // Your Playlists

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        top = 36.dp,
                        bottom = 190.dp
                    )
            ) {

                Text(
                    text = "Your Playlists",
                    color = Color.White,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Light,
                    modifier = Modifier.padding(
                        start = 20.dp,
                        bottom = 18.dp
                    )
                )

                if (playlists.isEmpty()) {
                    Text(
                        text = "You haven't created any playlists yet.",
                        color = Color.White.copy(alpha = 0.55f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Light,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(
                            items = playlists,
                            key = { it.id }
                        ) { playlist ->

                            val playlistMusics by
                            viewModel.getPlaylistMusic(playlist.id)
                                .collectAsStateWithLifecycle(
                                    initialValue = emptyList()
                                )

                            Column(
                                modifier = Modifier
                                    .width(145.dp)
                                    .clickable {
                                        onPlaylistClick(playlist.id)
                                    }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(145.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                ) {
                                    PlaylistCover(
                                        imageUri = playlist.imageUri,
                                        musics = playlistMusics,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }

                                Text(
                                    text = playlist.name,
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Light,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 9.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
