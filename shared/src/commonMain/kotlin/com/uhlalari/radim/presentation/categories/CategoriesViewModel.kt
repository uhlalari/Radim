package com.uhlalari.radim.presentation.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.uhlalari.radim.core.common.normalizedForSearch
import com.uhlalari.radim.domain.model.Track
import com.uhlalari.radim.domain.repository.CategoryRepository
import com.uhlalari.radim.domain.repository.MusicLibraryRepository
import com.uhlalari.radim.domain.repository.PlayerController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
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
    val categories: List<CategoryUi> = emptyList(),
    /** Todas as músicas, para arrastar até uma categoria. */
    val allTracks: List<Track> = emptyList(),
    val openCategory: CategoryUi? = null,
    val nowPlayingId: String? = null,
)

sealed interface CategoriesAction {
    data class Create(val name: String, val icon: String) : CategoriesAction
    data class Update(val categoryId: Long, val name: String, val icon: String) : CategoriesAction
    data class Delete(val categoryId: Long) : CategoriesAction
    data class Open(val categoryId: Long) : CategoriesAction
    data object Close : CategoriesAction
    /** Música solta em cima de uma categoria (arrastar e soltar) ou marcada na lista. */
    data class AddTracks(val categoryId: Long, val trackIds: List<String>) : CategoriesAction
    data class RemoveTrack(val categoryId: Long, val trackId: String) : CategoriesAction
    data class Play(val categoryId: Long, val shuffle: Boolean) : CategoriesAction
    data class PlayFrom(val tracks: List<Track>, val track: Track) : CategoriesAction
}

class CategoriesViewModel(
    library: MusicLibraryRepository,
    private val categories: CategoryRepository,
    private val player: PlayerController,
) : ViewModel() {

    private val openId = MutableStateFlow<Long?>(null)

    val state: StateFlow<CategoriesUiState> = combine(
        library.observeTracks(),
        categories.observeCategories(),
        openId,
        player.state,
    ) { tracks, all, open, playerState ->
        val byId = tracks.associateBy(Track::id)
        val uis = all.map { c -> CategoryUi(c.id, c.name, c.icon, c.trackIds.mapNotNull(byId::get)) }
        CategoriesUiState(
            categories = uis,
            allTracks = tracks.sortedBy { it.title.normalizedForSearch() },
            openCategory = uis.firstOrNull { it.id == open },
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
                if (openId.value == action.categoryId) openId.value = null
                categories.delete(action.categoryId)
            }
            is CategoriesAction.Open -> openId.value = action.categoryId
            CategoriesAction.Close -> openId.value = null
            is CategoriesAction.AddTracks -> viewModelScope.launch {
                val already = state.value.categories.firstOrNull { it.id == action.categoryId }
                    ?.tracks?.map(Track::id)?.toSet().orEmpty()
                action.trackIds.filterNot { it in already }.forEach { categories.addTrack(action.categoryId, it) }
            }
            is CategoriesAction.RemoveTrack -> viewModelScope.launch {
                categories.removeTrack(action.categoryId, action.trackId)
            }
            is CategoriesAction.Play -> {
                val tracks = state.value.categories.firstOrNull { it.id == action.categoryId }?.tracks.orEmpty()
                if (tracks.isNotEmpty()) {
                    player.setShuffleEnabled(action.shuffle)
                    player.play(tracks, if (action.shuffle) tracks.indices.random() else 0)
                }
            }
            is CategoriesAction.PlayFrom ->
                player.play(action.tracks, action.tracks.indexOf(action.track).coerceAtLeast(0))
        }
    }
}
