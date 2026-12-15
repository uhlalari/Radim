package com.uhlalari.radim.designsystem.component

import com.uhlalari.radim.domain.model.Track
import androidx.compose.foundation.background
import coil3.compose.AsyncImage
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.absoluteValue

private val gradients = listOf(
    listOf(Color(0xFFFFB3D1), Color(0xFFC9A7F5)),
    listOf(Color(0xFFFFC2A8), Color(0xFFF07BAE)),
    listOf(Color(0xFFB9A6F7), Color(0xFF7FC8F8)),
    listOf(Color(0xFFF9D0E3), Color(0xFFFF8F9E)),
    listOf(Color(0xFFD7B5FF), Color(0xFFFFA9C9)),
)

/** Par de cores do degradê de uma capa; também tinge o fundo da tela "Tocando agora". */
fun albumGradientColors(seed: String): List<Color> = gradients[seed.hashCode().absoluteValue % gradients.size]

/**
 * Semente do degradê de uma música sem capa. Usa álbum + título: muitas músicas baixadas vêm com
 * o álbum genérico da pasta ("Music", "Download"), e só o álbum deixaria todas da mesma cor.
 */
val Track.artSeed: String get() = "${album.orEmpty()}·$title"

/**
 * Capa do álbum. Sem imagem, mostra um degradê estável gerado a partir do nome.
 */
@Composable
fun AlbumArt(
    seed: String,
    modifier: Modifier = Modifier,
    artworkUrl: String? = null,
    size: Dp = 56.dp,
    shape: Shape = MaterialTheme.shapes.medium,
) {
    val colors = albumGradientColors(seed)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(Brush.linearGradient(colors)),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        listOf(Color.White.copy(alpha = 0.45f), Color.Transparent),
                    ),
                ),
        )
        Icon(
            imageVector = Icons.Rounded.MusicNote,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.9f),
            modifier = Modifier.size(size * 0.36f),
        )
        if (artworkUrl != null) {
            // Se a imagem não existir, o degradê de trás continua aparecendo.
            AsyncImage(
                model = artworkUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
