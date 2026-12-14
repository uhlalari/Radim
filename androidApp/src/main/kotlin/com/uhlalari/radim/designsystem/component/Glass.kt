package com.uhlalari.radim.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.blur.materials.HazeMaterials

/** Estado do desfoque de fundo: as telas são a fonte, os elementos flutuantes desfocam o que passa atrás. */
val LocalRadimHaze = staticCompositionLocalOf<HazeState?> { null }

/**
 * Superfície translúcida com borda luminosa: o "vidro" do Radim.
 * Com [floating], vira vidro fosco de verdade: desfoca o conteúdo que passa por baixo.
 */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.large,
    onClick: (() -> Unit)? = null,
    floating: Boolean = false,
    content: @Composable () -> Unit,
) {
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val haze = if (floating) LocalRadimHaze.current else null
    val alpha = when {
        // Com desfoque atrás, dá para ser bem mais transparente sem perder a leitura.
        haze != null -> if (isLight) 0.55f else 0.5f
        floating -> if (isLight) 0.95f else 1f
        isLight -> 0.5f
        else -> 0.38f
    }
    val container = MaterialTheme.colorScheme.surface.copy(alpha = alpha)
    val border = BorderStroke(
        width = 1.dp,
        brush = Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = if (isLight) 0.9f else 0.22f),
                Color.White.copy(alpha = if (isLight) 0.3f else 0.05f),
            ),
        ),
    )
    val shadow = if (floating) 12.dp else 0.dp
    val contentColor = MaterialTheme.colorScheme.onSurface
    val surfaceModifier = if (haze != null) {
        modifier.clip(shape).hazeBlur(input = HazeInput.Backdrop(haze), style = HazeMaterials.thin())
    } else {
        modifier
    }
    if (onClick != null) {
        Surface(onClick = onClick, modifier = surfaceModifier, shape = shape, color = container, border = border, shadowElevation = shadow, contentColor = contentColor, content = content)
    } else {
        Surface(modifier = surfaceModifier, shape = shape, color = container, border = border, shadowElevation = shadow, contentColor = contentColor, content = content)
    }
}

/** Fundo com "bolhas" suaves de rosa, lilás e pêssego. */
@Composable
fun RadimBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(colors.background)
                fun blob(color: Color, x: Float, y: Float, radius: Float) = drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(color.copy(alpha = 0.55f), Color.Transparent),
                        center = Offset(size.width * x, size.height * y),
                        radius = size.minDimension * radius,
                    ),
                    radius = size.minDimension * radius,
                    center = Offset(size.width * x, size.height * y),
                )
                blob(colors.primaryContainer, 0.05f, 0.08f, 0.85f)
                blob(colors.secondaryContainer, 1.0f, 0.35f, 0.8f)
                blob(colors.tertiaryContainer, 0.15f, 0.85f, 0.75f)
            },
        content = content,
    )
}
