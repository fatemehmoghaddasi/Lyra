package com.example.lyra.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

private val LightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40

)
private val LyraTypography = Typography(
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Cursive
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.Cursive
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.Cursive
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Cursive
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Cursive
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.Cursive
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Cursive
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Cursive
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Cursive
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.Cursive
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Cursive
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Cursive
    )
)

@Composable
fun LyraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = LyraTypography,
        content = content
    )
}
