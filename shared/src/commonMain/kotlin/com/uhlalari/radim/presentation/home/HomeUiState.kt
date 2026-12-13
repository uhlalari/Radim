package com.uhlalari.radim.presentation.home

import com.uhlalari.radim.domain.model.Album
import com.uhlalari.radim.domain.model.Track

data class HomeUiState(
    val query: String = "",
    val albums: List<Album> = emptyList(),
    /** Adicionadas recentemente, ou o resultado da busca quando há texto. */
    val tracks: List<Track> = emptyList(),
    val libraryIsEmpty: Boolean = true,
    val nowPlayingId: String? = null,
) {
    val isSearching: Boolean get() = query.isNotBlank()
}

sealed interface HomeAction {
    data class QueryChanged(val query: String) : HomeAction
    data class TrackClicked(val track: Track) : HomeAction
    data class AlbumClicked(val albumId: String) : HomeAction
}
