package com.uhlalari.radim.designsystem.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Paleta Radim: rosa, lilás e pêssego, com neutros quentes.
object RadimPalette {
    val Rose = Color(0xFFE0478F)
    /** Rosa mais fechado para texto e botões no modo claro: contraste mínimo de 4,5:1 até sobre o Blush. */
    val RoseInk = Color(0xFFB0266C)
    val RoseDeep = Color(0xFF7A2E5C)
    val Blush = Color(0xFFFFD6E7)
    val Lilac = Color(0xFF8E6FD1)
    val LilacMist = Color(0xFFE9DFFF)
    val Peach = Color(0xFFFF8F7A)
    val PeachMist = Color(0xFFFFE1DA)
    val Cream = Color(0xFFFFF7FA)
    val Plum = Color(0xFF2B1B2A)
    val PlumNight = Color(0xFF17101A)
}

internal val RadimLightColors = lightColorScheme(
    primary = RadimPalette.RoseInk,
    onPrimary = Color.White,
    primaryContainer = RadimPalette.Blush,
    onPrimaryContainer = RadimPalette.RoseDeep,
    secondary = RadimPalette.Lilac,
    onSecondary = Color.White,
    secondaryContainer = RadimPalette.LilacMist,
    onSecondaryContainer = Color(0xFF3A2470),
    tertiary = RadimPalette.Peach,
    onTertiary = Color.White,
    tertiaryContainer = RadimPalette.PeachMist,
    onTertiaryContainer = Color(0xFF6B2416),
    background = RadimPalette.Cream,
    onBackground = RadimPalette.Plum,
    surface = Color(0xFFFFFBFD),
    onSurface = RadimPalette.Plum,
    surfaceVariant = Color(0xFFF6E8EF),
    onSurfaceVariant = Color(0xFF6E5866),
    outline = Color(0xFFCDB4C2),
    outlineVariant = Color(0xFFEBD9E2),
)

internal val RadimDarkColors = darkColorScheme(
    primary = Color(0xFFFF9CC8),
    onPrimary = Color(0xFF5C1040),
    primaryContainer = Color(0xFF7A2E5C),
    onPrimaryContainer = RadimPalette.Blush,
    secondary = Color(0xFFCDB8FF),
    onSecondary = Color(0xFF34205F),
    secondaryContainer = Color(0xFF4B3680),
    onSecondaryContainer = RadimPalette.LilacMist,
    tertiary = Color(0xFFFFB4A5),
    onTertiary = Color(0xFF5E1B0E),
    tertiaryContainer = Color(0xFF7D3224),
    onTertiaryContainer = RadimPalette.PeachMist,
    background = RadimPalette.PlumNight,
    onBackground = Color(0xFFF5E6EE),
    surface = Color(0xFF1F1620),
    onSurface = Color(0xFFF5E6EE),
    surfaceVariant = Color(0xFF3A2C38),
    onSurfaceVariant = Color(0xFFD8C2CF),
    outline = Color(0xFF8A7383),
    outlineVariant = Color(0xFF4A3A47),
)
