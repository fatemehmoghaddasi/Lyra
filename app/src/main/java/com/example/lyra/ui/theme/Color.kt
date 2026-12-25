package com.example.lyra.ui.theme

import androidx.compose.ui.graphics.Color


object LyraAccountColors {

    val Purple = Color(0xFFB36ACB)
    val Text = Color(0xFFF0EDF3)
    val Secondary = Color(0xFFAAA2B0)
    val Card = Color(0xFF29202F).copy(alpha = 0.72f)

    val ProfileBackgrounds = listOf(
        Color(0xFF493451),
        Color(0xFF59406D),
        Color(0xFF704B78),
        Color(0xFF493D65),
        Color(0xFF68417D),
        Color(0xFF78518A),
        Color(0xFF583A70),
        Color(0xFF382746),

        // Lavender
        Color(0xFF665477),
        Color(0xFF79638C),
        Color(0xFF51466B),
        Color(0xFF8A6A91),

        // Blue
        Color(0xFF394D63),
        Color(0xFF344C68),
        Color(0xFF405B75),
        Color(0xFF35445E),

        // Burgundy & Rose
        Color(0xFF633F57),
        Color(0xFF704252),
        Color(0xFF754B63),
        Color(0xFF593747),

        // Teal & Green
        Color(0xFF385B59),
        Color(0xFF3D625E),
        Color(0xFF40594C),

        // Dark Neutral
        Color(0xFF49434F),
        Color(0xFF514653),
        Color(0xFF484052)
    )
    fun getProfileBackground(userId: String?): Color {
        if (userId.isNullOrBlank()) {
            return ProfileBackgrounds.first()
        }

        val index = (userId.hashCode() and Int.MAX_VALUE) %
                ProfileBackgrounds.size

        return ProfileBackgrounds[index]
    }
    val SearchBackground = Color(0xFF09070D)
    val SearchSurface = Color(0xFF292929)
    val SearchPrimary = Color(0xFFF0EDF3)
    val SearchSecondary = Color(0xFFAAA0B2)
    val SearchAccent = Color(0xFFB36ACB)
}

val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)
