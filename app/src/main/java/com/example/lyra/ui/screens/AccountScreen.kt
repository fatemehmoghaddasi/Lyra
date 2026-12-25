package com.example.lyra.ui.screens


import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.lyra.domain.toProfileImageUrl
import com.example.lyra.ui.screens.editprofile.EditProfileViewModel
import com.example.lyra.ui.theme.LyraAccountColors
import com.google.firebase.auth.FirebaseAuth

@Composable
fun AccountScreen(
    onBackClick: () -> Unit,
    onEditProfileClick: () -> Unit,
    onAboutLyraClick: () -> Unit,
    onLogoutClick: () -> Unit,
    viewModel: EditProfileViewModel = hiltViewModel()
) {
    val currentUser = FirebaseAuth.getInstance().currentUser
    val profileRepository = viewModel.profileRepository

    val profile by profileRepository.profile.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        try {
            profileRepository.getProfile()
        } catch (e: Exception) {
            // Keep Firebase Authentication fallback values.
        }
    }

    val userName = profile?.fullName
        ?.takeIf { it.isNotBlank() }
        ?: currentUser?.displayName
            ?.takeIf { it.isNotBlank() }
        ?: "User"

    val profileImage = profile?.photoUrl
        ?.takeIf { it.isNotBlank() }
        ?: currentUser?.photoUrl?.toString()

    val randomColor = remember(currentUser?.uid) {
        LyraAccountColors.getProfileBackground(currentUser?.uid)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to randomColor,
                        0.25f to randomColor.copy(alpha = 0.85f),
                        0.48f to Color.Black,
                        1f to Color.Black
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {

            // Top Profile Section
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {

                    // Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 8.dp, end = 22.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(
                                    Color.White.copy(alpha = 0.06f)
                                )
                                .border(
                                    width = 1.dp,
                                    color = Color.White.copy(alpha = 0.12f),
                                    shape = CircleShape
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Default.ChevronLeft,
                                contentDescription = "Back",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Text(
                            text = "Account",
                            color = Color.White,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Light
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // User Information
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        // Profile Image
                        Box(
                            modifier = Modifier
                                .size(112.dp)
                                .clip(CircleShape)
                                .background(randomColor)
                                .border(
                                    width = 2.dp,
                                    color = Color.White.copy(alpha = 0.18f),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = userName.firstOrNull()?.uppercase() ?: "U",
                                color = Color.White,
                                fontSize = 42.sp,
                                fontWeight = FontWeight.Light
                            )

                            if (!profileImage.isNullOrBlank()) {
                                AsyncImage(
                                    model = profileImage.toProfileImageUrl(),
                                    contentDescription = "Profile Image",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = userName,
                            color = Color.White,
                            fontSize = 25.sp,
                            fontWeight = FontWeight.Light
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = currentUser?.email.orEmpty(),
                            color = Color.White.copy(alpha = 0.75f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Light
                        )
                    }
                }
            }

            // Black Section
            Spacer(modifier = Modifier.height(38.dp))

            AccountOption(
                icon = Icons.Default.Person,
                title = "Edit Profile",
                subtitle = "Manage your personal information",
                iconTint = randomColor,
                onClick = onEditProfileClick
            )
        }
    }
}

@Composable
private fun AccountOption(
    icon: ImageVector,
    title: String,
    subtitle: String,
    iconTint: Color = LyraAccountColors.Purple,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 22.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White.copy(alpha = 0.07f))
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.12f),
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 17.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(iconTint.copy(alpha = 0.13f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                color = LyraAccountColors.Text,
                fontSize = 15.sp,
                fontWeight = FontWeight.Light
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = subtitle,
                color = LyraAccountColors.Secondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Light
            )
        }

        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = LyraAccountColors.Secondary,
            modifier = Modifier.size(22.dp)
        )
    }
}