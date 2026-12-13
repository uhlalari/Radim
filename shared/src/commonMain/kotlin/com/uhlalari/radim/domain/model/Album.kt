package com.uhlalari.radim.domain.model

data class Album(
    val id: String,
    val title: String,
    val artist: String,
    val artworkUrl: String?,
    val trackIds: List<String>,
)
