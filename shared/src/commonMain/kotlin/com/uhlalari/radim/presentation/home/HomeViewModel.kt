package com.uhlalari.radim.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.uhlalari.radim.domain.model.Track
import com.uhlalari.radim.domain.repository.HistoryRepository
import com.uhlalari.radim.domain.repository.MusicLibraryRepository
import com.uhlalari.radim.domain.repository.PlayerController
import com.uhlalari.radim.domain.usecase.SearchTracksUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class HomeViewModel(
    repository: MusicLibraryRepository,
    private val player: PlayerController,
    history: HistoryRepository,
    private val searchTracks: SearchTracksUseCase = SearchTracksUseCase(),
) : ViewModel() {

    private val query = MutableStateFlow("")
    private var allTracks: List<Track> = emptyList()

    val state: StateFlow<HomeUiState> = combine(
        repository.observeTracks(),
        repository.observeAlbums(),
        query,
        player.state,
        history.observeRecentlyPlayedIds(MAX_RECENT),
    ) { tracks, albums, query, playerState, recentIds ->
        allTracks = tracks
        val byId = tracks.associateBy(Track::id)
        HomeUiState(
            query = query,
            albums = albums.take(MAX_ALBUMS),
            recentlyPlayed = recentIds.mapNotNull(byId::get).take(MAX_RECENTLY_PLAYED),
            tracks = if (query.isBlank()) {
                tracks.sortedByDescending(Track::addedAtEpochSeconds).take(MAX_RECENT)
            } else {
                searchTracks(tracks, query)
            },
            libraryIsEmpty = tracks.isEmpty(),
            nowPlayingId = playerState.current?.id,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    fun onAction(action: HomeAction) {
        when (action) {
            is HomeAction.QueryChanged -> query.value = action.query
            is HomeAction.RecentlyPlayedClicked -> {
                val recent = state.value.recentlyPlayed
                player.play(recent, recent.indexOf(action.track).coerceAtLeast(0))
            }
            is HomeAction.TrackClicked -> {
                // Toca a lista visível a partir da faixa escolhida.
                val visible = state.value.tracks
                player.play(visible, visible.indexOf(action.track).coerceAtLeast(0))
            }
            is HomeAction.AlbumClicked -> {
                val albumTracks = allTracks.filter { (it.albumId ?: it.album) == action.albumId }
                if (albumTracks.isNotEmpty()) player.play(albumTracks, 0)
            }
        }
    }

    private companion object {
        const val MAX_ALBUMS = 12
        const val MAX_RECENT = 20
        const val MAX_RECENTLY_PLAYED = 10
    }
}
