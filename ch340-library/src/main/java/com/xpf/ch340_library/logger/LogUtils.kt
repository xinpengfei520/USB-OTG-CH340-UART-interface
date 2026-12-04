package com.xpf.ch340_library.logger

import android.util.Log
import com.xpf.ch340_library.BuildConfig

/**
 * Thin wrapper around [Log] that is disabled in release builds by default.
 */
object LogUtils {

    @Volatile
    private var debug = BuildConfig.DEBUG

    @JvmStatic
    fun setDebug(enabled: Boolean) {
        debug = enabled
    }

    @JvmStatic
    fun v(tag: String, message: String) {
        if (debug) Log.v(tag, message)
    }

    @JvmStatic
    fun d(tag: String, message: String) {
        if (debug) Log.d(tag, message)
    }

    @JvmStatic
    fun i(tag: String, message: String) {
        if (debug) Log.i(tag, message)
    }

    @JvmStatic
    fun w(tag: String, message: String) {
        if (debug) Log.w(tag, message)
    }

    @JvmStatic
    fun e(tag: String, message: String) {
        if (debug) Log.e(tag, message)
    }

    @JvmStatic
    fun wtf(tag: String, message: String) {
        if (debug) Log.wtf(tag, message)
    }
}
