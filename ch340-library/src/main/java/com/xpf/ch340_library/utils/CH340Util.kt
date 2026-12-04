package com.xpf.ch340_library.utils

import com.xpf.ch340_library.driver.InitCH340
import com.xpf.ch340_library.logger.LogUtils

/**
 * Helpers for formatting and writing serial data.
 */
object CH340Util {

    private const val TAG = "CH340Util"

    /** Returned when the driver has not been opened yet. */
    const val ERROR_NOT_INITIALIZED = -1

    /** Returned when a HEX string cannot be parsed. */
    const val ERROR_INVALID_HEX = -2

    enum class DataFormat {
        ASCII,
        HEX,
    }

    /**
     * Writes [data] to the serial port.
     *
     * In [DataFormat.ASCII] mode the bytes are sent unchanged. In
     * [DataFormat.HEX] mode [data] is treated as an ASCII HEX string
     * (`"01 FF 0A"`) and the decoded bytes are sent.
     *
     * @return number of bytes accepted by the driver, or one of
     * [ERROR_NOT_INITIALIZED] / [ERROR_INVALID_HEX].
     */
    @JvmStatic
    @JvmOverloads
    fun writeData(data: ByteArray, format: DataFormat = DataFormat.ASCII): Int {
        return when (format) {
            DataFormat.ASCII -> writeRaw(data)
            DataFormat.HEX -> {
                val bytes = hexStringToByteArray(data.toString(Charsets.US_ASCII))
                    ?: return ERROR_INVALID_HEX
                writeRaw(bytes)
            }
        }
    }

    /**
     * Backwards-compatible overload that accepts `"ascii"` or `"hex"`.
     */
    @Deprecated(
        message = "Use writeData(ByteArray, DataFormat) or writeAscii()/writeHex()",
        replaceWith = ReplaceWith("writeData(byteArray, DataFormat)"),
    )
    @JvmStatic
    fun writeData(byteArray: ByteArray, format: String): Int {
        val dataFormat = when (format.lowercase()) {
            "ascii" -> DataFormat.ASCII
            "hex" -> DataFormat.HEX
            else -> return ERROR_INVALID_HEX
        }
        return writeData(byteArray, dataFormat)
    }

    /** Sends UTF-8 text as-is. */
    @JvmStatic
    fun writeAscii(text: String): Int = writeRaw(text.toByteArray(Charsets.UTF_8))

    /**
     * Sends the bytes described by a HEX string such as `"01 FF 0A"`.
     * Whitespace, `:`, `-` and an optional `0x` prefix are ignored.
     */
    @JvmStatic
    fun writeHex(hex: String): Int {
        val bytes = hexStringToByteArray(hex) ?: return ERROR_INVALID_HEX
        return writeRaw(bytes)
    }

    private fun writeRaw(bytes: ByteArray): Int {
        val driver = InitCH340.getDriver()
        if (driver == null || !InitCH340.isDeviceOpen()) {
            LogUtils.e(TAG, "writeData() called before the device was opened")
            return ERROR_NOT_INITIALIZED
        }
        LogUtils.i(TAG, "TX ${bytes.size} bytes: ${bytesToHexString(bytes)}")
        return driver.WriteData(bytes, bytes.size)
    }

    /**
     * Converts [size] bytes of [buffer] to a lowercase HEX string.
     */
    @JvmStatic
    @JvmOverloads
    fun bytesToHexString(buffer: ByteArray, size: Int = buffer.size): String {
        if (size <= 0) return ""
        val end = size.coerceAtMost(buffer.size)
        return buildString(end * 2) {
            for (index in 0 until end) {
                append(HEX_CHARS[(buffer[index].toInt() ushr 4) and 0x0F])
                append(HEX_CHARS[buffer[index].toInt() and 0x0F])
            }
        }
    }

    /**
     * Parses a HEX string into bytes.
     *
     * @return the decoded bytes, or `null` when the string is empty, has an odd
     * number of digits, or contains non-HEX characters.
     */
    @JvmStatic
    fun hexStringToByteArray(hex: String): ByteArray? {
        val clean = hex
            .replace(Regex("0[xX]"), "")
            .replace(Regex("[\\s:-]"), "")
        if (clean.isEmpty() || clean.length % 2 != 0) return null

        val result = ByteArray(clean.length / 2)
        for (index in result.indices) {
            val high = Character.digit(clean[index * 2], 16)
            val low = Character.digit(clean[index * 2 + 1], 16)
            if (high == -1 || low == -1) return null
            result[index] = ((high shl 4) or low).toByte()
        }
        return result
    }

    private const val HEX_CHARS = "0123456789abcdef"
}
