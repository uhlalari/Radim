package com.uhlalari.radim.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {
    @Query("SELECT trackId FROM favorites ORDER BY addedAtEpochMs DESC")
    fun observeIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE trackId = :trackId")
    suspend fun delete(trackId: String)
}

data class PlaylistRow(val id: Long, val name: String, val trackId: String?)

@Dao
interface PlaylistDao {
    @Query(
        """
        SELECT p.id AS id, p.name AS name, t.trackId AS trackId
        FROM playlists p LEFT JOIN playlist_tracks t ON t.playlistId = p.id
        ORDER BY p.id DESC, t.position ASC
        """,
    )
    fun observeRows(): Flow<List<PlaylistRow>>

    @Insert
    suspend fun insert(playlist: PlaylistEntity): Long

    @Query("UPDATE playlists SET name = :name WHERE id = :playlistId")
    suspend fun rename(playlistId: Long, name: String)

    @Query("DELETE FROM playlists WHERE id = :playlistId")
    suspend fun delete(playlistId: Long)

    @Query("SELECT COALESCE(MAX(position), -1) + 1 FROM playlist_tracks WHERE playlistId = :playlistId")
    suspend fun nextPosition(playlistId: Long): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTrack(track: PlaylistTrackEntity)

    @Transaction
    suspend fun appendTrack(playlistId: Long, trackId: String) {
        insertTrack(PlaylistTrackEntity(playlistId, trackId, nextPosition(playlistId)))
    }

    @Query("DELETE FROM playlist_tracks WHERE playlistId = :playlistId AND trackId = :trackId")
    suspend fun removeTrack(playlistId: Long, trackId: String)

    @Query("SELECT * FROM playlists WHERE id = :playlistId")
    suspend fun get(playlistId: Long): PlaylistEntity?

    @Query("SELECT trackId FROM playlist_tracks WHERE playlistId = :playlistId ORDER BY position ASC")
    suspend fun trackIds(playlistId: Long): List<String>

    @Query("SELECT position FROM playlist_tracks WHERE playlistId = :playlistId AND trackId = :trackId")
    suspend fun position(playlistId: Long, trackId: String): Int?

    @Transaction
    suspend fun takeTrack(playlistId: Long, trackId: String): Int? =
        position(playlistId, trackId).also { removeTrack(playlistId, trackId) }

    @Transaction
    suspend fun snapshotAndDelete(playlistId: Long): Pair<PlaylistEntity, List<String>>? {
        val entity = get(playlistId) ?: return null
        val tracks = trackIds(playlistId)
        delete(playlistId)
        return entity to tracks
    }

    @Transaction
    suspend fun restore(playlist: PlaylistEntity, trackIds: List<String>) {
        insert(playlist)
        trackIds.forEachIndexed { index, trackId -> insertTrack(PlaylistTrackEntity(playlist.id, trackId, index)) }
    }
}

@Dao
interface HistoryDao {
    @Query(
        """
        SELECT trackId FROM play_history
        GROUP BY trackId
        ORDER BY MAX(playedAtEpochMs) DESC
        LIMIT :limit
        """,
    )
    fun observeRecentIds(limit: Int): Flow<List<String>>

    @Insert
    suspend fun insert(event: PlayEventEntity)

    @Query(
        """
        DELETE FROM play_history
        WHERE playedAtEpochMs < :olderThanEpochMs
           OR id NOT IN (SELECT id FROM play_history ORDER BY playedAtEpochMs DESC, id DESC LIMIT :keep)
        """,
    )
    suspend fun prune(olderThanEpochMs: Long, keep: Int)

    @Query("SELECT COUNT(*) FROM play_history")
    suspend fun count(): Int

    @Transaction
    suspend fun insertAndPrune(event: PlayEventEntity, olderThanEpochMs: Long, keep: Int) {
        insert(event)
        prune(olderThanEpochMs, keep)
    }
}

data class CategoryRow(val id: Long, val name: String, val icon: String, val trackId: String?)

@Dao
interface CategoryDao {
    @Query(
        """
        SELECT c.id AS id, c.name AS name, c.icon AS icon, t.trackId AS trackId
        FROM categories c LEFT JOIN category_tracks t ON t.categoryId = c.id
        ORDER BY c.id ASC, t.position ASC
        """,
    )
    fun observeRows(): Flow<List<CategoryRow>>

    @Insert
    suspend fun insert(category: CategoryEntity): Long

    @Query("UPDATE categories SET name = :name, icon = :icon WHERE id = :categoryId")
    suspend fun update(categoryId: Long, name: String, icon: String)

    @Query("DELETE FROM categories WHERE id = :categoryId")
    suspend fun delete(categoryId: Long)

    @Query("SELECT COALESCE(MAX(position), -1) + 1 FROM category_tracks WHERE categoryId = :categoryId")
    suspend fun nextPosition(categoryId: Long): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTrack(track: CategoryTrackEntity)

    @Transaction
    suspend fun appendTrack(categoryId: Long, trackId: String) {
        insertTrack(CategoryTrackEntity(categoryId, trackId, nextPosition(categoryId)))
    }

    @Query("DELETE FROM category_tracks WHERE categoryId = :categoryId AND trackId = :trackId")
    suspend fun removeTrack(categoryId: Long, trackId: String)

    @Query("SELECT * FROM categories WHERE id = :categoryId")
    suspend fun get(categoryId: Long): CategoryEntity?

    @Query("SELECT trackId FROM category_tracks WHERE categoryId = :categoryId ORDER BY position ASC")
    suspend fun trackIds(categoryId: Long): List<String>

    @Query("SELECT position FROM category_tracks WHERE categoryId = :categoryId AND trackId = :trackId")
    suspend fun position(categoryId: Long, trackId: String): Int?

    @Transaction
    suspend fun takeTrack(categoryId: Long, trackId: String): Int? =
        position(categoryId, trackId).also { removeTrack(categoryId, trackId) }

    @Transaction
    suspend fun snapshotAndDelete(categoryId: Long): Pair<CategoryEntity, List<String>>? {
        val entity = get(categoryId) ?: return null
        val tracks = trackIds(categoryId)
        delete(categoryId)
        return entity to tracks
    }

    @Transaction
    suspend fun restore(category: CategoryEntity, trackIds: List<String>) {
        insert(category)
        trackIds.forEachIndexed { index, trackId -> insertTrack(CategoryTrackEntity(category.id, trackId, index)) }
    }
}
