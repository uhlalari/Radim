package com.uhlalari.radim.playback

import android.app.PendingIntent
import android.content.ContentResolver
import android.net.Uri
import android.provider.MediaStore
import android.util.Log
import android.content.Intent
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import com.uhlalari.radim.MainActivity

/**
 * Serviço de reprodução: segura o ExoPlayer e a MediaSession, mantém a música tocando
 * em segundo plano e publica a notificação com os controles.
 */
class RadimPlaybackService : MediaSessionService() {

    private var session: MediaSession? = null

    override fun onCreate() {
        super.onCreate()
        val player = ExoPlayer.Builder(this)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .build(),
                /* handleAudioFocus = */ true,
            )
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_LOCAL)
            .build()

        val openApp = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        session = MediaSession.Builder(this, player)
            .setSessionActivity(openApp)
            .setCallback(callback)
            .build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = session

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = session?.player
        if (player == null || !player.playWhenReady || player.mediaItemCount == 0) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        session?.run {
            player.release()
            release()
        }
        session = null
        super.onDestroy()
    }

    /**
     * Porteiro da sessão. O serviço precisa ser exportado (notificação, fone Bluetooth, relógio, carro),
     * mas isso não quer dizer que qualquer app instalado possa mandar no player.
     */
    private val callback = object : MediaSession.Callback {
        override fun onConnect(
            session: MediaSession,
            controller: MediaSession.ControllerInfo,
        ): MediaSession.ConnectionResult = if (isAllowed(session, controller)) {
            MediaSession.ConnectionResult.AcceptedResultBuilder(session).build()
        } else {
            Log.w(TAG, "Controle recusado: ${controller.packageName}")
            MediaSession.ConnectionResult.reject()
        }

        /** Reconstrói os itens a partir da URI do requestMetadata, aceitando só músicas da MediaStore. */
        override fun onAddMediaItems(
            mediaSession: MediaSession,
            controller: MediaSession.ControllerInfo,
            mediaItems: MutableList<MediaItem>,
        ): ListenableFuture<MutableList<MediaItem>> = Futures.immediateFuture(
            mediaItems.mapNotNull { item ->
                val uri = item.requestMetadata.mediaUri ?: item.localConfiguration?.uri
                if (uri != null && isMediaStoreUri(uri)) item.buildUpon().setUri(uri).build() else null
            }.toMutableList(),
        )
    }

    private fun isAllowed(session: MediaSession, controller: MediaSession.ControllerInfo): Boolean =
        controller.packageName == packageName || // o próprio Radim
            controller.isTrusted || // sistema: tela de bloqueio, Bluetooth, apps com permissão de controle de mídia
            session.isMediaNotificationController(controller) ||
            session.isAutomotiveController(controller) ||
            session.isAutoCompanionController(controller)

    private companion object {
        const val TAG = "RadimPlayback"

        /**
         * Só toca o que veio da biblioteca de mídia do aparelho (content://media/...).
         * Assim ninguém pede para o player abrir arquivo interno do app, link da internet ou caminho solto.
         */
        fun isMediaStoreUri(uri: Uri): Boolean =
            uri.scheme == ContentResolver.SCHEME_CONTENT && uri.authority == MediaStore.AUTHORITY
    }
}
