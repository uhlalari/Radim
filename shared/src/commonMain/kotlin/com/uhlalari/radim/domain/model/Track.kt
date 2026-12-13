package com.uhlalari.radim.domain.model

data class Track(
    val id: String,
    val title: String,
    val artist: String,
    val album: String?,
    val artworkUrl: String?,
    val durationMs: Long,
    val source: MusicSourceType,
    val availability: TrackAvailability,
    /** Endereço tocável (ex.: content:// do MediaStore). Nulo quando ainda não há arquivo. */
    val uri: String? = null,
    val albumId: String? = null,
    val addedAtEpochSeconds: Long = 0,
)

enum class TrackAvailability {
    ONLINE,
    DOWNLOADED,
    LOCAL_ONLY,
}

enum class MusicSourceType {
    DEVICE,
    IMPORTED_FILE,
    AUTHORIZED_PROVIDER,
}
