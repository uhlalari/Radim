package com.uhlalari.radim

import com.uhlalari.radim.core.common.formatDuration
import com.uhlalari.radim.data.local.SampleCatalog
import com.uhlalari.radim.domain.usecase.SearchTracksUseCase
import kotlin.test.Test
import kotlin.test.assertEquals

class SearchTracksUseCaseTest {
    private val search = SearchTracksUseCase()
    private val tracks = SampleCatalog.tracks

    @Test
    fun emptyQueryReturnsEverything() {
        assertEquals(tracks, search(tracks, "   "))
    }

    @Test
    fun ignoresAccentsAndCase() {
        val result = search(tracks, "petalas NEON")
        assertEquals(listOf("Pétalas de Neon"), result.map { it.title })
    }

    @Test
    fun matchesArtistAndAlbum() {
        assertEquals(2, search(tracks, "clara pixel").size)
        assertEquals(2, search(tracks, "céu de fita").size)
    }

    @Test
    fun formatsDuration() {
        assertEquals("3:34", 214_000L.formatDuration())
        assertEquals("0:05", 5_000L.formatDuration())
    }
}
