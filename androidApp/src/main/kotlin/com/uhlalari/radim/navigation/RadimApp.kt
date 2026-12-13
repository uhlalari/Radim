package com.uhlalari.radim.navigation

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
import androidx.compose.material.icons.rounded.LibraryMusic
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
import com.uhlalari.radim.data.repository.SampleMusicLibraryRepository
import com.uhlalari.radim.designsystem.component.GlassSurface
import com.uhlalari.radim.designsystem.component.MiniPlayer
import com.uhlalari.radim.designsystem.component.RadimBackground
import com.uhlalari.radim.feature.home.HomeScreen
import com.uhlalari.radim.feature.placeholder.ComingSoonScreen
import com.uhlalari.radim.presentation.home.HomeAction
import com.uhlalari.radim.presentation.home.HomeViewModel

@Composable
fun RadimApp(
    homeViewModel: HomeViewModel = viewModel { HomeViewModel(SampleMusicLibraryRepository()) },
) {
    var destination by rememberSaveable { mutableStateOf(RadimDestination.HOME) }
    val homeState by homeViewModel.state.collectAsStateWithLifecycle()
    // Espaço reservado para a navegação + mini player flutuantes.
    val bottomInset = if (homeState.nowPlaying != null) 176.dp else 104.dp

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
                RadimDestination.HOME -> HomeScreen(homeState, homeViewModel::onAction, padding)
                RadimDestination.LIBRARY -> ComingSoonScreen(
                    title = "Biblioteca",
                    message = "Suas músicas do aparelho vão morar aqui, organizadas por álbum, artista e playlist.",
                    icon = Icons.Rounded.LibraryMusic,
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
                visible = homeState.nowPlaying != null,
                enter = fadeIn() + slideInVertically { it },
                exit = fadeOut() + slideOutVertically { it },
            ) {
                homeState.nowPlaying?.let { track ->
                    MiniPlayer(
                        track = track,
                        isPlaying = homeState.isPlaying,
                        onTogglePlay = { homeViewModel.onAction(HomeAction.TogglePlayPause) },
                    )
                }
            }
            RadimNavigationBar(selected = destination, onSelect = { destination = it })
        }
    }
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
