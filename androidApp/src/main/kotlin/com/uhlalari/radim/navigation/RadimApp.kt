package com.uhlalari.radim.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import com.uhlalari.radim.designsystem.component.LocalRadimHaze
import com.uhlalari.radim.presentation.home.HomeAction
import com.uhlalari.radim.presentation.library.LibraryAction
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsTopHeight
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.blur.materials.HazeMaterials
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.uhlalari.radim.designsystem.component.GlassSurface
import com.uhlalari.radim.designsystem.component.MiniPlayer
import com.uhlalari.radim.designsystem.component.RadimBackground
import com.uhlalari.radim.di.AppContainer
import com.uhlalari.radim.feature.categories.CategoriesScreen
import com.uhlalari.radim.feature.home.HomeScreen
import com.uhlalari.radim.presentation.categories.CategoriesAction
import com.uhlalari.radim.presentation.categories.CategoriesViewModel
import com.uhlalari.radim.feature.library.LibraryScreen
import com.uhlalari.radim.feature.nowplaying.NowPlayingScreen
import com.uhlalari.radim.presentation.home.HomeViewModel
import com.uhlalari.radim.presentation.library.LibraryViewModel
import com.uhlalari.radim.presentation.player.PlayerAction
import com.uhlalari.radim.presentation.player.PlayerViewModel

@Composable
fun RadimApp(container: AppContainer) {
    val homeViewModel = viewModel { HomeViewModel(container.libraryRepository, container.playerController, container.historyRepository) }
    val libraryViewModel = viewModel {
        LibraryViewModel(container.libraryRepository, container.playerController, container.favoritesRepository, container.playlistRepository)
    }
    val categoriesViewModel = viewModel {
        CategoriesViewModel(container.libraryRepository, container.categoryRepository, container.playerController)
    }
    val playerViewModel = viewModel { PlayerViewModel(container.playerController, container.favoritesRepository, container.playlistRepository) }

    var destination by rememberSaveable { mutableStateOf(RadimDestination.HOME) }
    var showNowPlaying by rememberSaveable { mutableStateOf(false) }
    val homeState by homeViewModel.state.collectAsStateWithLifecycle()
    val libraryState by libraryViewModel.state.collectAsStateWithLifecycle()
    val categoriesState by categoriesViewModel.state.collectAsStateWithLifecycle()
    val playerState by playerViewModel.state.collectAsStateWithLifecycle()
    val nowPlayingExtras by playerViewModel.extras.collectAsStateWithLifecycle()
    val permission = rememberLibraryPermission(onGranted = libraryViewModel::refresh)

    val nowPlaying = playerState.current
    val hazeState = rememberHazeState()
    val density = LocalDensity.current
    // Altura real da navegação + mini player flutuantes, medida na tela, para nada ficar escondido atrás.
    var floatingHeightPx by remember { mutableIntStateOf(0) }
    val bottomInset = with(density) { floatingHeightPx.toDp() } + 16.dp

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

    val motion = MaterialTheme.motionScheme
    val enterEffects = motion.defaultEffectsSpec<Float>()
    val enterSpatial = motion.defaultSpatialSpec<IntOffset>()
    val exitEffects = motion.fastEffectsSpec<Float>()

    CompositionLocalProvider(LocalRadimHaze provides hazeState) {
    Box(Modifier.fillMaxSize()) {
        RadimBackground(Modifier.hazeSource(hazeState)) {
        AnimatedContent(
            targetState = destination,
            transitionSpec = {
                (fadeIn(enterEffects) + slideInVertically(enterSpatial) { it / 24 })
                    .togetherWith(fadeOut(exitEffects))
            },
            label = "destination",
        ) { current ->
            val padding = PaddingValues(bottom = bottomInset)
            when (current) {
                RadimDestination.HOME -> HomeScreen(
                    state = homeState,
                    hasPermission = permission.granted,
                    onRequestPermission = permission::request,
                    onAction = onHomeAction,
                    contentPadding = padding,
                )
                RadimDestination.CATEGORIES -> CategoriesScreen(
                    state = categoriesState,
                    hasPermission = permission.granted,
                    onRequestPermission = permission::request,
                    onAction = onCategoriesAction,
                    contentPadding = padding,
                )
                RadimDestination.LIBRARY -> LibraryScreen(
                    state = libraryState,
                    hasPermission = permission.granted,
                    onRequestPermission = permission::request,
                    onAction = onLibraryAction,
                    contentPadding = padding,
                )
            }
        }
        }

        // Faixa da barra de status em vidro fosco: o conteúdo rola por baixo sem brigar com o relógio.
        Box(
            Modifier
                .fillMaxWidth()
                .windowInsetsTopHeight(WindowInsets.statusBars)
                .hazeBlur(input = HazeInput.Backdrop(hazeState), style = HazeMaterials.thin()),
        )

        // Mesma coisa embaixo, atrás dos botões do Android (voltar, início, recentes).
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .windowInsetsBottomHeight(WindowInsets.navigationBars)
                .hazeBlur(input = HazeInput.Backdrop(hazeState), style = HazeMaterials.thin()),
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .onSizeChanged { floatingHeightPx = it.height }
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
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
            RadimNavigationBar(selected = destination, onSelect = { destination = it })
        }

        AnimatedVisibility(
            visible = showNowPlaying && nowPlaying != null,
            enter = fadeIn(enterEffects) + slideInVertically(enterSpatial) { it / 3 },
            exit = fadeOut(exitEffects) + slideOutVertically { it / 3 },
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

    BackHandler(enabled = showNowPlaying) { showNowPlaying = false }
}

@Composable
private fun RadimNavigationBar(
    selected: RadimDestination,
    onSelect: (RadimDestination) -> Unit,
) {
    GlassSurface(shape = CircleShape, modifier = Modifier.fillMaxWidth(), floating = true) {
        NavigationBar(
            containerColor = Color.Transparent,
            tonalElevation = 0.dp,
            windowInsets = WindowInsets(0),
        ) {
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
