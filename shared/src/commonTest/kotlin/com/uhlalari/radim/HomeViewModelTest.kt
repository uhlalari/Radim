package com.uhlalari.radim

import com.uhlalari.radim.data.local.SampleCatalog
import com.uhlalari.radim.data.repository.SampleMusicLibraryRepository
import com.uhlalari.radim.domain.model.Track
import com.uhlalari.radim.presentation.home.HomeAction
import com.uhlalari.radim.presentation.home.HomeViewModel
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

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    private val player = FakePlayer()
    private val history = FakeHistory()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun clickingASearchResultPlaysTheResultsFromThatTrack() = runTest {
        val viewModel = HomeViewModel(SampleMusicLibraryRepository(), player, history)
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
        val viewModel = HomeViewModel(SampleMusicLibraryRepository(), player, history)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }

        val album = viewModel.state.value.albums.first()
        viewModel.onAction(HomeAction.AlbumClicked(album.id))

        assertEquals(album.trackIds, player.lastQueue.map(Track::id))
        assertEquals(0, player.lastIndex)
    }

    @Test
    fun recentlyPlayedComesFromHistoryNewestFirst() = runTest {
        history.recordPlay("3", 100)
        history.recordPlay("1", 200)
        history.recordPlay("3", 300)
        val viewModel = HomeViewModel(SampleMusicLibraryRepository(), player, history)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }

        assertEquals(listOf("3", "1"), viewModel.state.value.recentlyPlayed.map(Track::id))
    }

    @Test
    fun albumsAreGroupedFromTracks() {
        assertEquals(4, SampleCatalog.albums.size)
        assertEquals("Lua Vitral", SampleCatalog.albums.first().artist)
    }
}
