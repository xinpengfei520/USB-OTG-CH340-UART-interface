package com.xpf.ch340_library

import com.xpf.ch340_library.utils.CH340Util
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CH340UtilTest {

    @Test
    fun bytesToHexString_formatsLowercaseHex() {
        val bytes = byteArrayOf(0x00, 0x0A, 0x7F, 0xFF.toByte())
        assertEquals("000a7fff", CH340Util.bytesToHexString(bytes))
    }

    @Test
    fun bytesToHexString_honoursSizeAndBounds() {
        val bytes = byteArrayOf(0x01, 0x02, 0x03)
        assertEquals("01", CH340Util.bytesToHexString(bytes, 1))
        assertEquals("010203", CH340Util.bytesToHexString(bytes, 99))
        assertEquals("", CH340Util.bytesToHexString(bytes, 0))
    }

    @Test
    fun hexStringToByteArray_acceptsSeparatorsAndPrefixes() {
        val expected = byteArrayOf(0x01, 0x0A, 0xFF.toByte())
        assertArrayEquals(expected, CH340Util.hexStringToByteArray("01 0A FF"))
        assertArrayEquals(expected, CH340Util.hexStringToByteArray("01:0a:ff"))
        assertArrayEquals(expected, CH340Util.hexStringToByteArray("010aff"))
        assertArrayEquals(expected, CH340Util.hexStringToByteArray("0x01-0x0A-0xFF"))
    }

    @Test
    fun hexStringToByteArray_rejectsInvalidInput() {
        assertNull(CH340Util.hexStringToByteArray(""))
        assertNull(CH340Util.hexStringToByteArray("ABC"))
        assertNull(CH340Util.hexStringToByteArray("ZZ"))
    }

    @Test
    fun writeData_returnsErrorWhenDeviceIsNotOpen() {
        assertEquals(
            CH340Util.ERROR_NOT_INITIALIZED,
            CH340Util.writeData(byteArrayOf(0x01), CH340Util.DataFormat.ASCII),
        )
        assertEquals(
            CH340Util.ERROR_INVALID_HEX,
            CH340Util.writeData(byteArrayOf(0x01), CH340Util.DataFormat.HEX),
        )
    }
}
