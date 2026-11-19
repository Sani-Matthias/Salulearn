package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Base SaluLearn Brand Tokens
val CoralPrimary = Color(0xFFFF4B4B)
val CoralPrimaryDark = Color(0xFFCC3333)
val CoralPrimaryLight = Color(0xFFFF7070)
val CoralPrimaryShadow = Color(0xFF990000)

val SuccessGreen = Color(0xFF58CC02)
val SuccessGreenDark = Color(0xFF46A302)
val SuccessGreenShadow = Color(0xFF2E6E00)
val SuccessGreenTint = Color(0xFFEAFFC4)

val InfoBlue = Color(0xFF1CB0F6)
val InfoBlueDark = Color(0xFF0090D4)
val InfoBlueTint = Color(0xFFE5F7FE)

val WarningYellow = Color(0xFFFFC800)
val WarningYellowDark = Color(0xFFCC9F00)
val WarningYellowTint = Color(0xFFFFF8D9)

val GoldColor = Color(0xFFFFD700)
val GoldDark = Color(0xFFCCA300)

val SurfaceCard = Color(0xFFF7F7F7)
val SurfaceCardDark = Color(0xFFEBEBEB)
val BorderGray = Color(0xFFE5E5E5)
val TextPrimary = Color(0xFF3C3C3C)
val TextMuted = Color(0xFF8A8A8A)
val White = Color(0xFFFFFFFF)
val ErrorTint = Color(0xFFFFE5E5)

data class SaluPalette(
    val primary: Color = CoralPrimary,
    val primaryDark: Color = CoralPrimaryDark,
    val primaryLight: Color = CoralPrimaryLight,
    val primaryShadow: Color = CoralPrimaryShadow,
    val info: Color = InfoBlue,
    val infoDark: Color = InfoBlueDark,
    val success: Color = SuccessGreen,
    val successDark: Color = SuccessGreenDark,
    val successShadow: Color = SuccessGreenShadow,
    val warning: Color = WarningYellow,
    val warningDark: Color = WarningYellowDark,
    val gold: Color = GoldColor,
    val goldDark: Color = GoldDark,
    val surface: Color = SurfaceCard,
    val surfaceDark: Color = SurfaceCardDark,
    val border: Color = BorderGray,
    val text: Color = TextPrimary,
    val textMuted: Color = TextMuted,
    val background: Color = White
)

fun paletteForTheme(themeId: String?): SaluPalette = when (themeId) {
    "theme_forest" -> SaluPalette(
        primary = Color(0xFF2E8B3D),
        primaryDark = Color(0xFF1F6B2C),
        primaryLight = Color(0xFF58B968),
        primaryShadow = Color(0xFF164A1D),
        info = Color(0xFF3AA65A),
        infoDark = Color(0xFF2A8646)
    )
    "theme_ocean" -> SaluPalette(
        primary = Color(0xFF1C7FB0),
        primaryDark = Color(0xFF145E85),
        primaryLight = Color(0xFF4FA9D6),
        primaryShadow = Color(0xFF0C405A),
        info = Color(0xFF1CB0F6),
        infoDark = Color(0xFF0090D4)
    )
    "theme_sunset" -> SaluPalette(
        primary = Color(0xFFFF7A45),
        primaryDark = Color(0xFFD9541F),
        primaryLight = Color(0xFFFFA377),
        primaryShadow = Color(0xFFA63C11),
        info = Color(0xFFFF4B8D),
        infoDark = Color(0xFFD62E6E)
    )
    else -> SaluPalette()
}
