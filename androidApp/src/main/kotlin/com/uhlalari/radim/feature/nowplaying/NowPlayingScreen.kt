package com.uhlalari.radim.feature.nowplaying

import android.os.Build
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LibraryAdd
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.uhlalari.radim.core.common.formatDuration
import com.uhlalari.radim.designsystem.component.AlbumArt
import com.uhlalari.radim.designsystem.component.artSeed
import com.uhlalari.radim.designsystem.component.albumGradientColors
import com.uhlalari.radim.domain.model.PlayerState
import com.uhlalari.radim.domain.model.RepeatMode
import com.uhlalari.radim.presentation.player.NowPlayingExtras
import com.uhlalari.radim.presentation.player.PlayerAction

@Composable
fun NowPlayingScreen(
    state: PlayerState,
    extras: NowPlayingExtras,
    onAction: (PlayerAction) -> Unit,
    onClose: () -> Unit,
) {
    val track = state.current ?: return
    val seed = track.artSeed
    val (first, second) = albumGradientColors(seed)
    var showQueue by rememberSaveable { mutableStateOf(false) }
    var showAddTo by rememberSaveable { mutableStateOf(false) }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        // A própria capa, gigante e desfocada, vira o fundo: o efeito vidro da tela.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            BoxWithConstraints(Modifier.fillMaxSize().blur(90.dp).alpha(0.75f), contentAlignment = Alignment.Center) {
                AlbumArt(seed = seed, artworkUrl = track.artworkUrl, size = maxHeight, shape = RectangleShape)
            }
        }
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to first.copy(alpha = 0.35f),
                        0.5f to second.copy(alpha = 0.2f),
                        1f to MaterialTheme.colorScheme.background.copy(alpha = 0.85f),
                    ),
                ),
        )
        BoxWithConstraints(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp),
        ) {
            val topBar = @Composable {
                Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onClose) { Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Fechar") }
                    Text(
                        "Tocando agora",
                        style = MaterialTheme.typography.labelLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f).semantics { heading() },
                    )
                    IconButton(onClick = { showQueue = true }) {
                        Icon(Icons.AutoMirrored.Rounded.QueueMusic, contentDescription = "Fila")
                    }
                }
            }
            val art = @Composable { modifier: Modifier ->
                BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
                    val artSize = minOf(maxWidth, maxHeight) - 16.dp
                    AlbumArt(
                        seed = seed,
                        artworkUrl = track.artworkUrl,
                        size = artSize,
                        shape = MaterialTheme.shapes.extraLarge,
                        modifier = Modifier.shadow(24.dp, MaterialTheme.shapes.extraLarge, ambientColor = second, spotColor = first),
                    )
                }
            }
            val details = @Composable {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { showAddTo = true }) {
                        Icon(Icons.Rounded.LibraryAdd, contentDescription = "Adicionar a uma categoria ou playlist")
                    }
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            track.title,
                            style = MaterialTheme.typography.headlineMedium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            listOfNotNull(track.artist, track.album).joinToString(" · "),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    FavoriteButton(extras.isFavorite, onClick = { onAction(PlayerAction.ToggleFavorite) })
                }
                Spacer(Modifier.height(20.dp))
                SeekBar(state, onSeek = { onAction(PlayerAction.SeekTo(it)) })
                Controls(state, onAction, Modifier.padding(top = 8.dp, bottom = 24.dp))
            }

            if (maxWidth > maxHeight) {
                // Celular deitado ou tablet: capa de um lado, controles do outro.
                Row(horizontalArrangement = Arrangement.spacedBy(32.dp), verticalAlignment = Alignment.CenterVertically) {
                    art(Modifier.weight(1f).fillMaxHeight())
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        topBar()
                        details()
                    }
                }
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    topBar()
                    art(Modifier.weight(1f).fillMaxWidth())
                    Spacer(Modifier.height(24.dp))
                    details()
                }
            }
        }
    }

    if (showQueue) {
        QueueSheet(state = state, onAction = onAction, onDismiss = { showQueue = false })
    }
    if (showAddTo) {
        AddToCollectionSheet(
            trackId = track.id,
            categories = extras.categories,
            playlists = extras.playlists,
            onToggleCategory = { onAction(PlayerAction.ToggleCategory(it)) },
            onAddToPlaylist = { onAction(PlayerAction.AddToPlaylist(it)) },
            onCreatePlaylist = { onAction(PlayerAction.AddToNewPlaylist(it)) },
            onDismiss = { showAddTo = false },
        )
    }
}

/** Coração que dá um pulinho quando vira favorita. */
@Composable
private fun FavoriteButton(isFavorite: Boolean, onClick: () -> Unit) {
    val scale by animateFloatAsState(
        targetValue = if (isFavorite) 1.15f else 1f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "heart",
    )
    IconButton(onClick = onClick) {
        Icon(
            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
            contentDescription = if (isFavorite) "Tirar das favoritas" else "Favoritar",
            tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.scale(scale),
        )
    }
}

@Composable
private fun SeekBar(state: PlayerState, onSeek: (Long) -> Unit) {
    // Enquanto a pessoa arrasta, o slider segue o dedo e não a música.
    var dragging by remember { mutableStateOf<Float?>(null) }
    val fraction = dragging ?: state.progress
    Column(Modifier.fillMaxWidth()) {
        Slider(
            value = fraction,
            onValueChange = { dragging = it },
            onValueChangeFinished = {
                dragging?.let { onSeek((it * state.durationMs).toLong()) }
                dragging = null
            },
        )
        Row(Modifier.fillMaxWidth()) {
            Text(
                (fraction * state.durationMs).toLong().formatDuration(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            Text(
                state.durationMs.formatDuration(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun Controls(state: PlayerState, onAction: (PlayerAction) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ToggleIcon(
            icon = Icons.Rounded.Shuffle,
            description = if (state.shuffleEnabled) "Desligar aleatório" else "Ligar aleatório",
            active = state.shuffleEnabled,
            onClick = { onAction(PlayerAction.ToggleShuffle) },
        )
        IconButton(onClick = { onAction(PlayerAction.Previous) }, modifier = Modifier.size(56.dp)) {
            Icon(Icons.Rounded.SkipPrevious, contentDescription = "Anterior", modifier = Modifier.size(36.dp))
        }

        // Movimento expressivo: o botão é redondo pausado e vira um quadrado macio tocando.
        val corner by animateDpAsState(
            targetValue = if (state.isPlaying) 28.dp else 44.dp,
            animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
            label = "playShape",
        )
        FilledIconButton(
            onClick = { onAction(PlayerAction.TogglePlayPause) },
            shape = RoundedCornerShape(corner),
            modifier = Modifier.size(88.dp),
        ) {
            Icon(
                imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = if (state.isPlaying) "Pausar" else "Tocar",
                modifier = Modifier.size(40.dp),
            )
        }

        IconButton(
            onClick = { onAction(PlayerAction.Next) },
            enabled = state.hasNext,
            modifier = Modifier.size(56.dp),
        ) {
            Icon(Icons.Rounded.SkipNext, contentDescription = "Próxima", modifier = Modifier.size(36.dp))
        }
        ToggleIcon(
            icon = if (state.repeatMode == RepeatMode.ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
            description = when (state.repeatMode) {
                RepeatMode.OFF -> "Repetir a fila"
                RepeatMode.ALL -> "Repetir esta música"
                RepeatMode.ONE -> "Desligar repetição"
            },
            active = state.repeatMode != RepeatMode.OFF,
            onClick = { onAction(PlayerAction.CycleRepeat) },
        )
    }
}

@Composable
private fun ToggleIcon(icon: ImageVector, description: String, active: Boolean, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        colors = if (active) {
            IconButtonDefaults.iconButtonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        } else {
            IconButtonDefaults.iconButtonColors(contentColor = MaterialTheme.colorScheme.onSurfaceVariant)
        },
    ) {
        Icon(icon, contentDescription = description)
    }
}
