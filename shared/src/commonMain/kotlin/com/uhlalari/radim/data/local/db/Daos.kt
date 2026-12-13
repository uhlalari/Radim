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
        ORDER BY p.createdAtEpochMs DESC, t.position ASC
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
}
