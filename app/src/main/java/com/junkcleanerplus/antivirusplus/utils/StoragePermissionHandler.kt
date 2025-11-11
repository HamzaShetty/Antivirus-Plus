package com.junkcleanerplus.antivirusplus.utils

import android.app.Activity
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.junkcleanerplus.antivirusplus.R
import com.junkcleanerplus.antivirusplus.dialog.StoragePermissionDialog


class StoragePermissionHandler(private val fragment: Fragment) {

    private val permissionListener = object : StoragePermissionDialog.StoragePermissionListener {
        override fun onPermissionRequested() {
            // Request the appropriate storage permission based on Android version
            PermissionUtils.requestStoragePermission(fragment.requireActivity())

            // Check if permission was granted immediately (for Android 10 and below)
            if (PermissionUtils.hasStoragePermission(fragment.requireContext())) {
                navigateToScanningFragment()
            }
        }

        override fun onPermissionDenied() {
            // Do nothing when permission is denied, just stay on the current fragment
        }
    }

    fun showStoragePermissionDialog() {
        // If permission is already granted, navigate directly to scanning fragment
        if (PermissionUtils.hasStoragePermission(fragment.requireContext())) {
            navigateToScanningFragment()
            return
        }

        // Show custom permission dialog
        val dialog = StoragePermissionDialog(fragment.requireContext(), permissionListener)
        dialog.show()
    }

    /**
     * Navigates to the scanning fragment
     */
    private fun navigateToScanningFragment() {
        fragment.findNavController().navigate(R.id.scanningFragment)
    }

    /**
     * Handle activity result for permission requests
     */
    fun handleActivityResult(requestCode: Int) {
        if (requestCode == PermissionUtils.MANAGE_STORAGE_PERMISSION_REQUEST_CODE) {
            if (PermissionUtils.hasStoragePermission(fragment.requireContext())) {
                navigateToScanningFragment()
            }
        }
    }
}