package com.junkcleanerplus.antivirusplus.dialog

import android.app.Dialog
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Window
import android.view.WindowManager
import android.widget.LinearLayout
import com.junkcleanerplus.antivirusplus.databinding.DialogStoragePermissionBinding
import com.junkcleanerplus.antivirusplus.utils.PermissionUtils

class StoragePermissionDialog(context: Context, private val listener: StoragePermissionListener) : Dialog(context) {

    private lateinit var binding: DialogStoragePermissionBinding
    private val isAndroid11OrAbove = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        binding = DialogStoragePermissionBinding.inflate(LayoutInflater.from(context))
        setContentView(binding.root)
        window?.setBackgroundDrawableResource(android.R.color.transparent)
        val width = (this.context.resources.displayMetrics.widthPixels * 0.85).toInt() // 85% width

        window?.setLayout(width, WindowManager.LayoutParams.WRAP_CONTENT)
        setCancelable(false)

        // Set the permission message based on Android version
        binding.tvPermissionMessage.text = PermissionUtils.getStoragePermissionMessage(isAndroid11OrAbove)

        // Set up button click listeners
        binding.btnDeny.setOnClickListener {
            listener.onPermissionDenied()
            dismiss()
        }

        binding.btnAllow.setOnClickListener {
            listener.onPermissionRequested()
            dismiss()
        }
    }

    interface StoragePermissionListener {
        fun onPermissionRequested()
        fun onPermissionDenied()
    }
}