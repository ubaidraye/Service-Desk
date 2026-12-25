package com.raye.servicedesk

import android.app.Application
import com.raye.servicedesk.di.AppContainer

class ServiceDeskApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
