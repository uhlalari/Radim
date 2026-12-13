package com.uhlalari.radim.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

internal val RadimShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

/**
 * Tema do Radim sobre o Material 3 Expressive.
 * Regra de design: feminino sem ser infantil, fofo sem ser poluído, tecnológico sem ser frio.
 */
@Composable
fun RadimTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialExpressiveTheme(
        colorScheme = if (darkTheme) RadimDarkColors else RadimLightColors,
        typography = RadimTypography,
        shapes = RadimShapes,
        motionScheme = MotionScheme.expressive(),
        content = content,
    )
}
