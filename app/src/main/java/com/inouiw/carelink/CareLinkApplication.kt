package com.inouiw.carelink

// What it does: runs once when the app process starts, and creates the container
// that holds the database and the repository.

import android.app.Application
import com.inouiw.carelink.di.AppContainer

// Application class. Android creates it before any screen. It keeps one container for the whole app.
class CareLinkApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
