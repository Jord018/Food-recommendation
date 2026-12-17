package com.foodrec.assistant.app

import android.app.Application

class FoodRecApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
