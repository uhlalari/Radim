package com.uhlalari.radim.domain.model

data class Playlist(
    val id: Long,
    val name: String,
    /** Na ordem da playlist. Pode citar músicas que já não estão no aparelho. */
    val trackIds: List<String>,
)
