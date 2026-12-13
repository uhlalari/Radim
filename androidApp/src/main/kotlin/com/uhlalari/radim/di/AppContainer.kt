package com.uhlalari.radim.di

import android.content.ComponentName
import android.content.Context
import com.uhlalari.radim.data.local.MediaStoreMusicLibraryRepository
import com.uhlalari.radim.domain.repository.MusicLibraryRepository
import com.uhlalari.radim.domain.repository.PlayerController
import com.uhlalari.radim.playback.Media3PlayerController
import com.uhlalari.radim.playback.RadimPlaybackService

/** Injeção de dependências manual: simples enquanto o app é pequeno. */
class AppContainer(context: Context) {
    val libraryRepository: MusicLibraryRepository = MediaStoreMusicLibraryRepository(context)

    val playerController: PlayerController by lazy {
        Media3PlayerController(context, ComponentName(context, RadimPlaybackService::class.java))
    }
}
