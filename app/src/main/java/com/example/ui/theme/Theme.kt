package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val BlockShahrDarkScheme = darkColorScheme(
    primary = PersianTurquoise,
    onPrimary = LapisNavy,
    primaryContainer = LapisSurface,
    onPrimaryContainer = TurquoiseLight,
    secondary = SaffronGold,
    onSecondary = LapisNavy,
    secondaryContainer = Color(0xFF3E2E08),
    onSecondaryContainer = SaffronSoft,
    tertiary = CoralTerracotta,
    onTertiary = Color.White,
    background = MidnightBg,
    onBackground = CrispWhite,
    surface = MidnightSurface,
    onSurface = CrispWhite,
    surfaceVariant = MidnightVariant,
    onSurfaceVariant = SoftSlate,
    error = PomegranateRuby,
    onError = Color.White,
    outline = Color(0xFF2D4670),
)

private val BlockShahrLightScheme = lightColorScheme(
    primary = TurquoiseDeep,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6F5FC),
    onPrimaryContainer = LapisNavy,
    secondary = SaffronGold,
    onSecondary = LapisNavy,
    secondaryContainer = Color(0xFFFFF1CC),
    onSecondaryContainer = Color(0xFF5C3D00),
    tertiary = CoralTerracotta,
    onTertiary = Color.White,
    background = WarmCreamBg,
    onBackground = DeepInk,
    surface = WarmCreamSurface,
    onSurface = DeepInk,
    surfaceVariant = WarmCreamVariant,
    onSurfaceVariant = MutedInk,
    error = PomegranateRuby,
    onError = Color.White,
    outline = Color(0xFFD6CFC0),
)

val BlockShahrShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun BlockShahrTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) BlockShahrDarkScheme else BlockShahrLightScheme

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = BlockShahrTypography,
            shapes = BlockShahrShapes,
            content = content,
        )
    }
}
