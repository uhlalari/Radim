package com.uhlalari.radim.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.uhlalari.radim.domain.model.Track
import com.uhlalari.radim.domain.repository.MusicLibraryRepository
import com.uhlalari.radim.domain.usecase.SearchTracksUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

class HomeViewModel(
    repository: MusicLibraryRepository,
    private val searchTracks: SearchTracksUseCase = SearchTracksUseCase(),
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val playback = MutableStateFlow<Pair<Track?, Boolean>>(null to false)

    val state: StateFlow<HomeUiState> = combine(
        repository.observeTracks(),
        repository.observeAlbums(),
        query,
        playback,
    ) { tracks, albums, query, (nowPlaying, isPlaying) ->
        HomeUiState(
            query = query,
            albums = albums,
            tracks = searchTracks(tracks, query),
            nowPlaying = nowPlaying,
            isPlaying = isPlaying,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    fun onAction(action: HomeAction) {
        when (action) {
            is HomeAction.QueryChanged -> query.value = action.query
            // Ainda sem áudio: o player Media3 entra no próximo passo do MVP.
            is HomeAction.TrackClicked -> playback.value = action.track to true
            HomeAction.TogglePlayPause -> playback.update { (track, playing) ->
                track to (track != null && !playing)
            }
        }
    }
}
