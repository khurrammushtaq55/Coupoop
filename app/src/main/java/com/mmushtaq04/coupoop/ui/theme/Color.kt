package com.mmushtaq04.coupoop.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Light Theme Tokens
val LightCoral = Color(0xFFFF6B4A)
val LightCoralDark = Color(0xFFB94A31)
val LightTeal = Color(0xFF2AB6A6)
val LightAmber = Color(0xFFFFC24B)
val LightCream = Color(0xFFFFF8F1)
val LightSurface = Color(0xFFFFFDFB)
val LightCharcoal = Color(0xFF2B2320)
val LightMuted = Color(0xFF8A7C74)
val LightLine = Color(0xFFF0E2D8)
val LightChipBg = Color(0xFFFFEDE6)
val Danger = Color(0xFFD64545)

// Dark Theme Tokens
val DarkCoral = Color(0xFFFF8A6E)
val DarkCoralDark = Color(0xFF5A1D0F)
val DarkTeal = Color(0xFF5FD9C9)
val DarkAmber = Color(0xFFFFC24B)
val DarkCream = Color(0xFF1B1514)
val DarkSurface = Color(0xFF261E1C)
val DarkCharcoal = Color(0xFFF0E4E0)
val DarkMuted = Color(0xFFB6A9A3)
val DarkLine = Color(0xFF3B2F2C)
val DarkChipBg = Color(0xFF3F2B24)

// Gradients
val CoralGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFFFF6B4A), Color(0xFFFF8E53))
)

val TealGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFF2AB6A6), Color(0xFF48D1CC))
)

val HeroStreakGradient = Brush.linearGradient(
    colors = listOf(Color(0xFFFF6B4A), Color(0xFFFF9E4A), Color(0xFFFFC24B))
)
