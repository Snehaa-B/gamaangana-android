package com.gamaangana

import android.app.Application
import android.util.Log
import com.gamaangana.network.ApiConfig

class GramaApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        instance = this
        Log.i(TAG, "API base URL: ${ApiConfig.baseUrl}")
    }

    companion object {
        private const val TAG = "GramaAngana"
        lateinit var instance: GramaApplication
            private set
    }
}
