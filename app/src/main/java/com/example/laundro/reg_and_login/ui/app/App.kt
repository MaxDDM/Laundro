package com.example.laundro.reg_and_login.ui.app

import android.app.Application
import com.example.laundro.reg_and_login.di.regAndLoginModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class App: Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@App)
            modules(regAndLoginModule)
        }
    }
}