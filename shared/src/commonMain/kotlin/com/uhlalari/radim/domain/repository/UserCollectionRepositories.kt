package com.uhlalari.radim.domain.repository

import com.uhlalari.radim.domain.model.Category
import com.uhlalari.radim.domain.model.Playlist
import kotlinx.coroutines.flow.Flow

/** O que é da pessoa (favoritas, playlists, histórico) e fica guardado no aparelho. */
interface FavoritesRepository {
    fun observeFavoriteIds(): Flow<Set<String>>
    suspend fun setFavorite(trackId: String, favorite: Boolean)
}

interface PlaylistRepository {
    fun observePlaylists(): Flow<List<Playlist>>
    suspend fun create(name: String): Long
    suspend fun rename(playlistId: Long, name: String)
    suspend fun delete(playlistId: Long)
    suspend fun addTrack(playlistId: Long, trackId: String)
    suspend fun removeTrack(playlistId: Long, trackId: String)
}

interface HistoryRepository {
    /** Músicas tocadas, da mais recente para a mais antiga, sem repetir. */
    fun observeRecentlyPlayedIds(limit: Int): Flow<List<String>>
    suspend fun recordPlay(trackId: String, playedAtEpochMs: Long)
}

interface CategoryRepository {
    fun observeCategories(): Flow<List<Category>>
    suspend fun create(name: String, icon: String): Long
    suspend fun update(categoryId: Long, name: String, icon: String)
    suspend fun delete(categoryId: Long)
    suspend fun addTrack(categoryId: Long, trackId: String)
    suspend fun removeTrack(categoryId: Long, trackId: String)
}
