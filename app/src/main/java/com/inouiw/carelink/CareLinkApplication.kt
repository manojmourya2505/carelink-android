package com.inouiw.carelink

import android.app.Application
import com.inouiw.carelink.di.AppContainer

class CareLinkApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
