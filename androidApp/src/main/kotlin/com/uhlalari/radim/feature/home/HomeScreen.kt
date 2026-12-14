package com.uhlalari.radim.feature.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.uhlalari.radim.designsystem.component.AlbumArt
import com.uhlalari.radim.designsystem.component.GlassSurface
import com.uhlalari.radim.designsystem.component.TrackRow
import com.uhlalari.radim.domain.model.Album
import com.uhlalari.radim.domain.model.Track
import com.uhlalari.radim.feature.library.EmptyLibraryCard
import com.uhlalari.radim.feature.library.LibraryAccessCard
import com.uhlalari.radim.presentation.home.HomeAction
import com.uhlalari.radim.presentation.home.HomeUiState

@Composable
fun HomeScreen(
    state: HomeUiState,
    hasPermission: Boolean,
    onRequestPermission: () -> Unit,
    onAction: (HomeAction) -> Unit,
    contentPadding: PaddingValues,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding,
    ) {
        item { Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars)) }
        item {
            Text(
                "Radim",
                style = MaterialTheme.typography.displaySmall,
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 16.dp),
            )
        }
        if (!hasPermission || state.libraryIsEmpty) {
            item {
                val cardModifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                if (!hasPermission) LibraryAccessCard(onRequestPermission, cardModifier) else EmptyLibraryCard(cardModifier)
            }
            return@LazyColumn
        }
        item {
            SearchField(
                query = state.query,
                onQueryChange = { onAction(HomeAction.QueryChanged(it)) },
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }
        if (!state.isSearching && state.recentlyPlayed.isNotEmpty()) {
            item { SectionTitle("Tocadas recentemente") }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(state.recentlyPlayed, key = Track::id) { track ->
                        RecentCard(track, onClick = { onAction(HomeAction.RecentlyPlayedClicked(track)) })
                    }
                }
            }
        }
        if (!state.isSearching) {
            item { SectionTitle("Álbuns para você") }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(state.albums, key = Album::id) { album ->
                        AlbumCard(album, onClick = { onAction(HomeAction.AlbumClicked(album.id)) })
                    }
                }
            }
        }
        item {
            SectionTitle(if (state.isSearching) "Resultados" else "Adicionadas recentemente")
        }
        item {
            GlassSurface(modifier = Modifier.padding(horizontal = 16.dp)) {
                Column(Modifier.padding(6.dp)) {
                    if (state.tracks.isEmpty()) {
                        Text(
                            "Nada encontrado para \"${state.query}\".",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                    state.tracks.forEach { track ->
                        TrackRow(
                            track = track,
                            isCurrent = track.id == state.nowPlayingId,
                            onClick = { onAction(HomeAction.TrackClicked(track)) },
                        )
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 28.dp, bottom = 12.dp),
    )
}

/** Busca compacta, sempre em uma linha. */
@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    GlassSurface(shape = CircleShape, modifier = modifier.fillMaxWidth()) {
        Row(
            Modifier.height(52.dp).padding(start = 16.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.Search, contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(22.dp))
            Box(Modifier.weight(1f).padding(start = 12.dp), contentAlignment = Alignment.CenterStart) {
                if (query.isEmpty()) {
                    Text(
                        "Buscar músicas, artistas…",
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.onSurface),
                    cursorBrush = SolidColor(colors.primary),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Rounded.Close, contentDescription = "Limpar busca", modifier = Modifier.size(20.dp))
                }
            } else {
                Spacer(Modifier.width(12.dp))
            }
        }
    }
}

@Composable
private fun RecentCard(track: Track, onClick: () -> Unit) {
    Column(Modifier.width(112.dp).clickable(onClick = onClick)) {
        AlbumArt(seed = track.album ?: track.title, artworkUrl = track.artworkUrl, size = 112.dp, shape = MaterialTheme.shapes.extraLarge)
        Text(
            track.title,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

@Composable
private fun AlbumCard(album: Album, onClick: () -> Unit) {
    Column(
        Modifier
            .width(148.dp)
            .clickable(onClick = onClick),
    ) {
        AlbumArt(seed = album.title, artworkUrl = album.artworkUrl, size = 148.dp, shape = MaterialTheme.shapes.large)
        Text(
            album.title,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 10.dp),
        )
        Text(
            album.artist,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}
