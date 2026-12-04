package com.xpf.ch340_library.runnable

import com.xpf.ch340_library.driver.InitCH340
import com.xpf.ch340_library.logger.LogUtils
import com.xpf.ch340_library.utils.CH340Util

/**
 * Polls the driver for incoming bytes on a dedicated background thread and
 * forwards them to [InitCH340.OnDataReceivedListener].
 */
class ReadDataRunnable : Runnable {

    @Volatile
    private var stopped = false

    override fun run() {
        LogUtils.i(TAG, "Reader thread started")
        while (!stopped) {
            val driver = InitCH340.getDriver()
            if (driver == null || !InitCH340.isDeviceOpen()) {
                break
            }

            val buffer = ByteArray(BUFFER_SIZE)
            val length = try {
                driver.ReadData(buffer, buffer.size)
            } catch (throwable: Throwable) {
                LogUtils.e(TAG, "ReadData failed: ${throwable.message}")
                break
            }

            when {
                length > 0 -> {
                    val data = buffer.copyOf(length)
                    LogUtils.i(TAG, "RX ${data.size} bytes: ${CH340Util.bytesToHexString(data)}")
                    InitCH340.notifyDataReceived(data)
                }

                length < 0 -> {
                    LogUtils.e(TAG, "ReadData returned $length, stopping reader")
                    break
                }

                // length == 0: no data available, keep polling.
            }

            try {
                Thread.sleep(POLL_INTERVAL_MS)
            } catch (interrupted: InterruptedException) {
                Thread.currentThread().interrupt()
                break
            }
        }
        LogUtils.i(TAG, "Reader thread stopped")
    }

    /** Asks the reader loop to exit after the current poll. */
    fun stopTask() {
        stopped = true
    }

    private companion object {
        const val TAG = "ReadDataRunnable"
        const val BUFFER_SIZE = 64
        const val POLL_INTERVAL_MS = 100L
    }
}
