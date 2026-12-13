package com.uhlalari.radim.domain.usecase

import com.uhlalari.radim.core.common.normalizedForSearch
import com.uhlalari.radim.domain.model.Track

class SearchTracksUseCase {
    operator fun invoke(tracks: List<Track>, query: String): List<Track> {
        val terms = query.normalizedForSearch().split(' ').filter { it.isNotBlank() }
        if (terms.isEmpty()) return tracks
        return tracks.filter { track ->
            val haystack = listOfNotNull(track.title, track.artist, track.album)
                .joinToString(" ")
                .normalizedForSearch()
            terms.all { it in haystack }
        }
    }
}
