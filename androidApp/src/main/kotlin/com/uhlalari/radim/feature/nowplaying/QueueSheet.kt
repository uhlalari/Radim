package com.uhlalari.radim.feature.nowplaying

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.uhlalari.radim.designsystem.component.AlbumArt
import com.uhlalari.radim.designsystem.component.artSeed
import com.uhlalari.radim.domain.model.PlayerState
import com.uhlalari.radim.domain.model.QueueEntry
import com.uhlalari.radim.domain.model.RepeatMode
import com.uhlalari.radim.domain.model.Track
import com.uhlalari.radim.presentation.player.PlayerAction

@Composable
fun QueueSheet(
    state: PlayerState,
    onAction: (PlayerAction) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        LazyColumn(
            Modifier.fillMaxWidth().navigationBarsPadding(),
            contentPadding = PaddingValues(bottom = 24.dp),
        ) {
            state.current?.let { current ->
                item { SheetTitle("Tocando") }
                item { QueueRow(current, isCurrent = true, onClick = {}, onRemove = null) }
            }
            item {
                SheetTitle(if (state.shuffleEnabled) "A seguir · aleatório" else "A seguir")
            }
            if (state.upNext.isEmpty()) {
                item {
                    Text(
                        when (state.repeatMode) {
                            RepeatMode.ONE -> "Esta música vai repetir até você mudar."
                            RepeatMode.ALL -> "Fim da fila. Depois daqui, ela começa de novo."
                            RepeatMode.OFF -> "Fim da fila. Depois desta música, o Radim descansa."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                    )
                }
            }
            items(state.upNext, key = QueueEntry::index) { entry ->
                QueueRow(
                    track = entry.track,
                    isCurrent = false,
                    onClick = { onAction(PlayerAction.PlayQueueItem(entry.index)) },
                    onRemove = { onAction(PlayerAction.RemoveQueueItem(entry.index)) },
                    modifier = Modifier.animateItem(),
                )
            }
        }
    }
}

@Composable
private fun SheetTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 8.dp),
    )
}

@Composable
private fun QueueRow(
    track: Track,
    isCurrent: Boolean,
    onClick: () -> Unit,
    onRemove: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable(enabled = !isCurrent, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        AlbumArt(seed = track.artSeed, artworkUrl = track.artworkUrl, size = 44.dp)
        Column(Modifier.weight(1f)) {
            Text(
                track.title,
                style = MaterialTheme.typography.titleSmall,
                color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                track.artist,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        when {
            isCurrent -> Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            onRemove != null -> IconButton(onClick = onRemove) {
                Icon(Icons.Rounded.Close, contentDescription = "Tirar da fila")
            }
        }
    }
}
