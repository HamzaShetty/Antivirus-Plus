package com.junkcleanerplus.antivirusplus.utils

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

object PermissionUtils {

    const val STORAGE_PERMISSION_REQUEST_CODE = 1001
    const val MANAGE_STORAGE_PERMISSION_REQUEST_CODE = 1002

    /**
     * Checks if the app has the required storage permissions based on Android version
     */
    fun hasStoragePermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // Android 11+ (API 30+) - Check for MANAGE_EXTERNAL_STORAGE
            Environment.isExternalStorageManager()
        } else {
            // Android 10 and below (API 29-) - Check for READ/WRITE_EXTERNAL_STORAGE
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED &&
                    ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
        }
    }

    /**
     * Requests the appropriate storage permissions based on Android version
     */
    fun requestStoragePermission(activity: Activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // Android 11+ (API 30+) - Request MANAGE_EXTERNAL_STORAGE
            try {
                val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                intent.addCategory("android.intent.category.DEFAULT")
                intent.data = Uri.parse("package:${activity.packageName}")
                activity.startActivityForResult(intent, MANAGE_STORAGE_PERMISSION_REQUEST_CODE)
            } catch (e: Exception) {
                // If the above doesn't work, try the general storage settings
                val intent = Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
                activity.startActivityForResult(intent, MANAGE_STORAGE_PERMISSION_REQUEST_CODE)
            }
        } else {
            // Android 10 and below (API 29-) - Request READ/WRITE_EXTERNAL_STORAGE
            ActivityCompat.requestPermissions(
                activity,
                arrayOf(
                    Manifest.permission.READ_EXTERNAL_STORAGE,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                ),
                STORAGE_PERMISSION_REQUEST_CODE
            )
        }
    }

    /**
     * Gets the appropriate permission message based on Android version
     */
    fun getStoragePermissionMessage(isAndroid11OrAbove: Boolean): String {
        return if (isAndroid11OrAbove) {
            "Smart Scan needs manage all storage permission to access and help you scan your device"
        } else {
            "Smart Scan needs storage permission to access and help you scan your device"
        }
    }
}