package com.uhlalari.radim.data.local.db

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor

@Database(
    entities = [FavoriteEntity::class, PlaylistEntity::class, PlaylistTrackEntity::class, PlayEventEntity::class],
    version = 1,
)
@ConstructedBy(RadimDatabaseConstructor::class)
abstract class RadimDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao
    abstract fun playlistDao(): PlaylistDao
    abstract fun historyDao(): HistoryDao
}

// O Room gera a implementação para cada plataforma.
@Suppress("KotlinNoActualForExpect")
expect object RadimDatabaseConstructor : RoomDatabaseConstructor<RadimDatabase> {
    override fun initialize(): RadimDatabase
}
