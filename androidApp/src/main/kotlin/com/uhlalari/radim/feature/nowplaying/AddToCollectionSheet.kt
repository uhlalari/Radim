package com.uhlalari.radim.feature.nowplaying

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.uhlalari.radim.designsystem.component.AlbumArt
import com.uhlalari.radim.designsystem.component.CategoryIcon
import com.uhlalari.radim.designsystem.component.NewPlaylistDialog
import com.uhlalari.radim.domain.model.Category
import com.uhlalari.radim.domain.model.Playlist

/**
 * "Adicionar a…" da tela Tocando agora: categorias (etiquetas, liga e desliga) e playlists (sequências).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddToCollectionSheet(
    trackId: String,
    categories: List<Category>,
    playlists: List<Playlist>,
    onToggleCategory: (Long) -> Unit,
    onAddToPlaylist: (Long) -> Unit,
    onCreatePlaylist: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var creating by rememberSaveable { mutableStateOf(false) }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        LazyColumn(Modifier.navigationBarsPadding(), contentPadding = PaddingValues(bottom = 24.dp)) {
            item {
                SheetTitle("Categorias")
                if (categories.isEmpty()) {
                    Text(
                        "Crie categorias na aba Categorias para separar suas músicas por estilo ou momento.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 24.dp),
                    )
                } else {
                    FlowRow(
                        Modifier.padding(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        categories.forEach { category ->
                            FilterChip(
                                selected = trackId in category.trackIds,
                                onClick = { onToggleCategory(category.id) },
                                label = { Text(category.name) },
                                leadingIcon = { CategoryIcon(category.icon, size = 20.dp) },
                            )
                        }
                    }
                }
            }
            item { SheetTitle("Playlists", Modifier.padding(top = 20.dp)) }
            item {
                SheetRow(onClick = { creating = true }) {
                    Icon(
                        Icons.Rounded.Add,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(44.dp).padding(10.dp),
                    )
                    Text("Nova playlist", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                }
            }
            items(playlists, key = Playlist::id) { playlist ->
                val alreadyThere = trackId in playlist.trackIds
                SheetRow(onClick = { if (!alreadyThere) onAddToPlaylist(playlist.id); onDismiss() }) {
                    AlbumArt(seed = playlist.name, size = 44.dp)
                    Column(Modifier.weight(1f)) {
                        Text(playlist.name, style = MaterialTheme.typography.titleSmall)
                        Text(
                            if (playlist.trackIds.size == 1) "1 música" else "${playlist.trackIds.size} músicas",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (alreadyThere) {
                        Icon(Icons.Rounded.Check, contentDescription = "Já está nesta playlist", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
    if (creating) {
        NewPlaylistDialog(
            onConfirm = { name ->
                onCreatePlaylist(name)
                creating = false
                onDismiss()
            },
            onDismiss = { creating = false },
        )
    }
}

@Composable
private fun SheetTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.titleLarge,
        modifier = modifier.padding(start = 24.dp, end = 24.dp, bottom = 8.dp).semantics { heading() },
    )
}

@Composable
private fun SheetRow(onClick: () -> Unit, content: @Composable () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) { content() }
}
