package com.uhlalari.radim.data.local

import com.uhlalari.radim.domain.model.Album
import com.uhlalari.radim.domain.model.MusicSourceType
import com.uhlalari.radim.domain.model.Track
import com.uhlalari.radim.domain.model.TrackAvailability

/**
 * Catálogo de exemplo para desenhar as telas antes da integração com o MediaStore.
 * Nomes fictícios.
 */
object SampleCatalog {

    val tracks: List<Track> = listOf(
        track("1", "Pétalas de Neon", "Lua Vitral", "Jardim Digital", 214_000),
        track("2", "Cápsula do Tempo", "Lua Vitral", "Jardim Digital", 189_000),
        track("3", "Brilho de Vidro", "Mel & Órbita", "Frequência Rosa", 242_000, TrackAvailability.DOWNLOADED),
        track("4", "Domingo em Câmera Lenta", "Mel & Órbita", "Frequência Rosa", 201_000),
        track("5", "Algodão Doce Elétrico", "Clara Pixel", "Sinal Suave", 176_000, TrackAvailability.LOCAL_ONLY),
        track("6", "Coração em Alta Fidelidade", "Clara Pixel", "Sinal Suave", 228_000),
        track("7", "Lilás às Três", "Noite Morna", "Céu de Fita", 255_000, TrackAvailability.DOWNLOADED),
        track("8", "Satélite Gentil", "Noite Morna", "Céu de Fita", 197_000),
    )

    val albums: List<Album> = tracks
        .groupBy { it.album }
        .mapNotNull { (title, items) ->
            title?.let {
                Album(
                    id = it.lowercase().replace(' ', '-'),
                    title = it,
                    artist = items.first().artist,
                    artworkUrl = null,
                    trackIds = items.map(Track::id),
                )
            }
        }

    private fun track(
        id: String,
        title: String,
        artist: String,
        album: String,
        durationMs: Long,
        availability: TrackAvailability = TrackAvailability.ONLINE,
    ) = Track(
        id = id,
        title = title,
        artist = artist,
        album = album,
        artworkUrl = null,
        durationMs = durationMs,
        source = if (availability == TrackAvailability.LOCAL_ONLY) MusicSourceType.DEVICE else MusicSourceType.AUTHORIZED_PROVIDER,
        availability = availability,
    )
}
