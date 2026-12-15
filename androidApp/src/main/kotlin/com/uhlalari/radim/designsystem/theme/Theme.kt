package com.uhlalari.radim.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
    val colors = if (darkTheme) RadimDarkColors else RadimLightColors
    val reducedMotion = rememberReducedMotion()
    MaterialExpressiveTheme(
        colorScheme = colors,
        typography = RadimTypography,
        shapes = RadimShapes,
        // Com "remover animações" ligado, nada de molas que passam do ponto.
        motionScheme = if (reducedMotion) MotionScheme.standard() else MotionScheme.expressive(),
    ) {
        // As telas desenham direto sobre o fundo (sem Surface), então a cor padrão do texto
        // precisa vir do tema; sem isso ela fica preta e some no modo escuro.
        CompositionLocalProvider(
            LocalContentColor provides colors.onBackground,
            LocalReducedMotion provides reducedMotion,
            content = content,
        )
    }
}
