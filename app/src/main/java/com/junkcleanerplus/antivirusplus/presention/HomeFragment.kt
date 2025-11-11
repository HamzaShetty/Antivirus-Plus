package com.junkcleanerplus.antivirusplus.presention

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import com.junkcleanerplus.antivirusplus.R
import com.junkcleanerplus.antivirusplus.databinding.FragmentHomeBinding
import com.junkcleanerplus.antivirusplus.utils.StoragePermissionCallback
import com.junkcleanerplus.antivirusplus.utils.StoragePermissionHandler
import com.junkcleanerplus.antivirusplus.utils.StoragePermissionManager


// In your HomeFragment.kt
class HomeFragment : Fragment() {

    private lateinit var binding: FragmentHomeBinding
    private lateinit var permissionManager: StoragePermissionManager



    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }



    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        permissionManager = StoragePermissionManager(this)

        // Set up scan button click listener
        binding.ivScanNow.setOnClickListener {
            checkPermissionAndNavigate()
        }

    }
    private fun checkPermissionAndNavigate() {
        permissionManager.requestStoragePermission(object : StoragePermissionCallback {
            override fun onStoragePermissionGranted() {
                // Navigate to scanning fragment
                findNavController().navigate(R.id.scanningFragment)
            }

            override fun onStoragePermissionDenied() {
                // Stay on current fragment, maybe show a message
            }
        })
    }
}