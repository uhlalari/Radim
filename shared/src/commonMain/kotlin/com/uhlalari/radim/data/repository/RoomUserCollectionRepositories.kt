package com.uhlalari.radim.data.repository

import com.uhlalari.radim.data.local.db.CategoryEntity
import com.uhlalari.radim.data.local.db.FavoriteEntity
import com.uhlalari.radim.data.local.db.PlayEventEntity
import com.uhlalari.radim.data.local.db.PlaylistEntity
import com.uhlalari.radim.data.local.db.RadimDatabase
import com.uhlalari.radim.domain.model.Category
import com.uhlalari.radim.domain.model.Playlist
import com.uhlalari.radim.domain.repository.CategoryRepository
import com.uhlalari.radim.domain.repository.FavoritesRepository
import com.uhlalari.radim.domain.repository.HistoryRepository
import com.uhlalari.radim.domain.repository.PlaylistRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.time.Clock

class RoomFavoritesRepository(db: RadimDatabase) : FavoritesRepository {
    private val dao = db.favoriteDao()

    override fun observeFavoriteIds(): Flow<Set<String>> = dao.observeIds().map { it.toSet() }

    override suspend fun setFavorite(trackId: String, favorite: Boolean) {
        if (favorite) dao.insert(FavoriteEntity(trackId, Clock.System.now().toEpochMilliseconds()))
        else dao.delete(trackId)
    }
}

class RoomPlaylistRepository(db: RadimDatabase) : PlaylistRepository {
    private val dao = db.playlistDao()

    override fun observePlaylists(): Flow<List<Playlist>> = dao.observeRows().map { rows ->
        rows.groupBy { it.id }.map { (id, items) ->
            Playlist(id = id, name = items.first().name, trackIds = items.mapNotNull { it.trackId })
        }
    }

    override suspend fun create(name: String): Long =
        dao.insert(PlaylistEntity(name = name.trim(), createdAtEpochMs = Clock.System.now().toEpochMilliseconds()))

    override suspend fun rename(playlistId: Long, name: String) = dao.rename(playlistId, name.trim())

    override suspend fun delete(playlistId: Long) = dao.delete(playlistId)

    override suspend fun addTrack(playlistId: Long, trackId: String) = dao.appendTrack(playlistId, trackId)

    override suspend fun removeTrack(playlistId: Long, trackId: String) = dao.removeTrack(playlistId, trackId)
}

class RoomHistoryRepository(db: RadimDatabase) : HistoryRepository {
    private val dao = db.historyDao()

    override fun observeRecentlyPlayedIds(limit: Int): Flow<List<String>> = dao.observeRecentIds(limit)

    override suspend fun recordPlay(trackId: String, playedAtEpochMs: Long) =
        dao.insert(PlayEventEntity(trackId = trackId, playedAtEpochMs = playedAtEpochMs))
}

class RoomCategoryRepository(db: RadimDatabase) : CategoryRepository {
    private val dao = db.categoryDao()

    override fun observeCategories(): Flow<List<Category>> = dao.observeRows().map { rows ->
        rows.groupBy { it.id }.map { (id, items) ->
            val first = items.first()
            Category(id = id, name = first.name, icon = first.icon, trackIds = items.mapNotNull { it.trackId })
        }
    }

    override suspend fun create(name: String, icon: String): Long = dao.insert(
        CategoryEntity(name = name.trim(), icon = icon, createdAtEpochMs = Clock.System.now().toEpochMilliseconds()),
    )

    override suspend fun update(categoryId: Long, name: String, icon: String) = dao.update(categoryId, name.trim(), icon)

    override suspend fun delete(categoryId: Long) = dao.delete(categoryId)

    override suspend fun addTrack(categoryId: Long, trackId: String) = dao.appendTrack(categoryId, trackId)

    override suspend fun removeTrack(categoryId: Long, trackId: String) = dao.removeTrack(categoryId, trackId)
}
