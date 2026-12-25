package com.example.lyra.ui.screens.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lyra.R

@Composable
fun AuthChoiceScreen(
    onSignInClick: () -> Unit,
    onSignUpClick: () -> Unit,
    onGuestClick: () -> Unit
) {
    BoxWithConstraints(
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

        val imageSize = maxWidth * 0.76f
        val imageX = -(maxWidth * 0.10f)
        val imageTop = maxHeight * 0.045f
        val textTop = maxHeight * 0.60f

        // Soft glow around the artwork

        Box(
            modifier = Modifier
                .offset(
                    x = imageX - 45.dp,
                    y = imageTop - 25.dp
                )
                .size(imageSize + 90.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0x339661B4),
                            Color(0x22B99ACD),
                            Color(0x102F1B40),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
        )


        // Artist image

// Artist image with soft feathered edges
        Image(
            painter = painterResource(
                id = R.drawable.auth_artist
            ),
            contentDescription = "Lyra artist",
            modifier = Modifier
                .offset(
                    x = imageX,
                    y = imageTop
                )
                .size(imageSize * 1.15f)
                .graphicsLayer {
                    compositingStrategy = CompositingStrategy.Offscreen
                }
                .drawWithContent {
                    drawContent()

                    drawRect(
                        brush = Brush.radialGradient(
                            colorStops = arrayOf(
                                0.0f to Color.White,
                                0.65f to Color.White,
                                0.82f to Color.White.copy(alpha = 0.85f),
                                0.92f to Color.White.copy(alpha = 0.35f),
                                1.0f to Color.Transparent
                            ),
                            radius = size.minDimension / 2
                        ),
                        blendMode = BlendMode.DstIn
                    )
                },
            contentScale = ContentScale.Crop
        )


        // Description and authentication options
        Column(
            modifier = Modifier
                .offset(
                    x = maxWidth * 0.07f,
                    y = textTop
                )
                .width(maxWidth * 0.88f),
            horizontalAlignment = Alignment.Start
        ) {

            Text(
                text = "Listen to the Music from\nYour Favorite Artists\nAround the Globe.",
                fontSize = 28.sp,
                fontWeight = FontWeight.Medium,
                lineHeight = 33.sp,
                color = Color(0xFFF0EDF3),
                textAlign = TextAlign.Start
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Sign In
            Box(
                modifier = Modifier
                    .width(132.dp)
                    .height(46.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFFB99ACD),
                                Color(0xFF9661B4)
                            )
                        )
                    )
                    .clickable(onClick = onSignInClick),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Sign In",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Create New Account
            Text(
                text = "Create New Account",
                fontSize = 15.sp,
                fontWeight = FontWeight.Light,
                color = Color(0xFFC8C3CE),
                modifier = Modifier.clickable(
                    onClick = onSignUpClick
                )
            )
        }

        // Continue as Guest
        Text(
            text = "Continue as Guest",
            fontSize = 15.sp,
            fontWeight = FontWeight.Normal,
            color = Color(0xFFC8C3CE),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .clickable(onClick = onGuestClick)
                .padding(bottom = 22.dp)
        )
    }
}
