package com.uhlalari.radim.presentation.player

import androidx.lifecycle.ViewModel
import com.uhlalari.radim.domain.model.PlayerState
import com.uhlalari.radim.domain.repository.PlayerController
import kotlinx.coroutines.flow.StateFlow

sealed interface PlayerAction {
    data object TogglePlayPause : PlayerAction
    data object Next : PlayerAction
    data object Previous : PlayerAction
    data class SeekTo(val positionMs: Long) : PlayerAction
    data object ToggleShuffle : PlayerAction
    data object CycleRepeat : PlayerAction
    data class PlayQueueItem(val index: Int) : PlayerAction
    data class RemoveQueueItem(val index: Int) : PlayerAction
}

class PlayerViewModel(private val player: PlayerController) : ViewModel() {
    val state: StateFlow<PlayerState> = player.state

    fun onAction(action: PlayerAction) {
        val current = state.value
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
        }
    }
}
