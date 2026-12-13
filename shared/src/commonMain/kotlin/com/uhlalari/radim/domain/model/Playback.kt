package com.uhlalari.radim.domain.model

enum class RepeatMode { OFF, ONE, ALL }

data class PlaybackQueue(
    val tracks: List<Track> = emptyList(),
    val currentIndex: Int = -1,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
) {
    val current: Track? get() = tracks.getOrNull(currentIndex)
}
