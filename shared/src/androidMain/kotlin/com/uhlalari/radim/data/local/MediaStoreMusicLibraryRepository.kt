package com.uhlalari.radim.data.local

import android.content.ContentUris
import android.content.Context
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import com.uhlalari.radim.data.repository.groupIntoAlbums
import com.uhlalari.radim.domain.model.Album
import com.uhlalari.radim.domain.model.MusicSourceType
import com.uhlalari.radim.domain.model.Track
import com.uhlalari.radim.domain.model.TrackAvailability
import com.uhlalari.radim.domain.repository.MusicLibraryRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * Lê as músicas do aparelho pelo MediaStore e relê sozinho quando a biblioteca muda.
 * Sem permissão de leitura, a consulta volta vazia (sem erro).
 */
class MediaStoreMusicLibraryRepository(
    context: Context,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
) : MusicLibraryRepository {

    private val resolver = context.applicationContext.contentResolver
    private val tracks = MutableStateFlow<List<Track>>(emptyList())

    private val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean) = refresh()
    }

    init {
        resolver.registerContentObserver(COLLECTION, true, observer)
        refresh()
    }

    override fun observeTracks(): StateFlow<List<Track>> = tracks.asStateFlow()

    override fun observeAlbums(): Flow<List<Album>> = tracks.map { it.groupIntoAlbums() }

    override fun refresh() {
        scope.launch { tracks.value = query() }
    }

    private fun query(): List<Track> {
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATE_ADDED,
        )
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0 AND ${MediaStore.Audio.Media.DURATION} >= ?"
        val args = arrayOf(MIN_DURATION_MS.toString())

        val cursor = try {
            resolver.query(COLLECTION, projection, selection, args, "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE")
        } catch (_: SecurityException) {
            null
        } ?: return emptyList()

        return cursor.use {
            val id = it.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val title = it.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artist = it.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val album = it.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val albumId = it.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            val duration = it.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val added = it.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)

            buildList {
                while (it.moveToNext()) {
                    val mediaId = it.getLong(id)
                    val album = it.getString(album)?.takeUnless { name -> name.isBlank() }
                    val albumKey = it.getLong(albumId)
                    add(
                        Track(
                            id = mediaId.toString(),
                            title = it.getString(title)?.takeUnless { name -> name.isBlank() } ?: "Sem título",
                            artist = it.getString(artist)
                                ?.takeUnless { name -> name.isBlank() || name == MediaStore.UNKNOWN_STRING }
                                ?: "Artista desconhecida",
                            album = album,
                            artworkUrl = ContentUris.withAppendedId(ALBUM_ART, albumKey).toString(),
                            durationMs = it.getLong(duration),
                            source = MusicSourceType.DEVICE,
                            availability = TrackAvailability.LOCAL_ONLY,
                            uri = ContentUris.withAppendedId(COLLECTION, mediaId).toString(),
                            albumId = albumKey.toString(),
                            addedAtEpochSeconds = it.getLong(added),
                        ),
                    )
                }
            }
        }
    }

    private companion object {
        val COLLECTION: Uri = MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        val ALBUM_ART: Uri = Uri.parse("content://media/external/audio/albumart")
        const val MIN_DURATION_MS = 10_000L
    }
}
