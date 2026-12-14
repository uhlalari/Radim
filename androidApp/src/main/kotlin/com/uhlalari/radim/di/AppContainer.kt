package com.uhlalari.radim.di

import android.content.ComponentName
import android.content.Context
import com.uhlalari.radim.data.local.MediaStoreMusicLibraryRepository
import com.uhlalari.radim.data.local.db.createRadimDatabase
import com.uhlalari.radim.data.repository.RoomCategoryRepository
import com.uhlalari.radim.data.repository.RoomFavoritesRepository
import com.uhlalari.radim.data.repository.RoomHistoryRepository
import com.uhlalari.radim.data.repository.RoomPlaylistRepository
import com.uhlalari.radim.domain.repository.CategoryRepository
import com.uhlalari.radim.domain.repository.FavoritesRepository
import com.uhlalari.radim.domain.repository.HistoryRepository
import com.uhlalari.radim.domain.repository.MusicLibraryRepository
import com.uhlalari.radim.domain.repository.PlayerController
import com.uhlalari.radim.domain.repository.PlaylistRepository
import com.uhlalari.radim.domain.usecase.RecordPlaybackHistoryUseCase
import com.uhlalari.radim.playback.Media3PlayerController
import com.uhlalari.radim.playback.RadimPlaybackService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/** Injeção de dependências manual: simples enquanto o app é pequeno. */
class AppContainer(context: Context) {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val database by lazy { createRadimDatabase(context) }

    val libraryRepository: MusicLibraryRepository = MediaStoreMusicLibraryRepository(context)
    val favoritesRepository: FavoritesRepository by lazy { RoomFavoritesRepository(database) }
    val playlistRepository: PlaylistRepository by lazy { RoomPlaylistRepository(database) }
    val historyRepository: HistoryRepository by lazy { RoomHistoryRepository(database) }
    val categoryRepository: CategoryRepository by lazy { RoomCategoryRepository(database) }

    val playerController: PlayerController by lazy {
        Media3PlayerController(context, ComponentName(context, RadimPlaybackService::class.java)).also { player ->
            RecordPlaybackHistoryUseCase(player, historyRepository).start(appScope)
        }
    }
}
