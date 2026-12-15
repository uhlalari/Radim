package com.uhlalari.radim.feature.home

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExpandedFullScreenSearchBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBarValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.uhlalari.radim.designsystem.component.TrackRow
import com.uhlalari.radim.domain.model.Track
import com.uhlalari.radim.presentation.home.HomeAction
import com.uhlalari.radim.presentation.home.HomeUiState
import kotlinx.coroutines.launch

/**
 * Busca no padrão do Material 3: recolhida é uma pílula de uma linha; tocada, abre em tela cheia
 * com as tocadas recentemente como sugestão e os resultados aparecendo enquanto digita.
 */
@Composable
fun HomeSearch(state: HomeUiState, onAction: (HomeAction) -> Unit, modifier: Modifier = Modifier) {
    val searchState = rememberSearchBarState()
    val text = rememberTextFieldState(state.query)
    val scope = rememberCoroutineScope()

    LaunchedEffect(text) {
        snapshotFlow { text.text.toString() }.collect { onAction(HomeAction.QueryChanged(it)) }
    }

    val expanded = searchState.currentValue == SearchBarValue.Expanded
    val inputField = @Composable {
        SearchBarDefaults.InputField(
            textFieldState = text,
            searchBarState = searchState,
            onSearch = {},
            placeholder = { Text("Buscar músicas, artistas…", maxLines = 1) },
            leadingIcon = {
                if (expanded) {
                    IconButton(onClick = { scope.launch { searchState.animateToCollapsed() } }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Fechar busca")
                    }
                } else {
                    Icon(Icons.Rounded.Search, contentDescription = null)
                }
            },
            trailingIcon = {
                if (text.text.isNotEmpty()) {
                    IconButton(onClick = { text.clearText() }) { Icon(Icons.Rounded.Close, contentDescription = "Limpar busca") }
                }
            },
        )
    }

    SearchBar(
        state = searchState,
        inputField = inputField,
        colors = SearchBarDefaults.colors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f)),
        modifier = modifier.fillMaxWidth(),
    )

    ExpandedFullScreenSearchBar(
        state = searchState,
        inputField = inputField,
        // Tela cheia nas cores do Radim (o padrão do Material seria um cinza neutro).
        colors = SearchBarDefaults.colors(
            containerColor = MaterialTheme.colorScheme.background,
            dividerColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
        ),
    ) {
        val play: (Track) -> Unit = { track ->
            // Fecha a busca antes: a tela Tocando agora abre por cima do app.
            scope.launch { searchState.animateToCollapsed() }
            onAction(HomeAction.TrackClicked(track))
        }
        LazyColumn(contentPadding = PaddingValues(vertical = 8.dp)) {
            if (!state.isSearching) {
                if (state.recentlyPlayed.isNotEmpty()) {
                    item { SearchSectionTitle("Tocadas recentemente") }
                    items(state.recentlyPlayed, key = { "recent-" + it.id }) { track ->
                        TrackRow(
                            track = track,
                            isCurrent = track.id == state.nowPlayingId,
                            onClick = {
                                scope.launch { searchState.animateToCollapsed() }
                                onAction(HomeAction.RecentlyPlayedClicked(track))
                            },
                            modifier = Modifier.padding(horizontal = 12.dp),
                        )
                    }
                }
            } else if (state.tracks.isEmpty()) {
                item {
                    Text(
                        "Nada encontrado para \"${state.query}\".",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(24.dp),
                    )
                }
            } else {
                item { SearchSectionTitle("Resultados") }
                items(state.tracks, key = Track::id) { track ->
                    TrackRow(
                        track = track,
                        isCurrent = track.id == state.nowPlayingId,
                        onClick = { play(track) },
                        modifier = Modifier.padding(horizontal = 12.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchSectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp).semantics { heading() },
    )
}
