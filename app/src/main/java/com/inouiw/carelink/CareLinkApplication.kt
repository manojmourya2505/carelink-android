package com.inouiw.carelink

// What it does: runs once when the app starts and creates the container for the database and repository.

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
