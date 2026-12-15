package com.uhlalari.radim.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * Lugares do app. Ficam numa pilha (back stack) que o Android salva sozinho:
 * se o sistema fechar o app em segundo plano, ele volta exatamente na mesma tela.
 */
@Serializable
sealed interface RadimRoute : NavKey {
    /** Aba à qual o lugar pertence, para acender o item certo do menu. */
    val tab: RadimDestination
}

@Serializable
data object HomeRoute : RadimRoute {
    override val tab get() = RadimDestination.HOME
}

@Serializable
data object CategoriesRoute : RadimRoute {
    override val tab get() = RadimDestination.CATEGORIES
}

@Serializable
data object LibraryRoute : RadimRoute {
    override val tab get() = RadimDestination.LIBRARY
}

@Serializable
data class CategoryRoute(val categoryId: Long) : RadimRoute {
    override val tab get() = RadimDestination.CATEGORIES
}

@Serializable
data class PlaylistRoute(val playlistId: Long) : RadimRoute {
    override val tab get() = RadimDestination.LIBRARY
}

val RadimDestination.route: RadimRoute
    get() = when (this) {
        RadimDestination.HOME -> HomeRoute
        RadimDestination.CATEGORIES -> CategoriesRoute
        RadimDestination.LIBRARY -> LibraryRoute
    }
