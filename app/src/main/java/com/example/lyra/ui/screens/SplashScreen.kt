package com.example.lyra.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.lyra.ui.screens.auth.AuthViewModel
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds


@Composable
fun SplashScreen(
    onSplashFinished: (Boolean) -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    var displayedText by remember {
        mutableStateOf("")
    }

    LaunchedEffect(Unit) {
        val text = "Lyra"

        text.forEachIndexed { index, _ ->
            displayedText = text.substring(0, index + 1)
            delay(230L.milliseconds)
        }

        delay(1780L.milliseconds)

        onSplashFinished(viewModel.isUserLoggedIn())
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF171321),
                        Color(0xFF130D1B),
                        Color(0xFF09070D)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {

        // Main content
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            // App name with typing animation
            Text(
                text = displayedText,
                fontSize = 68.sp,
                fontFamily = FontFamily.Cursive,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFF0EAF5),
                style = TextStyle(
                    shadow = Shadow(
                        color = Color(0xFFB99ACD),
                        offset = Offset.Zero,
                        blurRadius = 22f
                    )
                )
            )

            Spacer(modifier = Modifier.height(14.dp))

            // App tagline
            Text(
                text = "Feel Every Beat",
                fontSize = 14.sp,
                letterSpacing = 3.sp,
                fontWeight = FontWeight.Light,
                color = Color(0xFFD4C5DF)
            )
        }
    }
}
