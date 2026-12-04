package com.xpf.ch340_library

import android.content.Context
import com.xpf.ch340_library.driver.InitCH340

/**
 * Entry point of the CH340 library.
 *
 * Call [initialize] once (for example from `Application.onCreate()` or
 * `Activity.onCreate()`). The library keeps the application context, so passing
 * an Activity context does not leak the Activity.
 */
object CH340Master {

    private const val APPLICATION_CONTEXT_IS_NULL =
        "Application context is null. Call CH340Master.initialize(context) first."

    @Volatile
    private var appContext: Context? = null

    /**
     * Initializes the library and starts looking for a connected CH340 device.
     *
     * @param context any context; only its application context is retained.
     */
    @JvmStatic
    fun initialize(context: Context) {
        val application = context.applicationContext
        appContext = application
        InitCH340.init(application)
    }

    /**
     * Returns the application context supplied to [initialize].
     *
     * @throws NullPointerException if the library has not been initialized.
     */
    @JvmStatic
    fun getAppContext(): Context {
        return appContext
            ?: throw NullPointerException(APPLICATION_CONTEXT_IS_NULL)
    }
}
