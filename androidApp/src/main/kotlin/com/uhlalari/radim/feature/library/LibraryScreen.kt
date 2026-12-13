package com.uhlalari.radim.feature.library

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.uhlalari.radim.designsystem.component.TrackRow
import com.uhlalari.radim.domain.model.Track
import com.uhlalari.radim.presentation.library.LibraryUiState

@Composable
fun LibraryScreen(
    state: LibraryUiState,
    hasPermission: Boolean,
    onRequestPermission: () -> Unit,
    onTrackClick: (Track) -> Unit,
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

    LazyColumn(Modifier.fillMaxSize(), contentPadding = contentPadding) {
        item { Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars)) }
        item {
            Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 16.dp)) {
                Text("Biblioteca", style = MaterialTheme.typography.displaySmall)
                Text(
                    text = if (state.tracks.size == 1) "1 música" else "${state.tracks.size} músicas",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
        items(state.tracks, key = Track::id) { track ->
            TrackRow(
                track = track,
                isCurrent = track.id == state.nowPlayingId,
                onClick = { onTrackClick(track) },
                modifier = Modifier.padding(horizontal = 12.dp),
            )
        }
    }
}
