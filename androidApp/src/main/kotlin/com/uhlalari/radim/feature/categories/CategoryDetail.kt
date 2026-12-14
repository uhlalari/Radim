package com.uhlalari.radim.feature.categories

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.uhlalari.radim.designsystem.component.CategoryIcon
import com.uhlalari.radim.designsystem.component.GlassSurface
import com.uhlalari.radim.designsystem.component.TrackRow
import com.uhlalari.radim.domain.model.Track
import com.uhlalari.radim.presentation.categories.CategoriesAction
import com.uhlalari.radim.presentation.categories.CategoriesUiState
import com.uhlalari.radim.presentation.categories.CategoryUi

@Composable
fun CategoryDetail(
    category: CategoryUi,
    state: CategoriesUiState,
    onAction: (CategoriesAction) -> Unit,
    contentPadding: PaddingValues,
) {
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    var editing by rememberSaveable { mutableStateOf(false) }
    var adding by rememberSaveable { mutableStateOf(false) }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = contentPadding) {
        item { Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars)) }
        item {
            Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onAction(CategoriesAction.Close) }) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Voltar")
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = { editing = true }) { Icon(Icons.Rounded.Edit, contentDescription = "Editar categoria") }
                IconButton(onClick = { confirmDelete = true }) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Apagar categoria")
                }
            }
        }
        item {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                GlassSurface(shape = CircleShape) {
                    Box(Modifier.size(140.dp), contentAlignment = Alignment.Center) { CategoryIcon(category.icon, size = 84.dp) }
                }
                Text(category.name, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
                Text(
                    if (category.tracks.size == 1) "1 música" else "${category.tracks.size} músicas",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { onAction(CategoriesAction.Play(category.id, shuffle = false)) },
                        enabled = category.tracks.isNotEmpty(),
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                        Text("Tocar", modifier = Modifier.padding(start = 6.dp))
                    }
                    FilledTonalButton(
                        onClick = { onAction(CategoriesAction.Play(category.id, shuffle = true)) },
                        enabled = category.tracks.isNotEmpty(),
                    ) {
                        Icon(Icons.Rounded.Shuffle, contentDescription = null)
                        Text("Aleatório", modifier = Modifier.padding(start = 6.dp))
                    }
                }
                OutlinedButton(onClick = { adding = true }) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Text("Adicionar músicas", modifier = Modifier.padding(start = 6.dp))
                }
            }
        }
        if (category.tracks.isEmpty()) {
            item {
                Text(
                    "Ainda vazia. Arraste músicas até esta categoria na aba Categorias ou toque em Adicionar músicas.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                )
            }
        }
        items(category.tracks, key = Track::id) { track ->
            Row(Modifier.padding(start = 12.dp, end = 4.dp, top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                TrackRow(
                    track = track,
                    isCurrent = track.id == state.nowPlayingId,
                    onClick = { onAction(CategoriesAction.PlayFrom(category.tracks, track)) },
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = { onAction(CategoriesAction.RemoveTrack(category.id, track.id)) }) {
                    Icon(Icons.Rounded.Close, contentDescription = "Tirar da categoria")
                }
            }
        }
    }

    if (adding) {
        AddSongsSheet(
            allTracks = state.allTracks,
            alreadyInCategory = category.tracks.map(Track::id).toSet(),
            onConfirm = { onAction(CategoriesAction.AddTracks(category.id, it)) },
            onDismiss = { adding = false },
        )
    }
    if (editing) {
        CategoryEditorDialog(
            title = "Editar categoria",
            initialName = category.name,
            initialIcon = category.icon,
            onConfirm = { name, icon ->
                onAction(CategoriesAction.Update(category.id, name, icon))
                editing = false
            },
            onDismiss = { editing = false },
        )
    }
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Apagar \"${category.name}\"?") },
            text = { Text("As músicas continuam no aparelho; só a categoria some.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    onAction(CategoriesAction.Delete(category.id))
                }) { Text("Apagar") }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancelar") } },
        )
    }
}
