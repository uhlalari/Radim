package com.uhlalari.radim.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp

/** Superfície translúcida com borda luminosa: o "vidro" do Radim. */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.large,
    onClick: (() -> Unit)? = null,
    floating: Boolean = false,
    content: @Composable () -> Unit,
) {
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    // Elementos flutuantes ficam sobre conteúdo rolando: mais opacos para não poluir a leitura.
    val alpha = when {
        floating && isLight -> 0.95f
        floating -> 1f
        isLight -> 0.62f
        else -> 0.48f
    }
    val container = MaterialTheme.colorScheme.surface.copy(alpha = alpha)
    val shadow = if (floating) 12.dp else 0.dp
    val contentColor = MaterialTheme.colorScheme.onSurface
    val border = BorderStroke(
        width = 1.dp,
        brush = Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = if (isLight) 0.9f else 0.22f),
                Color.White.copy(alpha = if (isLight) 0.3f else 0.05f),
            ),
        ),
    )
    if (onClick != null) {
        Surface(onClick = onClick, modifier = modifier, shape = shape, color = container, border = border, shadowElevation = shadow, contentColor = contentColor, content = content)
    } else {
        Surface(modifier = modifier, shape = shape, color = container, border = border, shadowElevation = shadow, contentColor = contentColor, content = content)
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
