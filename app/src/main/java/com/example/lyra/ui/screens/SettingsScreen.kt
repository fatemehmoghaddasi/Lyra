package com.example.lyra.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.lyra.ui.screens.editprofile.EditProfileViewModel
import com.google.firebase.auth.FirebaseAuth

@Composable
fun SettingsScreen(
    onBackClick: () -> Unit,
    onProfileClick: () -> Unit,
    onAccountClick: () -> Unit,
    onAboutLyraClick: () -> Unit,
    onLogoutClick: () -> Unit,
    viewModel: EditProfileViewModel = hiltViewModel()

) {
    val currentUser = FirebaseAuth.getInstance().currentUser

    val profileRepository = viewModel.profileRepository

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

    LaunchedEffect(Unit) {
        try {
            val profile = profileRepository.getProfile()

            if (profile != null) {
                userName = profile.fullName
                    .takeIf { it.isNotBlank() } ?: "User"

                profileImage = profile.photoUrl
            }
        } catch (e: Exception) {
            // Keep Firebase Authentication fallback values.
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {

        Spacer(modifier = Modifier.height(48.dp))

        // Header

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .offset(x = (-18).dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.06f))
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
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = "Settings",
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Light
            )
        }

        Spacer(modifier = Modifier.height(36.dp))

        // Profile Section

        Text(
            text = "Your Profile",
            color = Color(0xFFB36ACB),
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.07f))
                .border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(16.dp)
                )
                .clickable { onProfileClick() }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFB36ACB)),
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
                        text = userName.firstOrNull()
                            ?.uppercase() ?: "U",
                        color = Color.White,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Light
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = userName,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Normal
                )

                Text(
                    text = "View Profile",
                    color = Color(0xFFAAA3AE),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Light
                )
            }

            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = Color(0xFFAAA3AE),
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.height(34.dp))

        // General Section

        Text(
            text = "General",
            color = Color(0xFFB36ACB),
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(12.dp))

        SettingsItem(
            icon = Icons.Rounded.ManageAccounts,
            title = "Account",
            subtitle = "Manage your account information",
            onClick = onAccountClick
        )

        SettingsDivider()

        SettingsItem(
            icon = Icons.Rounded.Info,
            title = "About Lyra",
            subtitle = "Learn more about Lyra",
            onClick = onAboutLyraClick
        )

        Spacer(modifier = Modifier.height(30.dp))

        // Logout

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable { onLogoutClick() }
                .padding(vertical = 17.dp, horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.Logout,
                contentDescription = null,
                tint = Color(0xFFE18A9B),
                modifier = Modifier.size(23.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Text(
                text = "Log Out",
                color = Color(0xFFE18A9B),
                fontSize = 15.sp,
                fontWeight = FontWeight.Normal
            )

            Spacer(modifier = Modifier.weight(1f))

            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = Color(0xFF8A7F8F),
                modifier = Modifier.size(21.dp)
            )
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

// Settings Row

@Composable
private fun SettingsItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(vertical = 17.dp, horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color(0xFFD8C9DE),
            modifier = Modifier.size(23.dp)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                color = Color(0xFFF0EDF3),
                fontSize = 15.sp,
                fontWeight = FontWeight.Normal
            )

            Text(
                text = subtitle,
                color = Color(0xFF938A98),
                fontSize = 12.sp,
                fontWeight = FontWeight.Light
            )
        }

        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = Color(0xFF8A7F8F),
            modifier = Modifier.size(21.dp)
        )
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = 53.dp),
        thickness = 0.6.dp,
        color = Color.White.copy(alpha = 0.07f)
    )
}
