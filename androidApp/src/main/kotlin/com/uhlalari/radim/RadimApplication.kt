package com.uhlalari.radim

import android.app.Application
import com.uhlalari.radim.di.AppContainer

class RadimApplication : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}
