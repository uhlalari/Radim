package com.uhlalari.radim.presentation.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.uhlalari.radim.domain.model.Category
import com.uhlalari.radim.domain.model.PlayerState
import com.uhlalari.radim.domain.model.Playlist
import com.uhlalari.radim.domain.repository.CategoryRepository
import com.uhlalari.radim.domain.repository.FavoritesRepository
import com.uhlalari.radim.domain.repository.PlayerController
import com.uhlalari.radim.domain.repository.PlaylistRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface PlayerAction {
    data object TogglePlayPause : PlayerAction
    data object Next : PlayerAction
    data object Previous : PlayerAction
    data class SeekTo(val positionMs: Long) : PlayerAction
    data object ToggleShuffle : PlayerAction
    data object CycleRepeat : PlayerAction
    data class PlayQueueItem(val index: Int) : PlayerAction
    data class RemoveQueueItem(val index: Int) : PlayerAction
    data object ToggleFavorite : PlayerAction
    data class AddToPlaylist(val playlistId: Long) : PlayerAction
    data class AddToNewPlaylist(val name: String) : PlayerAction
    /** Põe ou tira a música atual da categoria. */
    data class ToggleCategory(val categoryId: Long) : PlayerAction
}

/** Extras da tela cheia que vêm do que é da pessoa, não do player. */
data class NowPlayingExtras(
    val isFavorite: Boolean = false,
    val playlists: List<Playlist> = emptyList(),
    val categories: List<Category> = emptyList(),
)

class PlayerViewModel(
    private val player: PlayerController,
    private val favorites: FavoritesRepository,
    private val playlists: PlaylistRepository,
    private val categories: CategoryRepository,
) : ViewModel() {
    val state: StateFlow<PlayerState> = player.state

    val extras: StateFlow<NowPlayingExtras> = combine(
        player.state,
        favorites.observeFavoriteIds(),
        playlists.observePlaylists(),
        categories.observeCategories(),
    ) { playerState, favoriteIds, allPlaylists, allCategories ->
        NowPlayingExtras(
            isFavorite = playerState.current?.id in favoriteIds,
            playlists = allPlaylists,
            categories = allCategories,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), NowPlayingExtras())

    fun onAction(action: PlayerAction) {
        val current = state.value
        val trackId = current.current?.id
        when (action) {
            PlayerAction.TogglePlayPause -> player.togglePlayPause()
            PlayerAction.Next -> player.skipToNext()
            PlayerAction.Previous -> player.skipToPrevious()
            is PlayerAction.SeekTo -> player.seekTo(action.positionMs.coerceIn(0, current.durationMs.coerceAtLeast(0)))
            PlayerAction.ToggleShuffle -> player.setShuffleEnabled(!current.shuffleEnabled)
            PlayerAction.CycleRepeat -> player.setRepeatMode(current.repeatMode.next())
            is PlayerAction.PlayQueueItem -> player.skipToQueueItem(action.index)
            is PlayerAction.RemoveQueueItem -> {
                // A faixa atual não sai da fila por aqui: para ela existe o "próxima".
                if (action.index != current.currentIndex) player.removeFromQueue(action.index)
            }
            PlayerAction.ToggleFavorite -> trackId?.let {
                val favorite = !extras.value.isFavorite
                viewModelScope.launch { favorites.setFavorite(it, favorite) }
            }
            is PlayerAction.AddToPlaylist -> trackId?.let {
                viewModelScope.launch { playlists.addTrack(action.playlistId, it) }
            }
            is PlayerAction.AddToNewPlaylist -> trackId?.let {
                val name = action.name.trim()
                if (name.isNotEmpty()) viewModelScope.launch { playlists.addTrack(playlists.create(name), it) }
            }
            is PlayerAction.ToggleCategory -> trackId?.let {
                val inside = extras.value.categories.firstOrNull { c -> c.id == action.categoryId }?.trackIds?.contains(it) == true
                viewModelScope.launch {
                    if (inside) categories.removeTrack(action.categoryId, it) else categories.addTrack(action.categoryId, it)
                }
            }
        }
    }
}
