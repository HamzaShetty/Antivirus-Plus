package com.junkcleanerplus.antivirusplus.dialog

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Window
import android.view.WindowManager
import com.junkcleanerplus.antivirusplus.databinding.DialogStopScanBinding

class StopScanDialog(
    context: Context,
    private val listener: StopScanListener
) : Dialog(context) {

    private lateinit var binding: DialogStopScanBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        binding = DialogStopScanBinding.inflate(LayoutInflater.from(context))
        setContentView(binding.root)
        window?.setBackgroundDrawableResource(android.R.color.transparent)
        val width = (this.context.resources.displayMetrics.widthPixels * 0.85).toInt()
        window?.setLayout(width, WindowManager.LayoutParams.WRAP_CONTENT)
        setCancelable(true)

        binding.btnKeepScanning.setOnClickListener {
            listener.onKeepScanning()
            dismiss()
        }

        binding.btnStopScan.setOnClickListener {
            listener.onStopConfirmed()
            dismiss()
        }
    }

    interface StopScanListener {
        fun onStopConfirmed()
        fun onKeepScanning()
    }
}


