package com.uhlalari.radim.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.ui.graphics.vector.ImageVector

enum class RadimDestination(
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
) {
    HOME("Início", Icons.Outlined.Home, Icons.Rounded.Home),
    LIBRARY("Biblioteca", Icons.Outlined.LibraryMusic, Icons.Rounded.LibraryMusic),
    DOWNLOADS("Downloads", Icons.Outlined.Download, Icons.Rounded.Download),
}
