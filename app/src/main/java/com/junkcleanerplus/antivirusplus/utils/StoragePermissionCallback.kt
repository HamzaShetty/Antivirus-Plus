package com.junkcleanerplus.antivirusplus.utils

/**
 * Interface for storage permission callbacks
 */
interface StoragePermissionCallback {
    /**
     * Called when storage permission is granted
     */
    fun onStoragePermissionGranted()
    
    /**
     * Called when storage permission is denied
     */
    fun onStoragePermissionDenied()
}