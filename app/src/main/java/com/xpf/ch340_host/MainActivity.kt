package com.xpf.ch340_host

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.xpf.ch340_host.databinding.ActivityMainBinding
import com.xpf.ch340_library.CH340Master
import com.xpf.ch340_library.driver.InitCH340
import com.xpf.ch340_library.utils.CH340Util
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity(), InitCH340.IUsbPermissionListener {

    private lateinit var binding: ActivityMainBinding
    private var receiverRegistered = false
    private val timeFormat = SimpleDateFormat("HH:mm:ss.SSS", Locale.US)

    private val usbReceiver = object : BroadcastReceiver() {
        @Suppress("DEPRECATION") // targetSdk 30: the legacy driver needs the old APIs.
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                InitCH340.ACTION_USB_PERMISSION -> {
                    val device: UsbDevice? =
                        intent.getParcelableExtra(UsbManager.EXTRA_DEVICE)
                    val granted = intent.getBooleanExtra(
                        UsbManager.EXTRA_PERMISSION_GRANTED,
                        false,
                    )
                    if (granted) {
                        toast(getString(R.string.permission_granted))
                        val manager = InitCH340.getUsbManager()
                        if (device != null && manager != null) {
                            InitCH340.loadDriver(applicationContext, manager)
                        }
                    } else {
                        toast(getString(R.string.permission_denied))
                    }
                    updateStatus()
                }

                UsbManager.ACTION_USB_DEVICE_ATTACHED -> {
                    InitCH340.init(applicationContext)
                    updateStatus()
                }

                UsbManager.ACTION_USB_DEVICE_DETACHED -> {
                    InitCH340.shutdown()
                    updateStatus()
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        // The ActionBar label is resolved by the system on Android 12 and lower,
        // so set it from the activity resources to follow the in-app language.
        supportActionBar?.title = getString(R.string.app_name)

        InitCH340.setListener(this)
        InitCH340.setDataListener { data ->
            runOnUiThread { appendReceived(data) }
        }
        registerUsbReceiver()
        CH340Master.initialize(applicationContext)

        binding.btnSend.setOnClickListener { sendData() }
        binding.btnFormat.setOnClickListener { toggleFormat() }
        binding.btnClear.setOnClickListener { binding.tvReceive.text = "" }
        updateStatus()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_language -> {
                showLanguageDialog()
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onDestroy() {
        if (receiverRegistered) {
            unregisterReceiver(usbReceiver)
            receiverRegistered = false
        }
        InitCH340.setDataListener(null)
        InitCH340.setListener(null)
        InitCH340.shutdown()
        super.onDestroy()
    }

    private fun registerUsbReceiver() {
        if (receiverRegistered) return
        val filter = IntentFilter().apply {
            addAction(InitCH340.ACTION_USB_PERMISSION)
            addAction(UsbManager.ACTION_USB_DEVICE_ATTACHED)
            addAction(UsbManager.ACTION_USB_DEVICE_DETACHED)
        }
        ContextCompat.registerReceiver(
            this,
            usbReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        receiverRegistered = true
    }

    override fun onUsbPermissionResult(granted: Boolean) {
        if (granted) {
            updateStatus()
            return
        }
        val manager = InitCH340.getUsbManager() ?: return
        val device = InitCH340.getUsbDevice() ?: return
        val permissionIntent = PendingIntent.getBroadcast(
            this,
            0,
            Intent(InitCH340.ACTION_USB_PERMISSION),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        manager.requestPermission(device, permissionIntent)
    }

    private fun showLanguageDialog() {
        val labels = arrayOf(
            getString(R.string.language_system),
            getString(R.string.language_english),
            getString(R.string.language_chinese),
            getString(R.string.language_japanese),
            getString(R.string.language_korean),
        )
        AlertDialog.Builder(this)
            .setTitle(R.string.language_dialog_title)
            .setSingleChoiceItems(labels, AppLocale.selectionIndex()) { dialog, which ->
                dialog.dismiss()
                AppLocale.setLanguage(AppLocale.tags[which])
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun sendData() {
        val text = binding.etContent.text?.toString().orEmpty()
        if (text.isBlank()) {
            toast(getString(R.string.empty_input))
            return
        }

        val isHex = binding.btnFormat.text.toString()
            .equals(getString(R.string.format_hex), ignoreCase = true)
        val result = if (isHex) CH340Util.writeHex(text) else CH340Util.writeAscii(text)

        if (result < 0) {
            val message = when (result) {
                CH340Util.ERROR_INVALID_HEX -> getString(R.string.invalid_hex)
                CH340Util.ERROR_NOT_INITIALIZED -> getString(R.string.device_not_ready)
                else -> getString(R.string.send_failed, result)
            }
            toast(message)
        } else {
            toast(getString(R.string.send_success, result))
        }
    }

    private fun toggleFormat() {
        val nextIsHex = !binding.btnFormat.text.toString()
            .equals(getString(R.string.format_hex), ignoreCase = true)
        binding.btnFormat.text =
            getString(if (nextIsHex) R.string.format_hex else R.string.format_ascii)
        binding.etContent.hint =
            getString(if (nextIsHex) R.string.hint_input_hex else R.string.hint_input_ascii)
    }

    private fun appendReceived(data: ByteArray) {
        val hex = CH340Util.bytesToHexString(data)
        val text = buildString {
            append(timeFormat.format(Date()))
            append(" [")
            append(data.size)
            append(" B] RX: ")
            append(hex)
            append("  |  ")
            append(data.toString(Charsets.UTF_8))
            append('\n')
        }
        binding.tvReceive.append(text)
        binding.scrollReceive.post { binding.scrollReceive.fullScroll(android.view.View.FOCUS_DOWN) }
    }

    private fun updateStatus() {
        val connected = InitCH340.isDeviceOpen()
        binding.tvStatus.setText(
            if (connected) R.string.status_connected else R.string.status_disconnected,
        )
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
