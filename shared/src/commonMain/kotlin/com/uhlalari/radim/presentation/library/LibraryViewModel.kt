package com.uhlalari.radim.presentation.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.uhlalari.radim.core.common.normalizedForSearch
import com.uhlalari.radim.domain.model.Track
import com.uhlalari.radim.domain.repository.MusicLibraryRepository
import com.uhlalari.radim.domain.repository.PlayerController
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class LibraryUiState(
    val isLoading: Boolean = true,
    val tracks: List<Track> = emptyList(),
    val nowPlayingId: String? = null,
)

class LibraryViewModel(
    private val repository: MusicLibraryRepository,
    private val player: PlayerController,
) : ViewModel() {

    val state: StateFlow<LibraryUiState> = combine(
        repository.observeTracks(),
        player.state,
    ) { tracks, playerState ->
        LibraryUiState(
            isLoading = false,
            tracks = tracks.sortedBy { it.title.normalizedForSearch() },
            nowPlayingId = playerState.current?.id,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LibraryUiState())

    fun onTrackClicked(track: Track) {
        val tracks = state.value.tracks
        player.play(tracks, tracks.indexOf(track).coerceAtLeast(0))
    }

    fun refresh() = repository.refresh()
}
