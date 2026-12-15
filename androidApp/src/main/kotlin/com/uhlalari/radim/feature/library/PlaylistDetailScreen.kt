package com.uhlalari.radim.feature.library

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.unit.dp
import com.uhlalari.radim.designsystem.component.AlbumArt
import com.uhlalari.radim.feature.collection.CollectionDetail
import com.uhlalari.radim.presentation.library.LibraryAction
import com.uhlalari.radim.presentation.library.LibraryUiState

@Composable
fun PlaylistDetailScreen(
    playlistId: Long,
    state: LibraryUiState,
    onAction: (LibraryAction) -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues,
) {
    val playlist = state.playlist(playlistId)
    if (playlist == null) {
        if (!state.isLoading) LaunchedEffect(Unit) { onBack() }
        return
    }
    CollectionDetail(
        title = playlist.name,
        kindLabel = "Playlist",
        tracks = playlist.tracks,
        nowPlayingId = state.nowPlayingId,
        emptyMessage = "Playlist vazia. Adicione músicas pelo botão Adicionar a… na tela Tocando agora.",
        removeLabel = "Tirar da playlist",
        onBack = onBack,
        onPlay = { shuffle ->
            val tracks = if (shuffle) playlist.tracks.shuffled() else playlist.tracks
            tracks.firstOrNull()?.let { onAction(LibraryAction.PlayFrom(tracks, it)) }
        },
        onPlayFrom = { onAction(LibraryAction.PlayFrom(playlist.tracks, it)) },
        onRemove = { onAction(LibraryAction.RemoveFromPlaylist(playlist.id, it.id)) },
        contentPadding = contentPadding,
        artwork = {
            AlbumArt(
                seed = playlist.name,
                artworkUrl = playlist.tracks.firstOrNull()?.artworkUrl,
                size = 180.dp,
                shape = MaterialTheme.shapes.extraLarge,
            )
        },
        topActions = {
            IconButton(onClick = {
                onAction(LibraryAction.DeletePlaylist(playlist.id))
                onBack()
            }) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Apagar playlist")
            }
        },
    )
}
