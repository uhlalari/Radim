package com.uhlalari.radim

import com.uhlalari.radim.data.local.SampleCatalog
import com.uhlalari.radim.data.repository.SampleMusicLibraryRepository
import com.uhlalari.radim.domain.model.PlayerState
import com.uhlalari.radim.domain.model.Track
import com.uhlalari.radim.domain.repository.PlayerController
import com.uhlalari.radim.presentation.home.HomeAction
import com.uhlalari.radim.presentation.home.HomeViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

private class FakePlayer : PlayerController {
    override val state: StateFlow<PlayerState> = MutableStateFlow(PlayerState())
    var lastQueue: List<Track> = emptyList()
    var lastIndex = -1

    override fun play(queue: List<Track>, startIndex: Int) {
        lastQueue = queue
        lastIndex = startIndex
    }

    override fun togglePlayPause() = Unit
    override fun skipToNext() = Unit
    override fun skipToPrevious() = Unit
    override fun seekTo(positionMs: Long) = Unit
}

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    private val player = FakePlayer()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun clickingASearchResultPlaysTheResultsFromThatTrack() = runTest {
        val viewModel = HomeViewModel(SampleMusicLibraryRepository(), player)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }

        viewModel.onAction(HomeAction.QueryChanged("noite morna"))
        val results = viewModel.state.value.tracks
        assertEquals(2, results.size)

        viewModel.onAction(HomeAction.TrackClicked(results[1]))
        assertEquals(results, player.lastQueue)
        assertEquals(1, player.lastIndex)
    }

    @Test
    fun clickingAnAlbumPlaysItsTracksFromTheStart() = runTest {
        val viewModel = HomeViewModel(SampleMusicLibraryRepository(), player)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }

        val album = viewModel.state.value.albums.first()
        viewModel.onAction(HomeAction.AlbumClicked(album.id))

        assertEquals(album.trackIds, player.lastQueue.map(Track::id))
        assertEquals(0, player.lastIndex)
    }

    @Test
    fun albumsAreGroupedFromTracks() {
        assertEquals(4, SampleCatalog.albums.size)
        assertEquals("Lua Vitral", SampleCatalog.albums.first().artist)
    }
}
