package com.uhlalari.radim.presentation.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.uhlalari.radim.core.common.normalizedForSearch
import com.uhlalari.radim.domain.model.Track
import com.uhlalari.radim.domain.repository.FavoritesRepository
import com.uhlalari.radim.domain.repository.MusicLibraryRepository
import com.uhlalari.radim.domain.repository.PlayerController
import com.uhlalari.radim.domain.repository.PlaylistRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class LibrarySection { SONGS, FAVORITES, PLAYLISTS }

data class PlaylistUi(
    val id: Long,
    val name: String,
    /** Só as músicas que ainda existem no aparelho. */
    val tracks: List<Track>,
)

data class LibraryUiState(
    val isLoading: Boolean = true,
    val section: LibrarySection = LibrarySection.SONGS,
    val tracks: List<Track> = emptyList(),
    val favorites: List<Track> = emptyList(),
    val playlists: List<PlaylistUi> = emptyList(),
    val openPlaylist: PlaylistUi? = null,
    val nowPlayingId: String? = null,
)

sealed interface LibraryAction {
    data class SelectSection(val section: LibrarySection) : LibraryAction
    data class PlayFrom(val tracks: List<Track>, val track: Track) : LibraryAction
    data class CreatePlaylist(val name: String) : LibraryAction
    data class OpenPlaylist(val playlistId: Long) : LibraryAction
    data object ClosePlaylist : LibraryAction
    data class DeletePlaylist(val playlistId: Long) : LibraryAction
    data class RemoveFromPlaylist(val playlistId: Long, val trackId: String) : LibraryAction
}

class LibraryViewModel(
    private val repository: MusicLibraryRepository,
    private val player: PlayerController,
    favorites: FavoritesRepository,
    private val playlists: PlaylistRepository,
) : ViewModel() {

    private val section = MutableStateFlow(LibrarySection.SONGS)
    private val openPlaylistId = MutableStateFlow<Long?>(null)

    val state: StateFlow<LibraryUiState> = combine(
        combine(repository.observeTracks(), favorites.observeFavoriteIds(), playlists.observePlaylists(), ::Triple),
        section,
        openPlaylistId,
        player.state,
    ) { (tracks, favoriteIds, allPlaylists), section, openId, playerState ->
        val byId = tracks.associateBy(Track::id)
        val playlistUis = allPlaylists.map { p -> PlaylistUi(p.id, p.name, p.trackIds.mapNotNull(byId::get)) }
        LibraryUiState(
            isLoading = false,
            section = section,
            tracks = tracks.sortedBy { it.title.normalizedForSearch() },
            // Favoritas na ordem em que foram marcadas (mais nova primeiro).
            favorites = favoriteIds.mapNotNull(byId::get),
            playlists = playlistUis,
            openPlaylist = playlistUis.firstOrNull { it.id == openId },
            nowPlayingId = playerState.current?.id,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LibraryUiState())

    fun onAction(action: LibraryAction) {
        when (action) {
            is LibraryAction.SelectSection -> section.value = action.section
            is LibraryAction.PlayFrom -> player.play(action.tracks, action.tracks.indexOf(action.track).coerceAtLeast(0))
            is LibraryAction.CreatePlaylist -> action.name.trim().takeIf { it.isNotEmpty() }?.let { name ->
                viewModelScope.launch { playlists.create(name) }
            }
            is LibraryAction.OpenPlaylist -> openPlaylistId.value = action.playlistId
            LibraryAction.ClosePlaylist -> openPlaylistId.value = null
            is LibraryAction.DeletePlaylist -> viewModelScope.launch {
                openPlaylistId.value = null
                playlists.delete(action.playlistId)
            }
            is LibraryAction.RemoveFromPlaylist -> viewModelScope.launch {
                playlists.removeTrack(action.playlistId, action.trackId)
            }
        }
    }

    fun refresh() = repository.refresh()
}
