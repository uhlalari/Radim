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
}

class PlayerViewModel(private val player: PlayerController) : ViewModel() {
    val state: StateFlow<PlayerState> = player.state

    fun onAction(action: PlayerAction) {
        when (action) {
            PlayerAction.TogglePlayPause -> player.togglePlayPause()
            PlayerAction.Next -> player.skipToNext()
            PlayerAction.Previous -> player.skipToPrevious()
            is PlayerAction.SeekTo -> player.seekTo(action.positionMs)
        }
    }
}
