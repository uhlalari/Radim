package com.uhlalari.radim.feature.categories

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.uhlalari.radim.designsystem.component.AlbumArt
import com.uhlalari.radim.designsystem.component.artSeed
import com.uhlalari.radim.designsystem.component.CategoryIcon
import com.uhlalari.radim.designsystem.component.CategorySuggestions
import com.uhlalari.radim.designsystem.component.GlassSurface
import com.uhlalari.radim.designsystem.component.TrackRow
import com.uhlalari.radim.designsystem.theme.LocalReducedMotion
import com.uhlalari.radim.domain.model.Track
import com.uhlalari.radim.feature.library.LibraryAccessCard
import com.uhlalari.radim.presentation.categories.CategoriesAction
import com.uhlalari.radim.presentation.categories.CategoriesUiState
import com.uhlalari.radim.presentation.categories.CategoryUi
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun CategoriesScreen(
    state: CategoriesUiState,
    hasPermission: Boolean,
    onRequestPermission: () -> Unit,
    onAction: (CategoriesAction) -> Unit,
    onOpenCategory: (Long) -> Unit,
    contentPadding: PaddingValues,
) {
    var creating by rememberSaveable { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current
    val reducedMotion = LocalReducedMotion.current
    val scope = rememberCoroutineScope()

    // Arrastar e soltar: posição do dedo (na tela) e onde cada bolha de categoria está.
    var dragging by remember { mutableStateOf<Track?>(null) }
    var dragPosition by remember { mutableStateOf(Offset.Zero) }
    var screenOrigin by remember { mutableStateOf(Offset.Zero) }
    val targets = remember { mutableStateMapOf<Long, Rect>() }
    fun targetUnderFinger(): Long? = targets.entries.firstOrNull { (_, rect) -> rect.contains(dragPosition) }?.key
    val hovered = if (dragging != null) targetUnderFinger() else null
    val bounces = remember { mutableStateMapOf<Long, Animatable<Float, *>>() }

    fun drop() {
        val track = dragging ?: return
        // Calcula na hora de soltar: o gesto guarda funções antigas, então nada de valores congelados.
        val target = targetUnderFinger()
        dragging = null
        if (target != null) {
            onAction(CategoriesAction.AddTracks(target, listOf(track.id)))
            haptics.performHapticFeedback(HapticFeedbackType.Confirm)
            if (!reducedMotion) scope.launch {
                val bounce = bounces.getOrPut(target) { Animatable(1f) }
                bounce.snapTo(1.25f)
                bounce.animateTo(1f)
            }
        }
    }

    Box(Modifier.fillMaxSize().onGloballyPositioned { screenOrigin = it.positionInRoot() }) {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = contentPadding, userScrollEnabled = dragging == null) {
            item { Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars)) }
            item {
                Text(
                    "Categorias",
                    style = MaterialTheme.typography.displaySmall,
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 4.dp),
                )
                Text(
                    if (state.categories.isEmpty()) {
                        "Categorias são etiquetas: separe por estilo ou momento, e uma música pode estar em várias."
                    } else {
                        "Segure uma música e arraste até uma categoria."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 24.dp),
                )
            }

            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(state.categories, key = CategoryUi::id) { category ->
                        val bounce = bounces[category.id]?.value ?: 1f
                        CategoryBubble(
                            category = category,
                            highlighted = hovered == category.id,
                            dragActive = dragging != null,
                            extraScale = bounce,
                            onClick = { onOpenCategory(category.id) },
                            modifier = Modifier.onGloballyPositioned { targets[category.id] = it.boundsInRoot() },
                        )
                    }
                    item(key = "new") { NewCategoryBubble(onClick = { creating = true }) }
                }
            }

            val existing = state.categories.map { it.name.lowercase() }.toSet()
            val suggestions = CategorySuggestions.filterNot { (name, _) -> name.lowercase() in existing }
            if (suggestions.isNotEmpty()) {
                item {
                    Text("Sugestões", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(horizontal = 24.dp))
                }
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(suggestions, key = { it.first }) { (name, icon) ->
                            AssistChip(
                                onClick = { onAction(CategoriesAction.Create(name, icon)) },
                                label = { Text(name) },
                                leadingIcon = { CategoryIcon(icon, size = 20.dp) },
                            )
                        }
                    }
                }
            }

            if (!hasPermission) {
                item { LibraryAccessCard(onRequestPermission, Modifier.padding(20.dp)) }
            } else if (state.categories.isNotEmpty()) {
                item {
                    Text(
                        "Suas músicas",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 8.dp),
                    )
                }
                items(state.allTracks, key = Track::id) { track ->
                    DraggableTrackRow(
                        track = track,
                        categories = state.categories,
                        onAddTo = { categoryId -> onAction(CategoriesAction.AddTracks(categoryId, listOf(track.id))) },
                        isCurrent = track.id == state.nowPlayingId,
                        isBeingDragged = dragging?.id == track.id,
                        onClick = { onAction(CategoriesAction.PlayFrom(state.allTracks, track)) },
                        onDragStart = { start ->
                            dragging = track
                            dragPosition = start
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        },
                        onDrag = { delta -> dragPosition += delta },
                        onDragEnd = ::drop,
                        onDragCancel = { dragging = null },
                    )
                }
            }
        }

        // O "fantasminha" da música acompanhando o dedo.
        dragging?.let { track ->
            val local = dragPosition - screenOrigin
            GlassSurface(
                shape = RoundedCornerShape(24.dp),
                floating = true,
                modifier = Modifier
                    .offset { IntOffset((local.x - 60.dp.toPx()).roundToInt(), (local.y - 96.dp.toPx()).roundToInt()) }
                    .widthIn(max = 240.dp),
            ) {
                Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AlbumArt(seed = track.artSeed, artworkUrl = track.artworkUrl, size = 40.dp, shape = CircleShape)
                    Text(track.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }

    if (creating) {
        CategoryEditorDialog(
            title = "Nova categoria",
            onConfirm = { name, icon ->
                onAction(CategoriesAction.Create(name, icon))
                creating = false
            },
            onDismiss = { creating = false },
        )
    }
}

@Composable
private fun CategoryBubble(
    category: CategoryUi,
    highlighted: Boolean,
    dragActive: Boolean,
    extraScale: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scale by animateFloatAsState(
        targetValue = when {
            highlighted -> 1.18f
            dragActive -> 1.05f
            else -> 1f
        },
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "bubble",
    )
    Column(
        modifier
            .widthIn(max = 88.dp)
            .clickable(interactionSource = null, indication = null, onClick = onClick, onClickLabel = "Abrir categoria")
            .semantics(mergeDescendants = true) { role = Role.Button },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            shape = CircleShape,
            color = if (highlighted) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface.copy(alpha = 0.45f),
            border = BorderStroke(
                if (highlighted) 2.dp else 1.dp,
                if (highlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
            ),
            modifier = Modifier.size(76.dp).scale(scale * extraScale),
        ) {
            Box(contentAlignment = Alignment.Center) { CategoryIcon(category.icon, size = 40.dp) }
        }
        Text(
            category.name,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp),
        )
        Text(
            if (category.tracks.size == 1) "1 música" else "${category.tracks.size} músicas",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun NewCategoryBubble(onClick: () -> Unit) {
    Column(
        Modifier
            .clickable(onClick = onClick)
            .semantics(mergeDescendants = true) { role = Role.Button },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.25f),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)),
            modifier = Modifier.size(76.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Add, contentDescription = "Nova categoria", tint = MaterialTheme.colorScheme.primary)
            }
        }
        // O ícone já diz "Nova categoria"; o texto curto é só visual.
        Text("Nova", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 8.dp).clearAndSetSemantics { })
    }
}

@Composable
private fun DraggableTrackRow(
    track: Track,
    categories: List<CategoryUi>,
    onAddTo: (Long) -> Unit,
    isCurrent: Boolean,
    isBeingDragged: Boolean,
    onClick: () -> Unit,
    onDragStart: (Offset) -> Unit,
    onDrag: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
) {
    var origin by remember { mutableStateOf(Offset.Zero) }
    val start by rememberUpdatedState(onDragStart)
    val move by rememberUpdatedState(onDrag)
    val end by rememberUpdatedState(onDragEnd)
    val cancel by rememberUpdatedState(onDragCancel)
    Row(
        Modifier
            .padding(horizontal = 12.dp)
            .onGloballyPositioned { origin = it.positionInRoot() }
            .pointerInput(track.id) {
                detectDragGesturesAfterLongPress(
                    onDragStart = { start(origin + it) },
                    onDrag = { change, amount ->
                        change.consume()
                        move(amount)
                    },
                    onDragEnd = { end() },
                    onDragCancel = { cancel() },
                )
            }
            .scale(if (isBeingDragged) 0.97f else 1f),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TrackRow(
            track = track,
            isCurrent = isCurrent,
            onClick = onClick,
            // Arrastar não funciona com leitor de tela: as mesmas ações ficam no menu de ações do TalkBack,
            // no mesmo elemento que recebe o foco (a música).
            modifier = Modifier
                .weight(1f)
                .semantics {
                    customActions = categories.map { category ->
                        CustomAccessibilityAction("Adicionar a ${category.name}") {
                            onAddTo(category.id)
                            true
                        }
                    }
                },
        )
        Icon(
            Icons.Rounded.DragIndicator,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.padding(end = 8.dp),
        )
    }
}
