package com.uhlalari.radim.feature.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.uhlalari.radim.designsystem.component.GlassSurface

/** Cartão de estado: pedir permissão, biblioteca vazia etc. */
@Composable
fun StatusCard(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Rounded.LibraryMusic,
    actionLabel: String? = null,
    onAction: () -> Unit = {},
) {
    GlassSurface(modifier = modifier) {
        Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GlassSurface(shape = CircleShape) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(18.dp).size(32.dp),
                )
            }
            Text(title, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            if (actionLabel != null) {
                Button(onClick = onAction, modifier = Modifier.padding(top = 4.dp)) { Text(actionLabel) }
            }
        }
    }
}

@Composable
fun LibraryAccessCard(onRequest: () -> Unit, modifier: Modifier = Modifier) = StatusCard(
    title = "Traga suas músicas",
    message = "O Radim lê só os arquivos de áudio do seu aparelho para montar a sua biblioteca. Nada sai do celular.",
    actionLabel = "Permitir acesso",
    onAction = onRequest,
    modifier = modifier,
)

@Composable
fun EmptyLibraryCard(modifier: Modifier = Modifier) = StatusCard(
    title = "Nenhuma música por aqui",
    message = "Não encontramos arquivos de áudio no aparelho. Coloque músicas na pasta Música e elas aparecem sozinhas.",
    modifier = modifier,
)
