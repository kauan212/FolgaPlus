package com.kauan.folgaplus

import android.app.Application
import com.kauan.folgaplus.data.AppContainer

class FolgaPlusApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()

        container = AppContainer(applicationContext)
    }
}