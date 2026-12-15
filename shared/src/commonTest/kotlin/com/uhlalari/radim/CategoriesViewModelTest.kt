package com.uhlalari.radim

import com.uhlalari.radim.data.repository.SampleMusicLibraryRepository
import com.uhlalari.radim.domain.model.Track
import com.uhlalari.radim.presentation.categories.CategoriesAction
import com.uhlalari.radim.presentation.categories.CategoriesViewModel
import com.uhlalari.radim.presentation.common.UndoMessage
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
class CategoriesViewModelTest {
    private val repo = FakeCategories()
    private val player = FakePlayer()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun kotlinx.coroutines.test.TestScope.viewModel() =
        CategoriesViewModel(SampleMusicLibraryRepository(), repo, player).also { vm ->
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }
        }

    @Test
    fun droppingTheSameSongTwiceKeepsItOnce() = runTest {
        val vm = viewModel()
        vm.onAction(CategoriesAction.Create("Funk", "juliet"))
        val funk = vm.state.value.categories.single()

        vm.onAction(CategoriesAction.AddTracks(funk.id, listOf("3")))
        vm.onAction(CategoriesAction.AddTracks(funk.id, listOf("3", "5")))

        assertEquals(listOf("3", "5"), vm.state.value.categories.single().tracks.map(Track::id))
    }

    @Test
    fun blankNameDoesNotCreate() = runTest {
        val vm = viewModel()
        vm.onAction(CategoriesAction.Create("   ", "💗"))
        assertTrue(vm.state.value.categories.isEmpty())
    }

    @Test
    fun playingACategoryPlaysItsSongsInOrder() = runTest {
        val vm = viewModel()
        vm.onAction(CategoriesAction.Create("Treino", "🏋️"))
        val id = vm.state.value.categories.single().id
        vm.onAction(CategoriesAction.AddTracks(id, listOf("7", "2")))

        vm.onAction(CategoriesAction.Play(id, shuffle = false))

        assertEquals(listOf("7", "2"), player.lastQueue.map(Track::id))
        assertEquals(0, player.lastIndex)
    }

    @Test
    fun deletingCanBeUndoneWithSongsInTheSameOrder() = runTest {
        val vm = viewModel()
        val messages = mutableListOf<UndoMessage<CategoriesAction>>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.undoMessages.collect { messages += it } }
        vm.onAction(CategoriesAction.Create("Lo-fi", "🌙"))
        val id = vm.state.value.categories.single().id
        vm.onAction(CategoriesAction.AddTracks(id, listOf("3", "1", "2")))

        vm.onAction(CategoriesAction.Delete(id))
        assertTrue(vm.state.value.categories.isEmpty())
        assertEquals("Categoria \"Lo-fi\" apagada", messages.single().text)

        vm.onAction(messages.single().undo)
        val back = vm.state.value.categories.single()
        assertEquals(id, back.id)
        assertEquals(listOf("3", "1", "2"), back.tracks.map(Track::id))
    }

    @Test
    fun removedSongGoesBackToItsPlaceOnUndo() = runTest {
        val vm = viewModel()
        val messages = mutableListOf<UndoMessage<CategoriesAction>>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.undoMessages.collect { messages += it } }
        vm.onAction(CategoriesAction.Create("Pop", "🎤"))
        val id = vm.state.value.categories.single().id
        vm.onAction(CategoriesAction.AddTracks(id, listOf("1", "2", "3")))

        vm.onAction(CategoriesAction.RemoveTrack(id, "2"))
        assertEquals(listOf("1", "3"), vm.state.value.category(id)!!.tracks.map(Track::id))

        vm.onAction(messages.single().undo)
        assertEquals(listOf("1", "2", "3"), vm.state.value.category(id)!!.tracks.map(Track::id))
    }
}
