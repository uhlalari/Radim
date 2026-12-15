package com.uhlalari.radim

import com.uhlalari.radim.data.local.SampleCatalog
import com.uhlalari.radim.domain.model.PlayerState
import com.uhlalari.radim.domain.model.RepeatMode
import com.uhlalari.radim.presentation.player.PlayerAction
import com.uhlalari.radim.presentation.player.PlayerViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class PlayerViewModelTest {
    private val favorites = FakeFavorites()
    private val playlists = FakePlaylists()
    private val categories = FakeCategories()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private val playing = PlayerState(queue = SampleCatalog.tracks, currentIndex = 2, durationMs = 200_000)

    @Test
    fun repeatCyclesOffAllOneOff() {
        val player = FakePlayer()
        val viewModel = PlayerViewModel(player, favorites, playlists, categories)
        val seen = List(3) {
            viewModel.onAction(PlayerAction.CycleRepeat)
            player.state.value.repeatMode
        }
        assertEquals(listOf(RepeatMode.ALL, RepeatMode.ONE, RepeatMode.OFF), seen)
    }

    @Test
    fun shuffleToggles() {
        val player = FakePlayer()
        val viewModel = PlayerViewModel(player, favorites, playlists, categories)
        viewModel.onAction(PlayerAction.ToggleShuffle)
        assertTrue(player.state.value.shuffleEnabled)
        viewModel.onAction(PlayerAction.ToggleShuffle)
        assertEquals(false, player.state.value.shuffleEnabled)
    }

    @Test
    fun currentTrackIsNotRemovedFromQueue() {
        val player = FakePlayer(playing)
        val viewModel = PlayerViewModel(player, favorites, playlists, categories)
        viewModel.onAction(PlayerAction.RemoveQueueItem(2))
        viewModel.onAction(PlayerAction.RemoveQueueItem(5))
        assertEquals(listOf(5), player.removed)
    }

    @Test
    fun seekIsClampedToTrackDuration() {
        val player = FakePlayer(playing)
        val viewModel = PlayerViewModel(player, favorites, playlists, categories)
        viewModel.onAction(PlayerAction.SeekTo(999_999))
        assertEquals(200_000, player.seekedTo)
    }

    @Test
    fun tappingAQueueItemJumpsToIt() {
        val player = FakePlayer(playing)
        PlayerViewModel(player, favorites, playlists, categories).onAction(PlayerAction.PlayQueueItem(6))
        assertEquals(6, player.jumpedTo)
    }

    @Test
    fun favoriteTogglesForCurrentTrack() = runTest {
        val viewModel = PlayerViewModel(FakePlayer(playing), favorites, playlists, categories)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.extras.collect {} }

        viewModel.onAction(PlayerAction.ToggleFavorite)
        assertEquals(setOf("3"), favorites.ids.value)
        assertTrue(viewModel.extras.value.isFavorite)

        viewModel.onAction(PlayerAction.ToggleFavorite)
        assertEquals(emptySet(), favorites.ids.value)
    }

    @Test
    fun addToNewPlaylistCreatesItWithTheCurrentTrack() = runTest {
        val viewModel = PlayerViewModel(FakePlayer(playing), favorites, playlists, categories)
        viewModel.onAction(PlayerAction.AddToNewPlaylist("  Domingo  "))
        viewModel.onAction(PlayerAction.AddToNewPlaylist("   "))

        val created = playlists.playlists.value.single()
        assertEquals("Domingo", created.name)
        assertEquals(listOf("3"), created.trackIds)
    }

    @Test
    fun toggleCategoryAddsThenRemovesTheCurrentSong() = runTest {
        val viewModel = PlayerViewModel(FakePlayer(playing), favorites, playlists, categories)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.extras.collect {} }
        val funk = categories.create("Funk", "juliet")
        val current = playing.current!!.id

        viewModel.onAction(PlayerAction.ToggleCategory(funk))
        assertEquals(listOf(current), categories.categories.value.single().trackIds)

        viewModel.onAction(PlayerAction.ToggleCategory(funk))
        assertEquals(emptyList(), categories.categories.value.single().trackIds)
    }
}
