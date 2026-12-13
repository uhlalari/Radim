package com.uhlalari.radim.domain.repository

import com.uhlalari.radim.domain.model.Album
import com.uhlalari.radim.domain.model.Track
import kotlinx.coroutines.flow.Flow

interface MusicLibraryRepository {
    fun observeTracks(): Flow<List<Track>>
    fun observeAlbums(): Flow<List<Album>>
}
