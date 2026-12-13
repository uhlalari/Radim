package com.uhlalari.radim

import com.uhlalari.radim.data.local.SampleCatalog
import com.uhlalari.radim.domain.model.PlayerState
import com.uhlalari.radim.domain.model.RepeatMode
import com.uhlalari.radim.presentation.player.PlayerAction
import com.uhlalari.radim.presentation.player.PlayerViewModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PlayerViewModelTest {
    private val playing = PlayerState(queue = SampleCatalog.tracks, currentIndex = 2, durationMs = 200_000)

    @Test
    fun repeatCyclesOffAllOneOff() {
        val player = FakePlayer()
        val viewModel = PlayerViewModel(player)
        val seen = List(3) {
            viewModel.onAction(PlayerAction.CycleRepeat)
            player.state.value.repeatMode
        }
        assertEquals(listOf(RepeatMode.ALL, RepeatMode.ONE, RepeatMode.OFF), seen)
    }

    @Test
    fun shuffleToggles() {
        val player = FakePlayer()
        val viewModel = PlayerViewModel(player)
        viewModel.onAction(PlayerAction.ToggleShuffle)
        assertTrue(player.state.value.shuffleEnabled)
        viewModel.onAction(PlayerAction.ToggleShuffle)
        assertEquals(false, player.state.value.shuffleEnabled)
    }

    @Test
    fun currentTrackIsNotRemovedFromQueue() {
        val player = FakePlayer(playing)
        val viewModel = PlayerViewModel(player)
        viewModel.onAction(PlayerAction.RemoveQueueItem(2))
        viewModel.onAction(PlayerAction.RemoveQueueItem(5))
        assertEquals(listOf(5), player.removed)
    }

    @Test
    fun seekIsClampedToTrackDuration() {
        val player = FakePlayer(playing)
        val viewModel = PlayerViewModel(player)
        viewModel.onAction(PlayerAction.SeekTo(999_999))
        assertEquals(200_000, player.seekedTo)
    }

    @Test
    fun tappingAQueueItemJumpsToIt() {
        val player = FakePlayer(playing)
        PlayerViewModel(player).onAction(PlayerAction.PlayQueueItem(6))
        assertEquals(6, player.jumpedTo)
    }
}
