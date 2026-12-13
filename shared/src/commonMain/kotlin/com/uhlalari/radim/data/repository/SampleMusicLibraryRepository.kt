package com.uhlalari.radim.data.repository

import com.uhlalari.radim.data.local.SampleCatalog
import com.uhlalari.radim.domain.model.Album
import com.uhlalari.radim.domain.model.Track
import com.uhlalari.radim.domain.repository.MusicLibraryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class SampleMusicLibraryRepository : MusicLibraryRepository {
    override fun observeTracks(): Flow<List<Track>> = flowOf(SampleCatalog.tracks)
    override fun observeAlbums(): Flow<List<Album>> = flowOf(SampleCatalog.albums)
}
