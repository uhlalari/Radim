package com.uhlalari.radim.domain.usecase

import com.uhlalari.radim.domain.repository.HistoryRepository
import com.uhlalari.radim.domain.repository.PlayerController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlin.time.Clock

/** Anota no histórico cada música que passa a tocar. */
class RecordPlaybackHistoryUseCase(
    private val player: PlayerController,
    private val history: HistoryRepository,
    private val now: () -> Long = { Clock.System.now().toEpochMilliseconds() },
) {
    fun start(scope: CoroutineScope): Job = scope.launch {
        player.state
            .map { it.current?.id }
            .distinctUntilChanged()
            .filterNotNull()
            .collect { history.recordPlay(it, now()) }
    }
}
