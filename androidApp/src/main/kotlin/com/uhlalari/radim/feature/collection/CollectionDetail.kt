package com.uhlalari.radim.feature.collection

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.uhlalari.radim.designsystem.component.TrackRow
import com.uhlalari.radim.domain.model.Track

/**
 * Página de uma coleção de músicas: serve para playlist (sequência) e para categoria (etiqueta).
 * O que muda entre as duas entra pelos slots: arte, ações do topo e botão extra.
 */
@Composable
fun CollectionDetail(
    title: String,
    kindLabel: String,
    tracks: List<Track>,
    nowPlayingId: String?,
    emptyMessage: String,
    removeLabel: String,
    onBack: () -> Unit,
    onPlay: (shuffle: Boolean) -> Unit,
    onPlayFrom: (Track) -> Unit,
    onRemove: (Track) -> Unit,
    contentPadding: PaddingValues,
    artwork: @Composable () -> Unit,
    topActions: @Composable RowScope.() -> Unit = {},
    extraAction: @Composable () -> Unit = {},
) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = contentPadding) {
        item { Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars)) }
        item {
            Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Voltar") }
                Spacer(Modifier.weight(1f))
                topActions()
            }
        }
        item {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                artwork()
                Text(
                    kindLabel.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    title,
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    if (tracks.size == 1) "1 música" else "${tracks.size} músicas",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = { onPlay(false) }, enabled = tracks.isNotEmpty()) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                        Text("Tocar", modifier = Modifier.padding(start = 6.dp))
                    }
                    FilledTonalButton(onClick = { onPlay(true) }, enabled = tracks.isNotEmpty()) {
                        Icon(Icons.Rounded.Shuffle, contentDescription = null)
                        Text("Aleatório", modifier = Modifier.padding(start = 6.dp))
                    }
                }
                extraAction()
            }
        }
        if (tracks.isEmpty()) {
            item {
                Text(
                    emptyMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                )
            }
        }
        items(tracks, key = Track::id) { track ->
            Row(Modifier.padding(start = 12.dp, end = 4.dp, top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                TrackRow(
                    track = track,
                    isCurrent = track.id == nowPlayingId,
                    onClick = { onPlayFrom(track) },
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = { onRemove(track) }) {
                    Icon(Icons.Rounded.Close, contentDescription = "$removeLabel: ${track.title}")
                }
            }
        }
    }
}
