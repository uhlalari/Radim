package com.uhlalari.radim

import com.uhlalari.radim.domain.model.PlayerState
import com.uhlalari.radim.domain.model.RepeatMode
import com.uhlalari.radim.domain.model.Track
import com.uhlalari.radim.domain.repository.PlayerController
import kotlinx.coroutines.flow.MutableStateFlow

/** Player falso que só guarda o que pediram para ele fazer. */
class FakePlayer(initial: PlayerState = PlayerState()) : PlayerController {
    override val state = MutableStateFlow(initial)
    var lastQueue: List<Track> = emptyList()
    var lastIndex = -1
    var seekedTo: Long? = null
    var jumpedTo: Int? = null
    val removed = mutableListOf<Int>()

    override fun play(queue: List<Track>, startIndex: Int) {
        lastQueue = queue
        lastIndex = startIndex
    }

    override fun togglePlayPause() = Unit
    override fun skipToNext() = Unit
    override fun skipToPrevious() = Unit
    override fun seekTo(positionMs: Long) { seekedTo = positionMs }
    override fun skipToQueueItem(index: Int) { jumpedTo = index }
    override fun removeFromQueue(index: Int) { removed += index }
    override fun setShuffleEnabled(enabled: Boolean) { state.value = state.value.copy(shuffleEnabled = enabled) }
    override fun setRepeatMode(mode: RepeatMode) { state.value = state.value.copy(repeatMode = mode) }
}
