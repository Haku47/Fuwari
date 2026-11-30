package io.github.haku47.fuwari

import android.app.Application
import io.github.haku47.fuwari.core.di.AppContainer

class FuwariApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
