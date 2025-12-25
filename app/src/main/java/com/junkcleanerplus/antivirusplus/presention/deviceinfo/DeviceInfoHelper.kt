package com.junkcleanerplus.antivirusplus.presention.deviceinfo

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.telephony.TelephonyManager
import android.util.DisplayMetrics
import android.view.WindowManager
import java.io.File
import java.io.RandomAccessFile
import java.util.Locale
import kotlin.math.pow
import kotlin.math.sqrt

object DeviceInfoHelper {

    // Phone Information
    fun getDeviceModel(): String = Build.MODEL
    
    fun getManufacturer(): String = Build.MANUFACTURER.replaceFirstChar { 
        if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() 
    }
    
    fun getAndroidVersion(): String = Build.VERSION.RELEASE
    
    fun getApiLevel(): Int = Build.VERSION.SDK_INT
    
    fun getBuildNumber(): String = Build.DISPLAY
    
    fun getScreenSize(context: Context): String {
        val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val displayMetrics = DisplayMetrics()
        windowManager.defaultDisplay.getMetrics(displayMetrics)
        
        val widthInches = displayMetrics.widthPixels / displayMetrics.xdpi
        val heightInches = displayMetrics.heightPixels / displayMetrics.ydpi
        val diagonalInches = sqrt(widthInches.pow(2) + heightInches.pow(2))
        
        return String.format(Locale.US, "%.1f\"", diagonalInches)
    }

    // Storage Information
    fun getTotalRAM(context: Context): String {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memoryInfo = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memoryInfo)
        val totalRAM = memoryInfo.totalMem / (1024 * 1024 * 1024)
        return "$totalRAM GB"
    }
    
    fun getAvailableRAM(context: Context): String {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memoryInfo = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memoryInfo)
        val availableRAM = memoryInfo.availMem / (1000 * 1000 * 1000)
        return "$availableRAM GB"
    }
    
    fun getTotalInternalStorage(): String {
        val stat = StatFs(Environment.getDataDirectory().path)
        val totalBytes = stat.blockCountLong * stat.blockSizeLong
        return formatBytes(totalBytes)
    }
    
    fun getUsedInternalStorage(): String {
        val stat = StatFs(Environment.getDataDirectory().path)
        val totalBytes = stat.blockCountLong * stat.blockSizeLong
        val availableBytes = stat.availableBlocksLong * stat.blockSizeLong
        val usedBytes = totalBytes - availableBytes
        return formatBytes(usedBytes)
    }
    
    fun getAvailableInternalStorage(): String {
        val stat = StatFs(Environment.getDataDirectory().path)
        val availableBytes = stat.availableBlocksLong * stat.blockSizeLong
        return formatBytes(availableBytes)
    }
    
    fun getSDCardStatus(): String {
        return if (Environment.getExternalStorageState() == Environment.MEDIA_MOUNTED) {
            val stat = StatFs(Environment.getExternalStorageDirectory().path)
            val totalBytes = stat.blockCountLong * stat.blockSizeLong
            formatBytes(totalBytes)
        } else {
            "None"
        }
    }

    // Battery Information
    fun getBatteryLevel(context: Context): String {
        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val batteryPct = if (level != -1 && scale != -1) {
            (level * 100 / scale.toFloat()).toInt()
        } else {
            0
        }
        return "$batteryPct%"
    }
    
    fun getBatteryHealth(context: Context): String {
        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val health = batteryIntent?.getIntExtra(BatteryManager.EXTRA_HEALTH, -1) ?: -1
        return when (health) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "Good"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Overheat"
            BatteryManager.BATTERY_HEALTH_DEAD -> "Dead"
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Over Voltage"
            BatteryManager.BATTERY_HEALTH_COLD -> "Cold"
            else -> "Unknown"
        }
    }
    
    fun getBatteryTemperature(context: Context): String {
        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val temp = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1) ?: -1
        val tempCelsius = temp / 10.0
        return String.format(Locale.US, "%.1f°C", tempCelsius)
    }
    
    fun getChargingStatus(context: Context): String {
        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        return when (status) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
            BatteryManager.BATTERY_STATUS_DISCHARGING -> "Discharging"
            BatteryManager.BATTERY_STATUS_FULL -> "Full"
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Not Charging"
            else -> "Unknown"
        }
    }

    // Display Information
    fun getScreenResolution(context: Context): String {
        val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val displayMetrics = DisplayMetrics()
        windowManager.defaultDisplay.getMetrics(displayMetrics)
        return "${displayMetrics.widthPixels} x ${displayMetrics.heightPixels}"
    }
    
    fun getScreenDensity(context: Context): String {
        val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val displayMetrics = DisplayMetrics()
        windowManager.defaultDisplay.getMetrics(displayMetrics)
        return "${displayMetrics.densityDpi} DPI"
    }
    
    fun getRefreshRate(context: Context): String {
        val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val refreshRate = windowManager.defaultDisplay.refreshRate
        return String.format(Locale.US, "%.0f Hz", refreshRate)
    }

    // CPU/Hardware Information
    fun getProcessorInfo(): String {
        return try {
            val cpuInfo = File("/proc/cpuinfo")
            if (cpuInfo.exists()) {
                cpuInfo.readLines().find { it.startsWith("Hardware") }
                    ?.substringAfter(":")?.trim() ?: Build.HARDWARE
            } else {
                Build.HARDWARE
            }
        } catch (e: Exception) {
            Build.HARDWARE
        }
    }
    
    fun getCpuCores(): String {
        return Runtime.getRuntime().availableProcessors().toString()
    }
    
    fun getCpuArchitecture(): String {
        return Build.SUPPORTED_ABIS.firstOrNull() ?: "Unknown"
    }

    // Network Information
    fun getCarrierName(context: Context): String {
        return try {
            val telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
            val carrierName = telephonyManager.networkOperatorName
            if (carrierName.isNullOrEmpty()) "Unknown" else carrierName
        } catch (e: SecurityException) {
            "Permission Required"
        } catch (e: Exception) {
            "Unknown"
        }
    }
    
    fun getNetworkType(context: Context): String {
        return try {
            val telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
            when (telephonyManager.networkType) {
                TelephonyManager.NETWORK_TYPE_LTE -> "4G LTE"
                TelephonyManager.NETWORK_TYPE_NR -> "5G"
                TelephonyManager.NETWORK_TYPE_HSPAP, TelephonyManager.NETWORK_TYPE_HSPA -> "3G"
                TelephonyManager.NETWORK_TYPE_EDGE, TelephonyManager.NETWORK_TYPE_GPRS -> "2G"
                else -> "Unknown"
            }
        } catch (e: SecurityException) {
            "Permission Required"
        } catch (e: Exception) {
            "Unknown"
        }
    }
    
    fun getSimStatus(context: Context): String {
        return try {
            val telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
            when (telephonyManager.simState) {
                TelephonyManager.SIM_STATE_READY -> "Ready"
                TelephonyManager.SIM_STATE_ABSENT -> "No SIM"
                TelephonyManager.SIM_STATE_PIN_REQUIRED -> "PIN Required"
                TelephonyManager.SIM_STATE_PUK_REQUIRED -> "PUK Required"
                TelephonyManager.SIM_STATE_NETWORK_LOCKED -> "Network Locked"
                else -> "Unknown"
            }
        } catch (e: SecurityException) {
            "Permission Required"
        } catch (e: Exception) {
            "Unknown"
        }
    }

    // Helper method to format bytes
    private fun formatBytes(bytes: Long): String {
        if (bytes <= 0) return "0 B"
        val units = arrayOf("B", "KB", "MB", "GB", "TB")
        var b = bytes.toDouble()
        var idx = 0
        while (b >= 1000 && idx < units.lastIndex) {
            b /= 1000
            idx++
        }
        return if (b % 1.0 == 0.0) {
            String.format(Locale.US, "%.0f %s", b, units[idx])
        } else {
            String.format(Locale.US, "%.1f %s", b, units[idx])
        }
    }
}
