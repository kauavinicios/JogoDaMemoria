package com.kaua.jogodamemoria

import android.app.Application
import com.kaua.jogodamemoria.core.di.AppContainer

class MemoryGameApplication : Application() {

    val appContainer: AppContainer by lazy {
        AppContainer(this)
    }
}
