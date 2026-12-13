package com.uhlalari.radim.domain.model

enum class RepeatMode {
    OFF,
    ALL,
    ONE,
    ;

    /** Ordem do botão: desligado → repetir tudo → repetir uma → desligado. */
    fun next(): RepeatMode = when (this) {
        OFF -> ALL
        ALL -> ONE
        ONE -> OFF
    }
}

/** Uma faixa da fila com a posição dela na lista original (que o player usa para pular). */
data class QueueEntry(val index: Int, val track: Track)

data class PlayerState(
    val queue: List<Track> = emptyList(),
    val currentIndex: Int = -1,
    /** As próximas faixas na ordem em que vão tocar (já considerando o shuffle). */
    val upNext: List<QueueEntry> = emptyList(),
    val isPlaying: Boolean = false,
    val positionMs: Long = 0,
    val durationMs: Long = 0,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val hasNext: Boolean = false,
    val hasPrevious: Boolean = false,
) {
    val current: Track? get() = queue.getOrNull(currentIndex)
    val progress: Float
        get() = if (durationMs > 0) (positionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f
}
