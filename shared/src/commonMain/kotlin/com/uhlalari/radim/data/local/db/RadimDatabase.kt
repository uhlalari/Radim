package com.uhlalari.radim.data.local.db

import androidx.room.AutoMigration
import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor

@Database(
    entities = [
        FavoriteEntity::class,
        PlaylistEntity::class,
        PlaylistTrackEntity::class,
        PlayEventEntity::class,
        CategoryEntity::class,
        CategoryTrackEntity::class,
    ],
    version = 2,
    // v2: categorias. Tabelas novas apenas, então o Room migra sozinho sem perder nada.
    autoMigrations = [AutoMigration(from = 1, to = 2)],
)
@ConstructedBy(RadimDatabaseConstructor::class)
abstract class RadimDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao
    abstract fun playlistDao(): PlaylistDao
    abstract fun historyDao(): HistoryDao
    abstract fun categoryDao(): CategoryDao
}

// O Room gera a implementação para cada plataforma.
@Suppress("KotlinNoActualForExpect")
expect object RadimDatabaseConstructor : RoomDatabaseConstructor<RadimDatabase> {
    override fun initialize(): RadimDatabase
}
