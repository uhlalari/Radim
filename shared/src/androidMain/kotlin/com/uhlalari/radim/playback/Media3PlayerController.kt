package com.uhlalari.radim.playback

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.uhlalari.radim.domain.model.MusicSourceType
import com.uhlalari.radim.domain.model.PlayerState
import com.uhlalari.radim.domain.model.QueueEntry
import com.uhlalari.radim.domain.model.RepeatMode
import com.uhlalari.radim.domain.model.Track
import com.uhlalari.radim.domain.model.TrackAvailability
import com.uhlalari.radim.domain.repository.PlayerController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Fala com o MediaSessionService do app por um MediaController do Media3.
 * O áudio toca no serviço, então continua em segundo plano e aparece na notificação.
 */
class Media3PlayerController(
    context: Context,
    serviceComponent: ComponentName,
) : PlayerController {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _state = MutableStateFlow(PlayerState())
    override val state: StateFlow<PlayerState> = _state.asStateFlow()

    private var controller: MediaController? = null
    private val pending = mutableListOf<(MediaController) -> Unit>()
    private var queue: List<Track> = emptyList()
    private var progressJob: Job? = null

    private val listener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) = publish(player)
    }

    init {
        val token = SessionToken(appContext, serviceComponent)
        val future = MediaController.Builder(appContext, token).buildAsync()
        future.addListener(
            {
                val connected = runCatching { future.get() }.getOrNull() ?: return@addListener
                controller = connected
                connected.addListener(listener)
                pending.forEach { it(connected) }
                pending.clear()
                publish(connected)
            },
            appContext.mainExecutor,
        )
    }

    override fun play(queue: List<Track>, startIndex: Int) {
        val playable = queue.filter { it.uri != null }
        if (playable.isEmpty()) return
        val start = playable.indexOf(queue.getOrNull(startIndex)).coerceAtLeast(0)
        this.queue = playable
        withController {
            it.setMediaItems(playable.map(Track::toMediaItem), start, 0L)
            it.prepare()
            it.play()
        }
    }

    override fun togglePlayPause() = withController {
        if (it.isPlaying) it.pause() else it.play()
    }

    override fun skipToNext() = withController { it.seekToNextMediaItem() }

    override fun skipToPrevious() = withController { it.seekToPrevious() }

    override fun seekTo(positionMs: Long) = withController { it.seekTo(positionMs) }

    override fun skipToQueueItem(index: Int) = withController {
        if (index in 0 until it.mediaItemCount) {
            it.seekTo(index, 0L)
            it.play()
        }
    }

    override fun removeFromQueue(index: Int) = withController {
        if (index in 0 until it.mediaItemCount) {
            queue = queue.filterIndexed { i, _ -> i != index }
            it.removeMediaItem(index)
        }
    }

    override fun setShuffleEnabled(enabled: Boolean) = withController { it.shuffleModeEnabled = enabled }

    override fun setRepeatMode(mode: RepeatMode) = withController {
        it.repeatMode = when (mode) {
            RepeatMode.OFF -> Player.REPEAT_MODE_OFF
            RepeatMode.ALL -> Player.REPEAT_MODE_ALL
            RepeatMode.ONE -> Player.REPEAT_MODE_ONE
        }
    }

    private fun withController(action: (MediaController) -> Unit) {
        controller?.let(action) ?: pending.add(action)
    }

    private fun publish(player: Player) {
        // Se o app foi reaberto com música tocando, reconstrói a fila a partir do player.
        if (queue.size != player.mediaItemCount) {
            queue = (0 until player.mediaItemCount).map { player.getMediaItemAt(it).toTrack() }
        }
        val currentIndex = if (player.mediaItemCount == 0) -1 else player.currentMediaItemIndex
        _state.value = PlayerState(
            queue = queue,
            currentIndex = currentIndex,
            upNext = player.upNextIndices(currentIndex).mapNotNull { i -> queue.getOrNull(i)?.let { QueueEntry(i, it) } },
            isPlaying = player.isPlaying,
            positionMs = player.currentPosition.coerceAtLeast(0),
            durationMs = player.duration.takeIf { it > 0 } ?: queue.getOrNull(currentIndex)?.durationMs ?: 0,
            shuffleEnabled = player.shuffleModeEnabled,
            repeatMode = when (player.repeatMode) {
                Player.REPEAT_MODE_ONE -> RepeatMode.ONE
                Player.REPEAT_MODE_ALL -> RepeatMode.ALL
                else -> RepeatMode.OFF
            },
            hasNext = player.hasNextMediaItem(),
            hasPrevious = player.mediaItemCount > 0,
        )
        if (player.isPlaying) startProgressUpdates(player) else progressJob?.cancel()
    }

    private fun startProgressUpdates(player: Player) {
        if (progressJob?.isActive == true) return
        progressJob = scope.launch {
            while (isActive) {
                _state.value = _state.value.copy(positionMs = player.currentPosition.coerceAtLeast(0))
                delay(PROGRESS_INTERVAL_MS)
            }
        }
    }

    private companion object {
        const val PROGRESS_INTERVAL_MS = 500L
    }
}

/** Segue a ordem real de reprodução (com shuffle, se ligado), sem dar a volta na fila. */
private fun Player.upNextIndices(from: Int): List<Int> {
    val timeline = currentTimeline
    if (from < 0 || timeline.isEmpty) return emptyList()
    return generateSequence(timeline.getNextWindowIndex(from, Player.REPEAT_MODE_OFF, shuffleModeEnabled)) { i ->
        timeline.getNextWindowIndex(i, Player.REPEAT_MODE_OFF, shuffleModeEnabled)
    }.takeWhile { it != C.INDEX_UNSET }.toList()
}

private fun Track.toMediaItem(): MediaItem {
    val mediaUri = Uri.parse(requireNotNull(uri))
    return MediaItem.Builder()
        .setMediaId(id)
        .setUri(mediaUri)
        // A URI viaja no requestMetadata para o serviço reconstruir o item do lado dele.
        .setRequestMetadata(MediaItem.RequestMetadata.Builder().setMediaUri(mediaUri).build())
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setTitle(title)
                .setArtist(artist)
                .setAlbumTitle(album)
                .setArtworkUri(artworkUrl?.let(Uri::parse))
                .build(),
        )
        .build()
}

private fun MediaItem.toTrack(): Track = Track(
    id = mediaId,
    title = mediaMetadata.title?.toString() ?: "Sem título",
    artist = mediaMetadata.artist?.toString() ?: "Artista desconhecida",
    album = mediaMetadata.albumTitle?.toString(),
    artworkUrl = mediaMetadata.artworkUri?.toString(),
    durationMs = 0,
    source = MusicSourceType.DEVICE,
    availability = TrackAvailability.LOCAL_ONLY,
    uri = requestMetadata.mediaUri?.toString(),
)
