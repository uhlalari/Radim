package com.uhlalari.radim.presentation.common

/**
 * Aviso curto depois de uma ação que dá para voltar atrás (o Snackbar com "Desfazer").
 * [undo] é a ação que a tela manda de volta ao ViewModel se a pessoa tocar em "Desfazer".
 */
data class UndoMessage<A>(val text: String, val undo: A)
