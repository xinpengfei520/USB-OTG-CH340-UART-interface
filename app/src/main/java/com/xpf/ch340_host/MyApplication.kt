package com.xpf.ch340_host

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context

/**
 * Application class kept for apps that prefer to initialize CH340 once for the
 * whole process. The sample Activity initializes the library as well, so the
 * context is available even if this class is not installed as the application.
 */
class MyApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        // Application context is process-wide by design, not an Activity leak.
        @SuppressLint("StaticFieldLeak")
        @Volatile
        private var instance: Context? = null

        /** Returns the global application context. */
        @JvmStatic
        fun getContext(): Context {
            return checkNotNull(instance) { "MyApplication has not been created yet" }
        }
    }
}
