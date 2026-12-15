package com.uhlalari.radim.designsystem.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Ícone desenhado à mão pelo app: o óculos Juliet, com lente espelhada furta-cor. */
const val JULIET_ICON = "juliet"

/** Ícones para escolher ao criar uma categoria, com o nome lido pelo leitor de tela. */
private val iconLabels = linkedMapOf(
    JULIET_ICON to "Óculos Juliet",
    "🎤" to "Microfone",
    "🤠" to "Chapéu de caubói",
    "🎸" to "Guitarra",
    "🥁" to "Tambor",
    "🎧" to "Fone de ouvido",
    "🌙" to "Lua",
    "💗" to "Coração",
    "✨" to "Brilhos",
    "🔥" to "Fogo",
    "🌴" to "Coqueiro",
    "🎻" to "Violino",
    "🎹" to "Teclado",
    "💃" to "Dançarina",
    "🌸" to "Flor",
    "☕" to "Café",
    "🏋️" to "Academia",
    "🚗" to "Carro",
    "🌧️" to "Chuva",
    "🦋" to "Borboleta",
)

val CategoryIconChoices: List<String> = iconLabels.keys.toList()

/** Nome do ícone para acessibilidade ("Óculos Juliet", "Microfone"…). */
fun categoryIconLabel(icon: String): String = iconLabels[icon] ?: "Ícone"

/** Sugestões prontas para a primeira categoria. */
val CategorySuggestions = listOf(
    "Funk" to JULIET_ICON,
    "Pop" to "🎤",
    "Sertanejo" to "🤠",
    "Rock" to "🎸",
    "Pagode" to "🥁",
    "Eletrônica" to "🎧",
    "Lo-fi" to "🌙",
    "Românticas" to "💗",
    "Treino" to "🏋️",
)

/**
 * Ícone de categoria. Por padrão é decorativo (o nome da categoria ao lado já diz tudo);
 * passe [contentDescription] quando o ícone estiver sozinho, como no seletor de ícones.
 */
@Composable
fun CategoryIcon(icon: String, modifier: Modifier = Modifier, size: Dp = 32.dp, contentDescription: String? = null) {
    val semantics = if (contentDescription != null) {
        Modifier.clearAndSetSemantics { this.contentDescription = contentDescription }
    } else {
        Modifier.clearAndSetSemantics { }
    }
    Box(modifier.size(size).then(semantics), contentAlignment = Alignment.Center) {
        if (icon == JULIET_ICON) {
            JulietGlasses(Modifier.size(size))
        } else {
            // Emojis são desenhados pela fonte do sistema: no Samsung saem no estilo dele.
            Text(icon, style = TextStyle(fontSize = (size.value * 0.78f).sp))
        }
    }
}

@Composable
private fun JulietGlasses(modifier: Modifier) {
    Canvas(modifier) {
        // Desenho em um quadro de 100 x 100; escala para o tamanho pedido.
        scale(size.width / 100f, size.height / 100f, pivot = Offset.Zero) { drawJuliet() }
    }
}

private val lensBrush = Brush.linearGradient(
    colors = listOf(Color(0xFFFF5FA2), Color(0xFFB36BFF), Color(0xFF4FD8FF), Color(0xFF7CFFB2), Color(0xFFFFB45C)),
    start = Offset(4f, 30f),
    end = Offset(96f, 70f),
)
// Armação metálica prateada, como a do Juliet de verdade: aparece no claro e no escuro.
private val frameBrush = Brush.linearGradient(
    colors = listOf(Color(0xFFF4F1F6), Color(0xFF9C95A6), Color(0xFFE8E4EE), Color(0xFF7D7688)),
    start = Offset(0f, 20f),
    end = Offset(100f, 70f),
)
private val frameShadow = Color(0x66000000)

private fun DrawScope.drawJuliet() {
    // Lente esquerda: formato envolvente, puxando para fora como no Juliet.
    val left = Path().apply {
        moveTo(6f, 40f)
        cubicTo(6f, 32f, 12f, 30f, 22f, 30f)
        lineTo(44f, 32f)
        cubicTo(48f, 32f, 49f, 36f, 48f, 41f)
        cubicTo(46f, 56f, 38f, 66f, 26f, 66f)
        cubicTo(13f, 66f, 6f, 54f, 6f, 40f)
        close()
    }
    val right = Path().apply {
        moveTo(94f, 40f)
        cubicTo(94f, 32f, 88f, 30f, 78f, 30f)
        lineTo(56f, 32f)
        cubicTo(52f, 32f, 51f, 36f, 52f, 41f)
        cubicTo(54f, 56f, 62f, 66f, 74f, 66f)
        cubicTo(87f, 66f, 94f, 54f, 94f, 40f)
        close()
    }
    drawPath(left, lensBrush)
    drawPath(right, lensBrush)
    drawPath(left, frameShadow, style = Stroke(width = 6f))
    drawPath(right, frameShadow, style = Stroke(width = 6f))
    drawPath(left, frameBrush, style = Stroke(width = 4f))
    drawPath(right, frameBrush, style = Stroke(width = 4f))

    // Ponte e haste superior, a "sobrancelha" metálica do Juliet.
    val brow = Path().apply {
        moveTo(3f, 36f)
        cubicTo(12f, 24f, 38f, 25f, 50f, 31f)
        cubicTo(62f, 25f, 88f, 24f, 97f, 36f)
    }
    drawPath(brow, frameShadow, style = Stroke(width = 8f, cap = StrokeCap.Round))
    drawPath(brow, frameBrush, style = Stroke(width = 6f, cap = StrokeCap.Round))

    // Brilhos: dão o ar espelhado das lentes.
    val shine = Color.White.copy(alpha = 0.75f)
    drawLine(shine, Offset(14f, 52f), Offset(24f, 38f), strokeWidth = 3.5f, cap = StrokeCap.Round)
    drawLine(shine, Offset(62f, 52f), Offset(72f, 38f), strokeWidth = 3.5f, cap = StrokeCap.Round)
    drawLine(shine.copy(alpha = 0.45f), Offset(22f, 56f), Offset(28f, 48f), strokeWidth = 2.5f, cap = StrokeCap.Round)
    drawLine(shine.copy(alpha = 0.45f), Offset(70f, 56f), Offset(76f, 48f), strokeWidth = 2.5f, cap = StrokeCap.Round)
}
