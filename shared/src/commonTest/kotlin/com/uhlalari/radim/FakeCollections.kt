package com.uhlalari.radim

import com.uhlalari.radim.domain.model.Playlist
import com.uhlalari.radim.domain.repository.FavoritesRepository
import com.uhlalari.radim.domain.repository.HistoryRepository
import com.uhlalari.radim.domain.repository.PlaylistRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeFavorites : FavoritesRepository {
    val ids = MutableStateFlow<Set<String>>(emptySet())
    override fun observeFavoriteIds(): Flow<Set<String>> = ids
    override suspend fun setFavorite(trackId: String, favorite: Boolean) {
        ids.value = if (favorite) ids.value + trackId else ids.value - trackId
    }
}

class FakePlaylists : PlaylistRepository {
    val playlists = MutableStateFlow<List<Playlist>>(emptyList())
    private var nextId = 1L
    override fun observePlaylists(): Flow<List<Playlist>> = playlists
    override suspend fun create(name: String): Long {
        val id = nextId++
        playlists.value = playlists.value + Playlist(id, name, emptyList())
        return id
    }
    override suspend fun rename(playlistId: Long, name: String) = update(playlistId) { it.copy(name = name) }
    override suspend fun delete(playlistId: Long) { playlists.value = playlists.value.filterNot { it.id == playlistId } }
    override suspend fun addTrack(playlistId: Long, trackId: String) =
        update(playlistId) { if (trackId in it.trackIds) it else it.copy(trackIds = it.trackIds + trackId) }
    override suspend fun removeTrack(playlistId: Long, trackId: String) =
        update(playlistId) { it.copy(trackIds = it.trackIds - trackId) }

    private fun update(id: Long, change: (Playlist) -> Playlist) {
        playlists.value = playlists.value.map { if (it.id == id) change(it) else it }
    }
}

class FakeHistory : HistoryRepository {
    val plays = MutableStateFlow<List<Pair<String, Long>>>(emptyList())
    override fun observeRecentlyPlayedIds(limit: Int): Flow<List<String>> =
        plays.map { events -> events.sortedByDescending { it.second }.map { it.first }.distinct().take(limit) }
    override suspend fun recordPlay(trackId: String, playedAtEpochMs: Long) {
        plays.value = plays.value + (trackId to playedAtEpochMs)
    }
}

class FakeCategories : com.uhlalari.radim.domain.repository.CategoryRepository {
    val categories = MutableStateFlow<List<com.uhlalari.radim.domain.model.Category>>(emptyList())
    private var nextId = 1L
    override fun observeCategories(): Flow<List<com.uhlalari.radim.domain.model.Category>> = categories
    override suspend fun create(name: String, icon: String): Long {
        val id = nextId++
        categories.value = categories.value + com.uhlalari.radim.domain.model.Category(id, name, icon, emptyList())
        return id
    }
    override suspend fun update(categoryId: Long, name: String, icon: String) =
        change(categoryId) { it.copy(name = name, icon = icon) }
    override suspend fun delete(categoryId: Long) { categories.value = categories.value.filterNot { it.id == categoryId } }
    override suspend fun addTrack(categoryId: Long, trackId: String) =
        change(categoryId) { if (trackId in it.trackIds) it else it.copy(trackIds = it.trackIds + trackId) }
    override suspend fun removeTrack(categoryId: Long, trackId: String) =
        change(categoryId) { it.copy(trackIds = it.trackIds - trackId) }

    private fun change(id: Long, block: (com.uhlalari.radim.domain.model.Category) -> com.uhlalari.radim.domain.model.Category) {
        categories.value = categories.value.map { if (it.id == id) block(it) else it }
    }
}
