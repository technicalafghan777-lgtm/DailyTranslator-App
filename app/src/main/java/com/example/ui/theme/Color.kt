package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Blue & Cyan Signature Palette
val DeepSapphire = Color(0xFF062A63)
val RoyalAzure = Color(0xFF0A58CA)
val BrightCobalt = Color(0xFF0D74FF)
val ElectricCyan = Color(0xFF00C2FF)
val SkyAqua = Color(0xFF38D6FF)
val IceCyan = Color(0xFFCCF4FF)
val MistBlue = Color(0xFFEAF3FF)
val OceanTeal = Color(0xFF0097B2)

// Light Neutrals
val LightBackground = Color(0xFFF3F8FF)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFE6F1FC)
val LightOutline = Color(0xFFC5DAF2)
val LightOutlineVariant = Color(0xFFDCEBFA)
val LightInk = Color(0xFF07224A)
val LightInkMuted = Color(0xFF4C678E)

// Dark Neutrals
val DarkBackground = Color(0xFF051121)
val DarkSurface = Color(0xFF0B1C34)
val DarkSurfaceHigh = Color(0xFF112847)
val DarkSurfaceVariant = Color(0xFF153054)
val DarkOutline = Color(0xFF234570)
val DarkOutlineVariant = Color(0xFF19365B)
val DarkInk = Color(0xFFF0F7FF)
val DarkInkMuted = Color(0xFF93B3DA)

// Semantic Accents
val SuccessMint = Color(0xFF00B884)
val SuccessMintContainerLight = Color(0xFFD9F7EE)
val SuccessMintContainerDark = Color(0xFF0B3A2D)
val WarningAmber = Color(0xFFF59E0B)
val ErrorCoral = Color(0xFFE53935)
val ErrorCoralDark = Color(0xFFFF6B6B)
val ProGold = Color(0xFFFFC107)
val ProCyanGlow = Color(0xFF45E3FF)

object BrandGradients {
    val heroHeader = Brush.linearGradient(
        colors = listOf(Color(0xFF063A8A), Color(0xFF0B69E8), Color(0xFF00B4E6))
    )
    val heroHeaderDark = Brush.linearGradient(
        colors = listOf(Color(0xFF041D48), Color(0xFF083F8C), Color(0xFF007EA7))
    )
    val primaryButton = Brush.horizontalGradient(
        colors = listOf(Color(0xFF0A66FF), Color(0xFF00C2FF))
    )
    val micOrbIdle = Brush.linearGradient(
        colors = listOf(Color(0xFF095AE0), Color(0xFF00C2FF))
    )
    val micOrbListening = Brush.linearGradient(
        colors = listOf(Color(0xFF00D4FF), Color(0xFF007BFF), Color(0xFF00E5FF))
    )
    val speakerABubble = Brush.linearGradient(
        colors = listOf(Color(0xFF0B63E5), Color(0xFF00A8E8))
    )
    val premiumCard = Brush.linearGradient(
        colors = listOf(Color(0xFF072B61), Color(0xFF0D59C9), Color(0xFF00A9D6))
    )
    val softCyanTintLight = Brush.verticalGradient(
        colors = listOf(Color(0xFFE3F4FF), Color(0xFFF7FBFF))
    )
    val softCyanTintDark = Brush.verticalGradient(
        colors = listOf(Color(0xFF0E294D), Color(0xFF091A31))
    )
}
