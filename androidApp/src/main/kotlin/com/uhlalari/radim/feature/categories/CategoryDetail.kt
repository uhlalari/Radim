package com.uhlalari.radim.feature.categories

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.uhlalari.radim.designsystem.component.CategoryIcon
import com.uhlalari.radim.designsystem.component.GlassSurface
import com.uhlalari.radim.domain.model.Track
import com.uhlalari.radim.feature.collection.CollectionDetail
import com.uhlalari.radim.presentation.categories.CategoriesAction
import com.uhlalari.radim.presentation.categories.CategoriesUiState

@Composable
fun CategoryDetail(
    categoryId: Long,
    state: CategoriesUiState,
    onAction: (CategoriesAction) -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues,
) {
    val category = state.category(categoryId)
    // Apagada (ou ainda não carregada depois de o app voltar do segundo plano).
    if (category == null) {
        if (!state.isLoading) LaunchedEffect(Unit) { onBack() }
        return
    }
    var editing by rememberSaveable { mutableStateOf(false) }
    var adding by rememberSaveable { mutableStateOf(false) }

    CollectionDetail(
        title = category.name,
        kindLabel = "Categoria",
        tracks = category.tracks,
        nowPlayingId = state.nowPlayingId,
        emptyMessage = "Ainda vazia. Arraste músicas até esta categoria na aba Categorias, toque em Adicionar músicas " +
            "ou use o botão Adicionar a… na tela Tocando agora.",
        removeLabel = "Tirar da categoria",
        onBack = onBack,
        onPlay = { shuffle -> onAction(CategoriesAction.Play(category.id, shuffle)) },
        onPlayFrom = { onAction(CategoriesAction.PlayFrom(category.tracks, it)) },
        onRemove = { onAction(CategoriesAction.RemoveTrack(category.id, it.id)) },
        contentPadding = contentPadding,
        artwork = {
            GlassSurface(shape = CircleShape) {
                Box(Modifier.size(140.dp), contentAlignment = Alignment.Center) { CategoryIcon(category.icon, size = 84.dp) }
            }
        },
        topActions = {
            IconButton(onClick = { editing = true }) { Icon(Icons.Rounded.Edit, contentDescription = "Editar categoria") }
            IconButton(onClick = {
                // Sem diálogo de confirmação: apaga na hora e o Snackbar oferece "Desfazer".
                onAction(CategoriesAction.Delete(category.id))
                onBack()
            }) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Apagar categoria")
            }
        },
        extraAction = {
            OutlinedButton(onClick = { adding = true }) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Text("Adicionar músicas", modifier = Modifier.padding(start = 6.dp))
            }
        },
    )

    if (adding) {
        AddSongsSheet(
            allTracks = state.allTracks,
            alreadyInCategory = category.tracks.map(Track::id).toSet(),
            onConfirm = { onAction(CategoriesAction.AddTracks(category.id, it)) },
            onDismiss = { adding = false },
        )
    }
    if (editing) {
        CategoryEditorDialog(
            title = "Editar categoria",
            initialName = category.name,
            initialIcon = category.icon,
            onConfirm = { name, icon ->
                onAction(CategoriesAction.Update(category.id, name, icon))
                editing = false
            },
            onDismiss = { editing = false },
        )
    }
}
