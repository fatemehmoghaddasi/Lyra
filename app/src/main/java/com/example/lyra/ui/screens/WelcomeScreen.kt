package com.example.lyra.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lyra.R


@Composable
fun WelcomeScreen(
    onGetStartedClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF09070D))
    ) {

        // Dark purple background
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF171321),
                            Color(0xFF100B16),
                            Color(0xFF09070D)
                        )
                    )
                )
        )

        // Girl image with a real transparency fade at the bottom
        Image(
            painter = painterResource(id = R.drawable.welcome),
            contentDescription = "Lyra welcome girl",
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.82f)
                .align(Alignment.TopCenter)
                .graphicsLayer {
                    compositingStrategy = CompositingStrategy.Offscreen
                }
                .drawWithCache {
                    val fadeMask = Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color.White,
                            0.48f to Color.White,
                            0.65f to Color(0xCCFFFFFF),
                            0.82f to Color(0x55FFFFFF),
                            1.0f to Color.Transparent
                        )
                    )

                    onDrawWithContent {
                        drawContent()
                        drawRect(
                            brush = fadeMask,
                            blendMode = BlendMode.DstIn
                        )
                    }
                },
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter
        )

        // Soft purple-dark overlay for a seamless blend
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color(0x22171020),
                            0.38f to Color.Transparent,
                            0.55f to Color(0x22130D1B),
                            0.72f to Color(0xAA09070D),
                            1.0f to Color(0xFF09070D)
                        )
                    )
                )
        )

        // Bottom content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp)
        ) {

            Spacer(modifier = Modifier.weight(1f))


            Text(
                text = "Feel Every Beat",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFF0EAF5)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Your music, your mood, your moment.",
                fontSize = 13.sp,
                color = Color(0xFFAAA0B2)
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Rounded Get Started button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(62.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF29242F))
                    .border(
                        width = 1.dp,
                        color = Color(0x44D4C5DF),
                        shape = CircleShape
                    )
                    .clickable {
                        onGetStartedClick()
                    },
                contentAlignment = Alignment.Center
            ) {

                // Purple circular arrow
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 7.dp)
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFFC69AF5),
                                    Color(0xFF8064B5)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Get started",
                        tint = Color.White,
                        modifier = Modifier.size(23.dp)
                    )
                }

                Text(
                    text = "Get Started",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFF0EAF5)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

