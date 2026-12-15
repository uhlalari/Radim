package com.uhlalari.radim

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.uhlalari.radim.data.local.SampleCatalog
import com.uhlalari.radim.designsystem.theme.RadimTheme
import com.uhlalari.radim.feature.categories.CategoriesScreen
import com.uhlalari.radim.feature.categories.CategoryEditorDialog
import com.uhlalari.radim.feature.collection.CollectionDetail
import com.uhlalari.radim.presentation.categories.CategoriesAction
import com.uhlalari.radim.presentation.categories.CategoriesUiState
import com.uhlalari.radim.presentation.categories.CategoryUi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CategoriesUiTest {
    @get:Rule
    val compose = createComposeRule()

    private val tracks = SampleCatalog.tracks.take(3)
    private val state = CategoriesUiState(
        isLoading = false,
        categories = listOf(
            CategoryUi(1, "Funk", "juliet", emptyList()),
            CategoryUi(2, "Pop", "🎤", listOf(tracks[0])),
        ),
        allTracks = tracks,
    )

    @Test
    fun screenReaderCanAddSongToCategoryWithoutDragging() {
        val actions = mutableListOf<CategoriesAction>()
        compose.setContent {
            RadimTheme {
                CategoriesScreen(state, hasPermission = true, onRequestPermission = {}, onAction = { actions += it },
                    onOpenCategory = {}, contentPadding = PaddingValues())
            }
        }
        val title = tracks[1].title
        val row = compose.onNode(
            hasText(title, substring = true) and SemanticsMatcher("tem ações de acessibilidade") {
                it.config.getOrNull(SemanticsActions.CustomActions)?.isNotEmpty() == true
            },
        )
        val custom = row.fetchSemanticsNode().config[SemanticsActions.CustomActions]
        assertEquals(listOf("Adicionar a Funk", "Adicionar a Pop"), custom.map { it.label })

        compose.runOnIdle { custom.first().action() }
        assertEquals(CategoriesAction.AddTracks(1, listOf(tracks[1].id)), actions.single())
    }

    @Test
    fun bubbleIsOneButtonWithNameAndCount() {
        var opened: Long? = null
        compose.setContent {
            RadimTheme {
                CategoriesScreen(state, hasPermission = true, onRequestPermission = {}, onAction = {},
                    onOpenCategory = { opened = it }, contentPadding = PaddingValues())
            }
        }
        compose.onNode(hasText("Pop") and hasText("1 música")).performClick()
        assertEquals(2L, opened)
    }

    @Test
    fun editorNeedsANameAndDescribesIcons() {
        var saved: Pair<String, String>? = null
        compose.setContent {
            RadimTheme { CategoryEditorDialog(title = "Nova categoria", onConfirm = { n, i -> saved = n to i }, onDismiss = {}) }
        }
        compose.onNodeWithText("Salvar").assertIsNotEnabled()
        compose.onNodeWithContentDescription("Lua").performClick()
        compose.onNodeWithText("Ex.: Funk, Treino, Chuva").performTextInput("Noite")
        compose.onNodeWithText("Salvar").assertIsEnabled().performClick()
        assertEquals("Noite" to "🌙", saved)
        compose.onNodeWithContentDescription("Óculos Juliet").assertExists()
    }

    @Test
    fun removeButtonSaysWhichSong() {
        val removed = mutableListOf<String>()
        compose.setContent {
            RadimTheme {
                CollectionDetail(
                    title = "Viagem", kindLabel = "Playlist", tracks = tracks, nowPlayingId = null,
                    emptyMessage = "", removeLabel = "Tirar da playlist", onBack = {}, onPlay = {},
                    onPlayFrom = {}, onRemove = { removed += it.id }, contentPadding = PaddingValues(), artwork = {},
                )
            }
        }
        compose.onNodeWithContentDescription("Tirar da playlist: ${tracks[2].title}").performClick()
        assertEquals(listOf(tracks[2].id), removed)
        assertTrue(removed.isNotEmpty())
    }
}
