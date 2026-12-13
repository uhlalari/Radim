package com.uhlalari.radim.data.repository

import com.uhlalari.radim.domain.model.Album
import com.uhlalari.radim.domain.model.Track

/** Agrupa faixas em álbuns, mantendo a ordem em que cada álbum aparece pela primeira vez. */
fun List<Track>.groupIntoAlbums(): List<Album> =
    filter { it.album != null }
        .groupBy { it.albumId ?: it.album!! }
        .map { (id, items) ->
            val first = items.first()
            Album(
                id = id,
                title = first.album!!,
                artist = items.map(Track::artist).distinct().singleOrNull() ?: "Vários artistas",
                artworkUrl = items.firstNotNullOfOrNull(Track::artworkUrl),
                trackIds = items.map(Track::id),
            )
        }
