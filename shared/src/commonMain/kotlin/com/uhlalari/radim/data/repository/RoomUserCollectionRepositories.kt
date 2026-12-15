package com.uhlalari.radim.data.repository

import com.uhlalari.radim.data.local.db.CategoryEntity
import com.uhlalari.radim.data.local.db.CategoryTrackEntity
import com.uhlalari.radim.data.local.db.FavoriteEntity
import com.uhlalari.radim.data.local.db.PlayEventEntity
import com.uhlalari.radim.data.local.db.PlaylistEntity
import com.uhlalari.radim.data.local.db.PlaylistTrackEntity
import com.uhlalari.radim.data.local.db.RadimDatabase
import com.uhlalari.radim.domain.model.Category
import com.uhlalari.radim.domain.model.Playlist
import com.uhlalari.radim.domain.repository.CategoryRepository
import com.uhlalari.radim.domain.repository.FavoritesRepository
import com.uhlalari.radim.domain.repository.HistoryPolicy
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

    override suspend fun delete(playlistId: Long): Playlist? =
        dao.snapshotAndDelete(playlistId)?.let { (entity, tracks) -> Playlist(entity.id, entity.name, tracks) }

    override suspend fun restore(playlist: Playlist) = dao.restore(
        PlaylistEntity(id = playlist.id, name = playlist.name, createdAtEpochMs = Clock.System.now().toEpochMilliseconds()),
        playlist.trackIds,
    )

    override suspend fun addTrack(playlistId: Long, trackId: String, position: Int?) =
        if (position == null) dao.appendTrack(playlistId, trackId)
        else dao.insertTrack(PlaylistTrackEntity(playlistId, trackId, position))

    override suspend fun removeTrack(playlistId: Long, trackId: String): Int? = dao.takeTrack(playlistId, trackId)
}

class RoomHistoryRepository(db: RadimDatabase) : HistoryRepository {
    private val dao = db.historyDao()

    override fun observeRecentlyPlayedIds(limit: Int): Flow<List<String>> = dao.observeRecentIds(limit)

    override suspend fun recordPlay(trackId: String, playedAtEpochMs: Long) = dao.insertAndPrune(
        PlayEventEntity(trackId = trackId, playedAtEpochMs = playedAtEpochMs),
        olderThanEpochMs = playedAtEpochMs - HistoryPolicy.MAX_AGE_MS,
        keep = HistoryPolicy.MAX_EVENTS,
    )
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

    override suspend fun delete(categoryId: Long): Category? =
        dao.snapshotAndDelete(categoryId)?.let { (entity, tracks) -> Category(entity.id, entity.name, entity.icon, tracks) }

    override suspend fun restore(category: Category) = dao.restore(
        CategoryEntity(
            id = category.id,
            name = category.name,
            icon = category.icon,
            createdAtEpochMs = Clock.System.now().toEpochMilliseconds(),
        ),
        category.trackIds,
    )

    override suspend fun addTrack(categoryId: Long, trackId: String, position: Int?) =
        if (position == null) dao.appendTrack(categoryId, trackId)
        else dao.insertTrack(CategoryTrackEntity(categoryId, trackId, position))

    override suspend fun removeTrack(categoryId: Long, trackId: String): Int? = dao.takeTrack(categoryId, trackId)
}
