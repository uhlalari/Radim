package com.uhlalari.radim

import com.uhlalari.radim.data.local.SampleCatalog
import com.uhlalari.radim.domain.model.PlayerState
import com.uhlalari.radim.domain.usecase.RecordPlaybackHistoryUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.CoroutineScope
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class RecordPlaybackHistoryUseCaseTest {
    @Test
    fun recordsEachNewTrackOnceEvenWhenProgressUpdates() = runTest {
        val player = FakePlayer()
        val history = FakeHistory()
        var clock = 0L
        val job = RecordPlaybackHistoryUseCase(player, history) { ++clock }
            .start(CoroutineScope(UnconfinedTestDispatcher(testScheduler)))

        val queue = SampleCatalog.tracks
        player.state.value = PlayerState(queue = queue, currentIndex = 0)
        player.state.value = player.state.value.copy(positionMs = 500) // só progresso: não grava
        player.state.value = player.state.value.copy(currentIndex = 1)

        assertEquals(listOf("1", "2"), history.plays.value.map { it.first })
        job.cancel()
    }
}
