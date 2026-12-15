package com.uhlalari.radim.presentation.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.uhlalari.radim.core.common.normalizedForSearch
import com.uhlalari.radim.domain.model.Category
import com.uhlalari.radim.domain.model.Track
import com.uhlalari.radim.domain.repository.CategoryRepository
import com.uhlalari.radim.domain.repository.MusicLibraryRepository
import com.uhlalari.radim.domain.repository.PlayerController
import com.uhlalari.radim.presentation.common.UndoMessage
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CategoryUi(
    val id: Long,
    val name: String,
    val icon: String,
    /** Só as músicas que ainda existem no aparelho, na ordem em que entraram. */
    val tracks: List<Track>,
)

data class CategoriesUiState(
    val isLoading: Boolean = true,
    val categories: List<CategoryUi> = emptyList(),
    /** Todas as músicas, para arrastar até uma categoria. */
    val allTracks: List<Track> = emptyList(),
    val nowPlayingId: String? = null,
) {
    fun category(id: Long): CategoryUi? = categories.firstOrNull { it.id == id }
}

sealed interface CategoriesAction {
    data class Create(val name: String, val icon: String) : CategoriesAction
    data class Update(val categoryId: Long, val name: String, val icon: String) : CategoriesAction
    data class Delete(val categoryId: Long) : CategoriesAction
    /** Música solta em cima de uma categoria (arrastar e soltar), marcada na lista ou pela acessibilidade. */
    data class AddTracks(val categoryId: Long, val trackIds: List<String>) : CategoriesAction
    data class RemoveTrack(val categoryId: Long, val trackId: String) : CategoriesAction
    data class Play(val categoryId: Long, val shuffle: Boolean) : CategoriesAction
    data class PlayFrom(val tracks: List<Track>, val track: Track) : CategoriesAction

    /** Vindas do "Desfazer". */
    data class Restore(val category: Category) : CategoriesAction
    data class RestoreTrack(val categoryId: Long, val trackId: String, val position: Int) : CategoriesAction
}

class CategoriesViewModel(
    library: MusicLibraryRepository,
    private val categories: CategoryRepository,
    private val player: PlayerController,
) : ViewModel() {

    private val undoChannel = Channel<UndoMessage<CategoriesAction>>(Channel.BUFFERED)

    /** Avisos com "Desfazer" para a tela mostrar uma vez cada. */
    val undoMessages: Flow<UndoMessage<CategoriesAction>> = undoChannel.receiveAsFlow()

    val state: StateFlow<CategoriesUiState> = combine(
        library.observeTracks(),
        categories.observeCategories(),
        player.state,
    ) { tracks, all, playerState ->
        val byId = tracks.associateBy(Track::id)
        CategoriesUiState(
            isLoading = false,
            categories = all.map { c -> CategoryUi(c.id, c.name, c.icon, c.trackIds.mapNotNull(byId::get)) },
            allTracks = tracks.sortedBy { it.title.normalizedForSearch() },
            nowPlayingId = playerState.current?.id,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CategoriesUiState())

    fun onAction(action: CategoriesAction) {
        when (action) {
            is CategoriesAction.Create -> action.name.trim().takeIf { it.isNotEmpty() }?.let { name ->
                viewModelScope.launch { categories.create(name, action.icon) }
            }
            is CategoriesAction.Update -> action.name.trim().takeIf { it.isNotEmpty() }?.let { name ->
                viewModelScope.launch { categories.update(action.categoryId, name, action.icon) }
            }
            is CategoriesAction.Delete -> viewModelScope.launch {
                categories.delete(action.categoryId)?.let { removed ->
                    undoChannel.send(UndoMessage("Categoria \"${removed.name}\" apagada", CategoriesAction.Restore(removed)))
                }
            }
            is CategoriesAction.AddTracks -> viewModelScope.launch {
                val already = state.value.category(action.categoryId)?.tracks?.map(Track::id)?.toSet().orEmpty()
                action.trackIds.filterNot { it in already }.forEach { categories.addTrack(action.categoryId, it) }
            }
            is CategoriesAction.RemoveTrack -> viewModelScope.launch {
                val name = state.value.category(action.categoryId)?.name
                categories.removeTrack(action.categoryId, action.trackId)?.let { position ->
                    undoChannel.send(
                        UndoMessage(
                            if (name != null) "Música tirada de $name" else "Música tirada da categoria",
                            CategoriesAction.RestoreTrack(action.categoryId, action.trackId, position),
                        ),
                    )
                }
            }
            is CategoriesAction.Play -> {
                val tracks = state.value.category(action.categoryId)?.tracks.orEmpty()
                if (tracks.isNotEmpty()) {
                    player.setShuffleEnabled(action.shuffle)
                    player.play(tracks, if (action.shuffle) tracks.indices.random() else 0)
                }
            }
            is CategoriesAction.PlayFrom ->
                player.play(action.tracks, action.tracks.indexOf(action.track).coerceAtLeast(0))
            is CategoriesAction.Restore -> viewModelScope.launch { categories.restore(action.category) }
            is CategoriesAction.RestoreTrack -> viewModelScope.launch {
                categories.addTrack(action.categoryId, action.trackId, action.position)
            }
        }
    }
}
