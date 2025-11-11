package com.junkcleanerplus.antivirusplus.utils

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import com.junkcleanerplus.antivirusplus.dialog.StoragePermissionDialog

/**
 * Manager class for handling storage permissions
 */
class StoragePermissionManager(private val fragment: Fragment) {
    
    private var permissionCallback: StoragePermissionCallback? = null
    
    // Launcher for Android 10 and below permissions
    private val requestPermissionLauncher: ActivityResultLauncher<Array<String>> = 
        fragment.registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            val allGranted = permissions.entries.all { it.value }
            if (allGranted) {
                permissionCallback?.onStoragePermissionGranted()
            } else {
                permissionCallback?.onStoragePermissionDenied()
            }
        }
    
    // Launcher for Android 11+ permissions (via Settings)
    private val manageStorageLauncher: ActivityResultLauncher<Intent> =
        fragment.registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (hasStoragePermission()) {
                permissionCallback?.onStoragePermissionGranted()
            } else {
                permissionCallback?.onStoragePermissionDenied()
            }
        }
    
    /**
     * Shows the storage permission dialog
     */
    fun requestStoragePermission(callback: StoragePermissionCallback) {
        this.permissionCallback = callback
        
        // If permission is already granted, call the callback directly
        if (hasStoragePermission()) {
            callback.onStoragePermissionGranted()
            return
        }
        
        // Show custom permission dialog
        val dialog = StoragePermissionDialog(fragment.requireContext(), object : StoragePermissionDialog.StoragePermissionListener {
            override fun onPermissionRequested() {
                // Request the appropriate storage permission based on Android version
                requestAppropriatePermission()
            }
            
            override fun onPermissionDenied() {
                callback.onStoragePermissionDenied()
            }
        })
        dialog.show()
    }
    
    /**
     * Checks if the app has the required storage permissions
     */
    private fun hasStoragePermission(): Boolean {
        return PermissionUtils.hasStoragePermission(fragment.requireContext())
    }
    
    /**
     * Requests the appropriate permission based on Android version
     */
    private fun requestAppropriatePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // Android 11+ (API 30+) - Request MANAGE_EXTERNAL_STORAGE
            try {
                val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
                    addCategory("android.intent.category.DEFAULT")
                    data = Uri.parse("package:${fragment.requireContext().packageName}")
                }
                manageStorageLauncher.launch(intent)
            } catch (e: Exception) {
                // If the above doesn't work, try the general storage settings
                val intent = Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
                manageStorageLauncher.launch(intent)
            }
        } else {
            // Android 10 and below (API 29-) - Request READ/WRITE_EXTERNAL_STORAGE
            requestPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.READ_EXTERNAL_STORAGE,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                )
            )
        }
    }
}