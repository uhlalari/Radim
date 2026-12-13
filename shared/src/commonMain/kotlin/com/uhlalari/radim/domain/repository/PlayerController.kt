package com.uhlalari.radim.domain.repository

import com.uhlalari.radim.domain.model.PlayerState
import com.uhlalari.radim.domain.model.Track
import kotlinx.coroutines.flow.StateFlow

/** Contrato do player. No Android é implementado com Media3. */
interface PlayerController {
    val state: StateFlow<PlayerState>

    fun play(queue: List<Track>, startIndex: Int)
    fun togglePlayPause()
    fun skipToNext()
    fun skipToPrevious()
    fun seekTo(positionMs: Long)
}
