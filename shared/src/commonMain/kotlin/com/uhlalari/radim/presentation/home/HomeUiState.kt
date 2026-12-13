package com.uhlalari.radim.presentation.home

import com.uhlalari.radim.domain.model.Album
import com.uhlalari.radim.domain.model.Track

data class HomeUiState(
    val query: String = "",
    val albums: List<Album> = emptyList(),
    val tracks: List<Track> = emptyList(),
    val nowPlaying: Track? = null,
    val isPlaying: Boolean = false,
) {
    val isSearching: Boolean get() = query.isNotBlank()
}

sealed interface HomeAction {
    data class QueryChanged(val query: String) : HomeAction
    data class TrackClicked(val track: Track) : HomeAction
    data object TogglePlayPause : HomeAction
}
