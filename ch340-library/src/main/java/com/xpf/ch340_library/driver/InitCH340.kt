package com.xpf.ch340_library.driver

import android.content.Context
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import com.xpf.ch340_library.logger.LogUtils
import com.xpf.ch340_library.runnable.ReadDataRunnable
import cn.wch.ch34xuartdriver.CH34xUARTDriver
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

/**
 * Detects, opens and configures a CH340 USB-to-UART bridge.
 *
 * The class is an [object] so that device state is shared by the whole process.
 * Public members are annotated with [JvmStatic] to stay easy to use from Java.
 */
object InitCH340 {

    private const val TAG = "InitCH340"

    /** Broadcast action used for the USB permission request. */
    const val ACTION_USB_PERMISSION = "com.xpf.ch340_library.USB_PERMISSION"

    /** WCH vendor id (0x1A86). */
    private const val CH340_VENDOR_ID = 0x1A86

    /** Common CH340 product id (0x7523). */
    private const val CH340_PRODUCT_ID = 0x7523

    /** Default serial line settings. */
    const val DEFAULT_BAUD_RATE = 9600
    const val DEFAULT_DATA_BITS = 8
    const val DEFAULT_STOP_BITS = 1
    const val DEFAULT_PARITY = 0
    const val DEFAULT_FLOW_CONTROL = 0

    @Volatile
    private var driver: CH34xUARTDriver? = null

    @Volatile
    private var deviceOpen = false

    @Volatile
    private var usbManager: UsbManager? = null

    @Volatile
    private var usbDevice: UsbDevice? = null

    @Volatile
    private var usbPermissionListener: IUsbPermissionListener? = null

    @Volatile
    private var dataReceivedListener: OnDataReceivedListener? = null

    @Volatile
    private var readTask: ReadDataRunnable? = null

    @Volatile
    private var executor: ExecutorService? = null

    /**
     * Scans the USB bus for a CH340 device. If permission has already been
     * granted the driver is loaded immediately; otherwise the listener is asked
     * to request permission.
     */
    @JvmStatic
    fun init(context: Context) {
        val manager = context.applicationContext
            .getSystemService(Context.USB_SERVICE) as? UsbManager
        if (manager == null) {
            LogUtils.e(TAG, "UsbManager is not available on this device")
            return
        }
        usbManager = manager

        val device = manager.deviceList.values.firstOrNull(::isCh340Device)
        if (device == null) {
            usbDevice = null
            LogUtils.w(TAG, "No CH340 device found (vendor=0x1A86, product=0x7523)")
            return
        }
        usbDevice = device

        if (manager.hasPermission(device)) {
            loadDriver(context, manager)
        } else {
            LogUtils.i(TAG, "USB permission not granted, requesting it from the app")
            usbPermissionListener?.onUsbPermissionResult(false)
        }
    }

    /**
     * Creates the WCH driver and opens the device. Safe to call multiple times.
     */
    @JvmStatic
    fun loadDriver(context: Context, manager: UsbManager) {
        if (driver != null && deviceOpen) {
            LogUtils.d(TAG, "Driver is already open")
            return
        }

        val newDriver = CH34xUARTDriver(
            manager,
            context.applicationContext,
            ACTION_USB_PERMISSION,
        )
        if (!newDriver.UsbFeatureSupported()) {
            LogUtils.e(TAG, "This device does not support USB Host")
            return
        }
        driver = newDriver
        openDevice(newDriver)
    }

    private fun openDevice(ch34Driver: CH34xUARTDriver) {
        // ResumeUsbList() enumerates CH34x devices and opens the matching one.
        when (val result = ch34Driver.ResumeUsbList()) {
            -1 -> {
                LogUtils.e(TAG, "Failed to open the device (result=$result)")
                runCatching { ch34Driver.CloseDevice() }
            }

            0 -> {
                if (!ch34Driver.UartInit()) {
                    LogUtils.e(TAG, "Failed to initialize the UART interface")
                    return
                }
                deviceOpen = true
                LogUtils.i(TAG, "Device opened")
                if (configure()) {
                    startReadTask()
                } else {
                    deviceOpen = false
                }
            }

            else -> LogUtils.e(TAG, "No matching device found (result=$result)")
        }
    }

    /**
     * Applies serial line settings to the open device.
     *
     * @return `true` when the configuration was accepted by the driver.
     */
    @JvmStatic
    @JvmOverloads
    fun configure(
        baudRate: Int = DEFAULT_BAUD_RATE,
        dataBits: Byte = DEFAULT_DATA_BITS.toByte(),
        stopBits: Byte = DEFAULT_STOP_BITS.toByte(),
        parity: Byte = DEFAULT_PARITY.toByte(),
        flowControl: Byte = DEFAULT_FLOW_CONTROL.toByte(),
    ): Boolean {
        val ch34Driver = driver
        if (ch34Driver == null || !deviceOpen) {
            LogUtils.e(TAG, "configure() called before the device was opened")
            return false
        }
        val configured = ch34Driver.SetConfig(baudRate, dataBits, stopBits, parity, flowControl)
        if (configured) {
            LogUtils.i(
                TAG,
                "Serial settings applied: baud=$baudRate data=$dataBits " +
                    "stop=$stopBits parity=$parity flow=$flowControl",
            )
        } else {
            LogUtils.e(TAG, "Failed to apply serial settings")
        }
        return configured
    }

    private fun startReadTask() {
        readTask?.stopTask()
        val newTask = ReadDataRunnable()
        readTask = newTask
        val service = Executors.newSingleThreadExecutor { runnable ->
            Thread(runnable, "ch340-reader").apply { isDaemon = true }
        }
        executor = service
        service.execute(newTask)
    }

    /**
     * Stops the reader thread, closes the device and resets the state.
     * Safe to call more than once, for example from `Activity.onDestroy()` or
     * when a USB detach broadcast is received.
     */
    @JvmStatic
    fun shutdown() {
        readTask?.stopTask()
        readTask = null
        executor?.shutdownNow()
        executor = null
        runCatching { driver?.CloseDevice() }
        driver = null
        deviceOpen = false
        usbDevice = null
        LogUtils.i(TAG, "CH340 shut down")
    }

    @JvmStatic
    fun setListener(listener: IUsbPermissionListener?) {
        usbPermissionListener = listener
    }

    /**
     * Receives raw bytes from the reader thread. The callback runs on a
     * background thread; marshal to the main thread before touching views.
     */
    @JvmStatic
    fun setDataListener(listener: OnDataReceivedListener?) {
        dataReceivedListener = listener
    }

    @JvmStatic
    fun getDriver(): CH34xUARTDriver? = driver

    @JvmStatic
    fun isDeviceOpen(): Boolean = deviceOpen

    @JvmStatic
    fun getUsbManager(): UsbManager? = usbManager

    @JvmStatic
    fun getUsbDevice(): UsbDevice? = usbDevice

    internal fun notifyDataReceived(data: ByteArray) {
        dataReceivedListener?.onDataReceived(data)
    }

    private fun isCh340Device(device: UsbDevice): Boolean {
        return device.vendorId == CH340_VENDOR_ID && device.productId == CH340_PRODUCT_ID
    }

    /** Callback used by the app to request USB access. */
    fun interface IUsbPermissionListener {
        /**
         * @param granted `true` if permission is already granted, `false` when
         * the app should call `UsbManager.requestPermission()`.
         */
        fun onUsbPermissionResult(granted: Boolean)
    }

    /** Receives data read from the serial port. */
    fun interface OnDataReceivedListener {
        fun onDataReceived(data: ByteArray)
    }
}
