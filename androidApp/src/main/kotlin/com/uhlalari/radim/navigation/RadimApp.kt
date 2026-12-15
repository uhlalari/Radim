package com.uhlalari.radim.navigation

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import androidx.window.core.layout.WindowSizeClass
import com.uhlalari.radim.designsystem.component.GlassSurface
import com.uhlalari.radim.designsystem.component.LocalRadimHaze
import com.uhlalari.radim.designsystem.component.MiniPlayer
import com.uhlalari.radim.designsystem.component.RadimBackground
import com.uhlalari.radim.di.AppContainer
import com.uhlalari.radim.feature.categories.CategoriesScreen
import com.uhlalari.radim.feature.categories.CategoryDetail
import com.uhlalari.radim.feature.home.HomeScreen
import com.uhlalari.radim.feature.library.LibraryScreen
import com.uhlalari.radim.feature.library.PlaylistDetailScreen
import com.uhlalari.radim.feature.nowplaying.NowPlayingScreen
import com.uhlalari.radim.presentation.categories.CategoriesAction
import com.uhlalari.radim.presentation.categories.CategoriesViewModel
import com.uhlalari.radim.presentation.common.UndoMessage
import com.uhlalari.radim.presentation.home.HomeAction
import com.uhlalari.radim.presentation.home.HomeViewModel
import com.uhlalari.radim.presentation.library.LibraryAction
import com.uhlalari.radim.presentation.library.LibraryViewModel
import com.uhlalari.radim.presentation.player.PlayerAction
import com.uhlalari.radim.presentation.player.PlayerViewModel
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.blur.materials.HazeMaterials
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

@Composable
fun RadimApp(container: AppContainer) {
    val homeViewModel = viewModel { HomeViewModel(container.libraryRepository, container.playerController, container.historyRepository) }
    val libraryViewModel = viewModel {
        LibraryViewModel(container.libraryRepository, container.playerController, container.favoritesRepository, container.playlistRepository)
    }
    val categoriesViewModel = viewModel {
        CategoriesViewModel(container.libraryRepository, container.categoryRepository, container.playerController)
    }
    val playerViewModel = viewModel {
        PlayerViewModel(container.playerController, container.favoritesRepository, container.playlistRepository, container.categoryRepository)
    }

    val homeState by homeViewModel.state.collectAsStateWithLifecycle()
    val libraryState by libraryViewModel.state.collectAsStateWithLifecycle()
    val categoriesState by categoriesViewModel.state.collectAsStateWithLifecycle()
    val playerState by playerViewModel.state.collectAsStateWithLifecycle()
    val nowPlayingExtras by playerViewModel.extras.collectAsStateWithLifecycle()
    val permission = rememberLibraryPermission(onGranted = libraryViewModel::refresh)

    val backStack = rememberNavBackStack(HomeRoute)
    val currentTab = (backStack.lastOrNull() as? RadimRoute)?.tab ?: RadimDestination.HOME
    var showNowPlaying by rememberSaveable { mutableStateOf(false) }
    val nowPlaying = playerState.current

    // Tela larga (tablet, celular deitado, dobrável aberto): menu vira trilho na lateral.
    val wide = currentWindowAdaptiveInfo().windowSizeClass
        .isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND)

    val snackbar = remember { SnackbarHostState() }
    UndoSnackbars(snackbar, categoriesViewModel.undoMessages, categoriesViewModel::onAction)
    UndoSnackbars(snackbar, libraryViewModel.undoMessages, libraryViewModel::onAction)

    val hazeState = rememberHazeState()
    val density = LocalDensity.current
    // Altura real do que flutua embaixo (mini player + menu), medida na tela, para nada ficar escondido.
    var floatingHeightPx by remember { mutableIntStateOf(0) }
    var railWidthPx by remember { mutableIntStateOf(0) }
    val bottomInset = with(density) { floatingHeightPx.toDp() } + 16.dp
    val startInset = if (wide) with(density) { railWidthPx.toDp() } else 0.dp
    val padding = PaddingValues(start = startInset, bottom = bottomInset)

    // Tocar uma música já abre a tela cheia; ao voltar, fica o mini player.
    val onHomeAction: (HomeAction) -> Unit = { action ->
        homeViewModel.onAction(action)
        if (action !is HomeAction.QueryChanged) showNowPlaying = true
    }
    val onCategoriesAction: (CategoriesAction) -> Unit = { action ->
        categoriesViewModel.onAction(action)
        if (action is CategoriesAction.Play || action is CategoriesAction.PlayFrom) showNowPlaying = true
    }
    val onLibraryAction: (LibraryAction) -> Unit = { action ->
        libraryViewModel.onAction(action)
        if (action is LibraryAction.PlayFrom) showNowPlaying = true
    }
    val goBack: () -> Unit = { if (backStack.size > 1) backStack.removeAt(backStack.lastIndex) }
    // Para páginas cujo conteúdo sumiu (ex.: categoria apagada): só volta se ainda forem a tela do topo,
    // senão a página que já está saindo (na animação) voltaria uma segunda vez.
    val leave: (RadimRoute) -> Unit = { route -> if (backStack.lastOrNull() == route) goBack() }

    CompositionLocalProvider(LocalRadimHaze provides hazeState) {
        Box(Modifier.fillMaxSize()) {
            RadimBackground(Modifier.hazeSource(hazeState)) {
                NavDisplay(
                    backStack = backStack,
                    onBack = goBack,
                    entryProvider = entryProvider {
                        entry<HomeRoute> {
                            HomeScreen(
                                state = homeState,
                                hasPermission = permission.granted,
                                onRequestPermission = permission::request,
                                onAction = onHomeAction,
                                contentPadding = padding,
                            )
                        }
                        entry<CategoriesRoute> {
                            CategoriesScreen(
                                state = categoriesState,
                                hasPermission = permission.granted,
                                onRequestPermission = permission::request,
                                onAction = onCategoriesAction,
                                onOpenCategory = { backStack.add(CategoryRoute(it)) },
                                contentPadding = padding,
                            )
                        }
                        entry<CategoryRoute> { route ->
                            CategoryDetail(
                                categoryId = route.categoryId,
                                state = categoriesState,
                                onAction = onCategoriesAction,
                                onBack = { leave(route) },
                                contentPadding = padding,
                            )
                        }
                        entry<LibraryRoute> {
                            LibraryScreen(
                                state = libraryState,
                                hasPermission = permission.granted,
                                onRequestPermission = permission::request,
                                onAction = onLibraryAction,
                                onOpenPlaylist = { backStack.add(PlaylistRoute(it)) },
                                contentPadding = padding,
                            )
                        }
                        entry<PlaylistRoute> { route ->
                            PlaylistDetailScreen(
                                playlistId = route.playlistId,
                                state = libraryState,
                                onAction = onLibraryAction,
                                onBack = { leave(route) },
                                contentPadding = padding,
                            )
                        }
                    },
                )
            }

            // Faixas de vidro fosco atrás do relógio e dos botões do Android: o conteúdo rola por baixo.
            Box(
                Modifier
                    .fillMaxWidth()
                    .windowInsetsTopHeight(WindowInsets.statusBars)
                    .hazeBlur(input = HazeInput.Backdrop(hazeState), style = HazeMaterials.thin()),
            )
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .windowInsetsBottomHeight(WindowInsets.navigationBars)
                    .hazeBlur(input = HazeInput.Backdrop(hazeState), style = HazeMaterials.thin()),
            )

            if (wide) {
                RadimNavigationRail(
                    selected = currentTab,
                    onSelect = { backStack.selectTab(it) },
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .onSizeChanged { railWidthPx = it.width }
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(12.dp),
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .onSizeChanged { floatingHeightPx = it.height }
                    .navigationBarsPadding()
                    .padding(start = startInset)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .widthIn(max = 640.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SnackbarHost(snackbar)
                AnimatedVisibility(
                    visible = nowPlaying != null,
                    enter = fadeIn() + slideInVertically { it },
                    exit = fadeOut() + slideOutVertically { it },
                ) {
                    nowPlaying?.let { track ->
                        MiniPlayer(
                            track = track,
                            isPlaying = playerState.isPlaying,
                            progress = { playerState.progress },
                            hasNext = playerState.hasNext,
                            onTogglePlay = { playerViewModel.onAction(PlayerAction.TogglePlayPause) },
                            onNext = { playerViewModel.onAction(PlayerAction.Next) },
                            onClick = { showNowPlaying = true },
                        )
                    }
                }
                if (!wide) RadimNavigationBar(selected = currentTab, onSelect = { backStack.selectTab(it) })
            }

            NowPlayingOverlay(
                visible = showNowPlaying && nowPlaying != null,
                onClose = { showNowPlaying = false },
            ) {
                NowPlayingScreen(
                    state = playerState,
                    extras = nowPlayingExtras,
                    onAction = playerViewModel::onAction,
                    onClose = { showNowPlaying = false },
                )
            }
        }
    }
}

/**
 * Trocar de aba segue o Material 3: tocar na aba atual volta ao topo dela; outra aba começa
 * do Início (o "voltar" de qualquer aba leva para o Início, e do Início sai do app).
 */
private fun NavBackStack<NavKey>.selectTab(tab: RadimDestination) {
    val current = (lastOrNull() as? RadimRoute)?.tab
    if (current == tab) {
        while (size > 1 && last() != tab.route) removeAt(lastIndex)
        return
    }
    clear()
    add(HomeRoute)
    if (tab != RadimDestination.HOME) add(tab.route)
}

/** Mostra cada aviso com "Desfazer"; se a pessoa tocar, a ação de volta vai para o ViewModel. */
@Composable
private fun <A> UndoSnackbars(host: SnackbarHostState, messages: Flow<UndoMessage<A>>, onUndo: (A) -> Unit) {
    val scope = rememberCoroutineScope()
    LaunchedEffect(messages) {
        messages.collect { message ->
            scope.launch {
                host.currentSnackbarData?.dismiss()
                val result = host.showSnackbar(message.text, actionLabel = "Desfazer", withDismissAction = true)
                if (result == SnackbarResult.ActionPerformed) onUndo(message.undo)
            }
        }
    }
}

/**
 * Tela cheia do Tocando agora com o "voltar preditivo": enquanto o gesto de voltar acontece,
 * ela encolhe e desce um pouco, mostrando o que vai aparecer; soltar fecha, desistir volta.
 */
@Composable
private fun NowPlayingOverlay(visible: Boolean, onClose: () -> Unit, content: @Composable () -> Unit) {
    val motion = MaterialTheme.motionScheme
    val enterEffects = motion.defaultEffectsSpec<Float>()
    val enterSpatial = motion.defaultSpatialSpec<androidx.compose.ui.unit.IntOffset>()
    val exitEffects = motion.fastEffectsSpec<Float>()
    val backProgress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    PredictiveBackHandler(enabled = visible) { events ->
        try {
            events.collect { backProgress.snapTo(it.progress) }
            onClose()
            scope.launch { backProgress.snapTo(0f) }
        } catch (cancelled: CancellationException) {
            scope.launch { backProgress.animateTo(0f) }
            throw cancelled
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(enterEffects) + slideInVertically(enterSpatial) { it / 3 },
        exit = fadeOut(exitEffects) + slideOutVertically { it / 3 },
    ) {
        Box(
            Modifier.graphicsLayer {
                val p = backProgress.value
                scaleX = 1f - 0.1f * p
                scaleY = 1f - 0.1f * p
                translationY = 48.dp.toPx() * p
                shape = RoundedCornerShape(36.dp * p)
                clip = p > 0f
            },
        ) { content() }
    }
}

@Composable
private fun RadimNavigationBar(selected: RadimDestination, onSelect: (RadimDestination) -> Unit) {
    GlassSurface(shape = CircleShape, modifier = Modifier.fillMaxWidth(), floating = true) {
        NavigationBar(containerColor = Color.Transparent, tonalElevation = 0.dp, windowInsets = WindowInsets(0)) {
            RadimDestination.entries.forEach { item ->
                val isSelected = item == selected
                NavigationBarItem(
                    selected = isSelected,
                    onClick = { onSelect(item) },
                    icon = { Icon(if (isSelected) item.selectedIcon else item.icon, contentDescription = null) },
                    label = { Text(item.label) },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                    ),
                )
            }
        }
    }
}

@Composable
private fun RadimNavigationRail(selected: RadimDestination, onSelect: (RadimDestination) -> Unit, modifier: Modifier = Modifier) {
    GlassSurface(shape = RoundedCornerShape(36.dp), modifier = modifier, floating = true) {
        NavigationRail(
            containerColor = Color.Transparent,
            windowInsets = WindowInsets(0),
            modifier = Modifier.padding(vertical = 12.dp),
        ) {
            RadimDestination.entries.forEach { item ->
                val isSelected = item == selected
                NavigationRailItem(
                    selected = isSelected,
                    onClick = { onSelect(item) },
                    icon = { Icon(if (isSelected) item.selectedIcon else item.icon, contentDescription = null) },
                    label = { Text(item.label) },
                    colors = NavigationRailItemDefaults.colors(
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                    ),
                )
            }
        }
    }
}
