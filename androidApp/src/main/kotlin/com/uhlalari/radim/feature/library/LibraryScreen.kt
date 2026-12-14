package com.uhlalari.radim.feature.library

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.uhlalari.radim.designsystem.component.AlbumArt
import com.uhlalari.radim.designsystem.component.NewPlaylistDialog
import com.uhlalari.radim.designsystem.component.TrackRow
import com.uhlalari.radim.domain.model.Track
import com.uhlalari.radim.presentation.library.LibraryAction
import com.uhlalari.radim.presentation.library.LibrarySection
import com.uhlalari.radim.presentation.library.LibraryUiState
import com.uhlalari.radim.presentation.library.PlaylistUi

@Composable
fun LibraryScreen(
    state: LibraryUiState,
    hasPermission: Boolean,
    onRequestPermission: () -> Unit,
    onAction: (LibraryAction) -> Unit,
    contentPadding: PaddingValues,
) {
    if (!hasPermission || (!state.isLoading && state.tracks.isEmpty())) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(contentPadding)
                .padding(horizontal = 24.dp),
        ) {
            Text("Biblioteca", style = MaterialTheme.typography.displaySmall, modifier = Modifier.padding(top = 24.dp))
            Box(Modifier.weight(1f).fillMaxSize(), contentAlignment = Alignment.Center) {
                if (!hasPermission) LibraryAccessCard(onRequestPermission) else EmptyLibraryCard()
            }
        }
        return
    }

    state.openPlaylist?.let { playlist ->
        BackHandler { onAction(LibraryAction.ClosePlaylist) }
        PlaylistDetail(playlist, state.nowPlayingId, onAction, contentPadding)
        return
    }

    var creating by rememberSaveable { mutableStateOf(false) }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = contentPadding) {
        item { Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars)) }
        item {
            Text(
                "Biblioteca",
                style = MaterialTheme.typography.displaySmall,
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 12.dp),
            )
        }
        item {
            Row(Modifier.padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionChip("Músicas", state.section == LibrarySection.SONGS) { onAction(LibraryAction.SelectSection(LibrarySection.SONGS)) }
                SectionChip("Favoritas", state.section == LibrarySection.FAVORITES) { onAction(LibraryAction.SelectSection(LibrarySection.FAVORITES)) }
                SectionChip("Playlists", state.section == LibrarySection.PLAYLISTS) { onAction(LibraryAction.SelectSection(LibrarySection.PLAYLISTS)) }
            }
        }
        when (state.section) {
            LibrarySection.SONGS -> trackList(state.tracks, state.nowPlayingId, countLabel = true, onAction = onAction)
            LibrarySection.FAVORITES -> if (state.favorites.isEmpty()) {
                item {
                    StatusCard(
                        title = "Nenhuma favorita ainda",
                        message = "Toque no coração na tela Tocando agora e a música aparece aqui.",
                        icon = Icons.Rounded.FavoriteBorder,
                        modifier = Modifier.padding(20.dp),
                    )
                }
            } else {
                trackList(state.favorites, state.nowPlayingId, countLabel = true, onAction = onAction)
            }
            LibrarySection.PLAYLISTS -> {
                item {
                    FilledTonalButton(
                        onClick = { creating = true },
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Text("Nova playlist", modifier = Modifier.padding(start = 8.dp))
                    }
                }
                if (state.playlists.isEmpty()) {
                    item {
                        StatusCard(
                            title = "Sem playlists por enquanto",
                            message = "Crie uma aqui ou adicione a música que está tocando pela tela Tocando agora.",
                            icon = Icons.AutoMirrored.Rounded.QueueMusic,
                            modifier = Modifier.padding(horizontal = 20.dp),
                        )
                    }
                }
                items(state.playlists, key = PlaylistUi::id) { playlist ->
                    PlaylistRow(playlist, onClick = { onAction(LibraryAction.OpenPlaylist(playlist.id)) })
                }
            }
        }
    }

    if (creating) {
        NewPlaylistDialog(
            onConfirm = {
                onAction(LibraryAction.CreatePlaylist(it))
                creating = false
            },
            onDismiss = { creating = false },
        )
    }
}

private fun LazyListScope.trackList(
    tracks: List<Track>,
    nowPlayingId: String?,
    countLabel: Boolean,
    onAction: (LibraryAction) -> Unit,
) {
    if (countLabel) {
        item {
            Text(
                if (tracks.size == 1) "1 música" else "${tracks.size} músicas",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 24.dp, top = 16.dp, bottom = 8.dp),
            )
        }
    }
    items(tracks, key = Track::id) { track ->
        TrackRow(
            track = track,
            isCurrent = track.id == nowPlayingId,
            onClick = { onAction(LibraryAction.PlayFrom(tracks, track)) },
            modifier = Modifier.padding(horizontal = 12.dp),
        )
    }
}

@Composable
private fun SectionChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = colors.surface.copy(alpha = 0.35f),
            selectedContainerColor = colors.primaryContainer.copy(alpha = 0.85f),
            selectedLabelColor = colors.onPrimaryContainer,
        ),
    )
}

@Composable
private fun PlaylistRow(playlist: PlaylistUi, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        AlbumArt(seed = playlist.name, artworkUrl = playlist.tracks.firstOrNull()?.artworkUrl, size = 60.dp)
        Column(Modifier.weight(1f)) {
            Text(playlist.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                if (playlist.tracks.size == 1) "1 música" else "${playlist.tracks.size} músicas",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PlaylistDetail(
    playlist: PlaylistUi,
    nowPlayingId: String?,
    onAction: (LibraryAction) -> Unit,
    contentPadding: PaddingValues,
) {
    var confirmDelete by rememberSaveable { mutableStateOf(false) }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = contentPadding) {
        item { Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars)) }
        item {
            Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onAction(LibraryAction.ClosePlaylist) }) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Voltar")
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = { confirmDelete = true }) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Apagar playlist")
                }
            }
        }
        item {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AlbumArt(
                    seed = playlist.name,
                    artworkUrl = playlist.tracks.firstOrNull()?.artworkUrl,
                    size = 180.dp,
                    shape = MaterialTheme.shapes.extraLarge,
                )
                Text(playlist.name, style = MaterialTheme.typography.headlineMedium)
                Text(
                    if (playlist.tracks.size == 1) "1 música" else "${playlist.tracks.size} músicas",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Button(
                    onClick = { playlist.tracks.firstOrNull()?.let { onAction(LibraryAction.PlayFrom(playlist.tracks, it)) } },
                    enabled = playlist.tracks.isNotEmpty(),
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Text("Tocar", modifier = Modifier.padding(start = 8.dp))
                }
            }
        }
        if (playlist.tracks.isEmpty()) {
            item {
                Text(
                    "Playlist vazia. Adicione músicas pela tela Tocando agora.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(24.dp),
                )
            }
        }
        items(playlist.tracks, key = Track::id) { track ->
            Row(Modifier.padding(start = 12.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                TrackRow(
                    track = track,
                    isCurrent = track.id == nowPlayingId,
                    onClick = { onAction(LibraryAction.PlayFrom(playlist.tracks, track)) },
                    modifier = Modifier.weight(1f).padding(top = 4.dp),
                )
                IconButton(onClick = { onAction(LibraryAction.RemoveFromPlaylist(playlist.id, track.id)) }) {
                    Icon(Icons.Rounded.Close, contentDescription = "Tirar da playlist")
                }
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Apagar \"${playlist.name}\"?") },
            text = { Text("As músicas continuam no aparelho; só a playlist some.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    onAction(LibraryAction.DeletePlaylist(playlist.id))
                }) { Text("Apagar") }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancelar") } },
        )
    }
}
