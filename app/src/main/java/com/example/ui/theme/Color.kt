package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Brand & Architectural Persian Jewel Palette
val LapisNavy = Color(0xFF12223C)
val LapisSurface = Color(0xFF1A2F52)
val PersianTurquoise = Color(0xFF00B4D8)
val TurquoiseLight = Color(0xFF48CAE4)
val TurquoiseDeep = Color(0xFF0077B6)

val SaffronGold = Color(0xFFFFB703)
val SaffronSoft = Color(0xFFFFD166)
val CoralTerracotta = Color(0xFFFB5607)
val EmeraldCaspian = Color(0xFF06D6A0)
val PomegranateRuby = Color(0xFFE63946)

// Light Theme Surfaces
val WarmCreamBg = Color(0xFFFDFBF7)
val WarmCreamSurface = Color(0xFFFFFFFF)
val WarmCreamVariant = Color(0xFFF1ECE1)
val DeepInk = Color(0xFF162032)
val MutedInk = Color(0xFF5A6578)

// Dark Theme Surfaces
val MidnightBg = Color(0xFF0B1424)
val MidnightSurface = Color(0xFF14223B)
val MidnightVariant = Color(0xFF1E3254)
val CrispWhite = Color(0xFFF5F8FC)
val SoftSlate = Color(0xFFA9B7CC)

// 8 Distinct Glossy Block Colors (Fill + Highlight + Shadow)
data class BlockPaletteItem(
    val fill: Color,
    val lightEdge: Color,
    val darkEdge: Color,
)

val BlockColors: List<BlockPaletteItem> = listOf(
    BlockPaletteItem(Color(0xFF00B4D8), Color(0xFF72EFDD), Color(0xFF0077B6)), // 0: Turquoise
    BlockPaletteItem(Color(0xFFFFB703), Color(0xFFFFE169), Color(0xFFD97706)), // 1: Saffron
    BlockPaletteItem(Color(0xFFFB5607), Color(0xFFFF9E64), Color(0xFFC2410C)), // 2: Coral
    BlockPaletteItem(Color(0xFF06D6A0), Color(0xFF6EE7B7), Color(0xFF059669)), // 3: Emerald
    BlockPaletteItem(Color(0xFF8338EC), Color(0xFFB794F4), Color(0xFF5B21B6)), // 4: Amethyst
    BlockPaletteItem(Color(0xFFE63946), Color(0xFFFF758F), Color(0xFFA4161A)), // 5: Ruby
    BlockPaletteItem(Color(0xFF3A86FF), Color(0xFF8ECAE6), Color(0xFF1D4ED8)), // 6: Cobalt
    BlockPaletteItem(Color(0xFFEC4899), Color(0xFFF9A8D4), Color(0xFFBE185D)), // 7: Rose
)
