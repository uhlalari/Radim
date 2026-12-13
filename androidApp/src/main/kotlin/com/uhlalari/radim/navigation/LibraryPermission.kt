package com.uhlalari.radim.navigation

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect

val audioPermission: String =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) Manifest.permission.READ_MEDIA_AUDIO
    else Manifest.permission.READ_EXTERNAL_STORAGE

private fun Context.hasAudioPermission() =
    ContextCompat.checkSelfPermission(this, audioPermission) == PackageManager.PERMISSION_GRANTED

@Stable
class LibraryPermissionState internal constructor(granted: Boolean) {
    var granted by mutableStateOf(granted)
        internal set

    internal var launch: () -> Unit = {}

    fun request() = launch()
}

/**
 * Acompanha a permissão de leitura de áudio, inclusive quando a pessoa volta das configurações.
 * [onGranted] é chamado sempre que a permissão passa a valer.
 */
@Composable
fun rememberLibraryPermission(onGranted: () -> Unit): LibraryPermissionState {
    val context = LocalContext.current
    val state = remember { LibraryPermissionState(context.hasAudioPermission()) }

    fun update(granted: Boolean) {
        if (granted && !state.granted) onGranted()
        state.granted = granted
    }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission(), ::update)
    state.launch = { launcher.launch(audioPermission) }

    LifecycleResumeEffect(Unit) {
        update(context.hasAudioPermission())
        onPauseOrDispose { }
    }
    return state
}
