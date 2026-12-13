package com.uhlalari.radim.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DownloadForOffline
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
import com.uhlalari.radim.feature.home.HomeScreen
import com.uhlalari.radim.feature.library.LibraryScreen
import com.uhlalari.radim.feature.nowplaying.NowPlayingScreen
import com.uhlalari.radim.feature.placeholder.ComingSoonScreen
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
    val playerViewModel = viewModel { PlayerViewModel(container.playerController, container.favoritesRepository, container.playlistRepository) }

    var destination by rememberSaveable { mutableStateOf(RadimDestination.HOME) }
    var showNowPlaying by rememberSaveable { mutableStateOf(false) }
    val homeState by homeViewModel.state.collectAsStateWithLifecycle()
    val libraryState by libraryViewModel.state.collectAsStateWithLifecycle()
    val playerState by playerViewModel.state.collectAsStateWithLifecycle()
    val nowPlayingExtras by playerViewModel.extras.collectAsStateWithLifecycle()
    val permission = rememberLibraryPermission(onGranted = libraryViewModel::refresh)

    val nowPlaying = playerState.current
    // Espaço reservado para a navegação + mini player flutuantes.
    val bottomInset = if (nowPlaying != null) 184.dp else 104.dp

    val motion = MaterialTheme.motionScheme
    val enterEffects = motion.defaultEffectsSpec<Float>()
    val enterSpatial = motion.defaultSpatialSpec<IntOffset>()
    val exitEffects = motion.fastEffectsSpec<Float>()

    RadimBackground {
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
                    onAction = homeViewModel::onAction,
                    contentPadding = padding,
                )
                RadimDestination.LIBRARY -> LibraryScreen(
                    state = libraryState,
                    hasPermission = permission.granted,
                    onRequestPermission = permission::request,
                    onAction = libraryViewModel::onAction,
                    contentPadding = padding,
                )
                RadimDestination.DOWNLOADS -> ComingSoonScreen(
                    title = "Downloads",
                    message = "Músicas de fontes autorizadas para ouvir offline, com o progresso de cada uma.",
                    icon = Icons.Rounded.DownloadForOffline,
                    contentPadding = padding,
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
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
