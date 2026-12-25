package com.example.lyra.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.PlaylistPlay
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AboutLyraScreen(
    onBackClick: () -> Unit
) {
    val context = LocalContext.current

    // Get app version from Gradle
    val appVersion = remember {
        runCatching {
            context.packageManager
                .getPackageInfo(context.packageName, 0)
                .versionName
        }.getOrNull() ?: "Unknown"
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
                text = "About Lyra",
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Light
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // About Section

        Text(
            text = "About Lyra",
            color = Color(0xFFB36ACB),
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Lyra is a music player designed to make your listening experience simple, personal, and enjoyable.\n\nKeep your favorite music close, create playlists for every mood, and enjoy every moment with the songs you love.",
            color = Color(0xFFD0CAD5),
            fontSize = 14.sp,
            lineHeight = 23.sp,
            fontWeight = FontWeight.Light
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Features Section

        Text(
            text = "Made for your music",
            color = Color(0xFFB36ACB),
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color.White.copy(alpha = 0.055f))
                .border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = 0.09f),
                    shape = RoundedCornerShape(18.dp)
                )
                .padding(horizontal = 15.dp, vertical = 5.dp)
        ) {

            AboutFeatureRow(
                icon = Icons.Rounded.LibraryMusic,
                title = "Your Music Library",
                description = "Keep your music organized in one place."
            )

            AboutFeatureDivider()

            AboutFeatureRow(
                icon = Icons.Rounded.PlaylistPlay,
                title = "Personal Playlists",
                description = "Create playlists for every mood."
            )

            AboutFeatureDivider()

            AboutFeatureRow(
                icon = Icons.Rounded.FavoriteBorder,
                title = "Your Favorites",
                description = "Keep the songs you love close."
            )

            AboutFeatureDivider()

            AboutFeatureRow(
                icon = Icons.Rounded.History,
                title = "Recently Played",
                description = "Find your recently played music."
            )
        }

        Spacer(modifier = Modifier.height(36.dp))

        // Footer

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Made with love for music.",
                color = Color(0xFFAAA0B2),
                fontSize = 12.sp,
                fontWeight = FontWeight.Light
            )

            Spacer(modifier = Modifier.height(7.dp))

            Text(
                text = "LYRA",
                color = Color(0xFF746B7B),
                fontSize = 11.sp,
                letterSpacing = 3.sp,
                fontWeight = FontWeight.Light
            )

            Spacer(modifier = Modifier.height(7.dp))

            Text(
                text = "Version $appVersion",
                color = Color(0xFF746B7B),
                fontSize = 10.sp,
                fontWeight = FontWeight.Light
            )
        }
    }
}


// About Feature Row

@Composable
private fun AboutFeatureRow(
    icon: ImageVector,
    title: String,
    description: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFB36ACB).copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0xFFC8A3DB),
                modifier = Modifier.size(21.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                color = Color(0xFFF0EDF3),
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal
            )

            Text(
                text = description,
                color = Color(0xFFAAA0B2),
                fontSize = 12.sp,
                fontWeight = FontWeight.Light,
                lineHeight = 18.sp
            )
        }
    }
}


// About Feature Divider

@Composable
private fun AboutFeatureDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = 54.dp),
        thickness = 0.6.dp,
        color = Color.White.copy(alpha = 0.07f)
    )
}