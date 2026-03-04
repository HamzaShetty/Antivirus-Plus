package com.junkcleanerplus.antivirusplus.presention.scanning

import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.drawable.Drawable
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.LinearInterpolator
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import com.bumptech.glide.Glide
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.junkcleanerplus.antivirusplus.R
import com.junkcleanerplus.antivirusplus.databinding.FragmentScanningBinding
import com.junkcleanerplus.antivirusplus.dialog.StopScanDialog
import com.junkcleanerplus.antivirusplus.raw_code.handleBackPress
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

class ScanningFragment : Fragment() {

    private lateinit var binding: FragmentScanningBinding
    private val viewModel: ScanningViewModel by viewModels()
    private var isScanning: Boolean = false


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentScanningBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Set up back button
        binding.imageView6.setOnClickListener {
            handleBack()
        }

        // Handle system back press
        handleBackPress {
            handleBack()
        }

        startScanning()
    }
    


    
    private fun startScanning() {
        // Start the scan process in the ViewModel
        viewModel.startScan(requireContext())


        lifecycleScope.launch {
            binding.imageViewScannerLine.AnimateUpAndDown()
        }


        // Observe scan state changes
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {

                viewModel.scanStats.collect { stats ->
                    when (stats.scanState) {
                        is ScanState.Idle -> {
                            isScanning = false
                            binding.tvScanStatus.text = "Ready to scan"
                        }
                        is ScanState.Scanning -> {
                            isScanning = true
                            binding.tvScanStatus.text = String.format(Locale.US,"%.2f%%", stats.progress)
                            binding.tvScanResult.text = "Scanning in progress..."
                            binding.progressBar.progress = stats.progress.toInt()
                            binding.tvCurrentApp.text = stats.name
                            if(stats.scanType == ScanType.Apps){
                                Glide.with(requireContext())
                                    .load( requireContext().getAppIcon(stats.packageName)) // Use a default file icon
                                    .into(binding.imageViewAppIcon)
                            }
                            else{
                                Glide.with(requireContext())
                                    .load(File(stats.filePath)) // Use a default file icon
                                    .into(binding.imageViewAppIcon)
                            }

                        }
                        is ScanState.Completed -> {
                            isScanning = false
                            binding.tvScanStatus.text = "Scan completed"
                            binding.tvScanResult.text = "Your device is secure"
                            binding.tvScanResult.visibility = View.VISIBLE
                            
                            // Keep showing the last app icon or use a success icon
                            if (binding.imageViewAppIcon.drawable == null) {
                                Glide.with(requireContext())
                                    .load(R.drawable.ic_app_default)
                                    .into(binding.imageViewAppIcon)
                            }
                            
                            // Add a slight delay before navigating to result screen
                            delay(1500)
                            // Navigate to scan result screen with virus count and detected threats
                            val virusCount = stats.suspiciousItems
                            findNavController().navigate(
                                R.id.scanResultFragment, 
                                bundleOf(
                                    "virus_count" to virusCount,
                                    "detected_threats" to ArrayList(stats.detectedThreats)
                                )
                            )
                        }
                        is ScanState.Error -> {
                            isScanning = false
                            binding.tvScanStatus.text = "Scan failed"
                            binding.tvScanResult.text = "Error: ${stats.scanState.message}"
                            binding.tvScanResult.visibility = View.VISIBLE
                        }
                    }
                }
            }
        }
        

        

    }

    private fun handleBack() {
        val inProgress = isScanning || viewModel.scanStats.value.scanState is ScanState.Scanning
        if (inProgress) {
            showStopScanDialog()
        } else {
            findNavController().navigateUp()
        }
    }

    private fun showStopScanDialog() {
        StopScanDialog(requireContext(), object : StopScanDialog.StopScanListener {
            override fun onStopConfirmed() {
                viewModel.stopScan()
                findNavController().navigateUp()
            }

            override fun onKeepScanning() {
                // Do nothing, just dismiss
            }
        }).show()
    }

    private fun Context.getAppIcon(packageName: String) : Drawable? {
        return try {
            val applicationInfo = packageManager.getApplicationInfo(packageName, 0)
            applicationInfo.loadIcon(packageManager)
        } catch (e: Exception) {
            getDrawable(R.drawable.ic_app_default)
        }
    }

    suspend fun View.AnimateUpAndDown(){
        val travel = 170f
        val translation = PropertyValuesHolder.ofFloat("translationY", travel, -travel+50)
        val scaleX = PropertyValuesHolder.ofFloat("scaleX",  0.90f, 1f,0.90f)
        val animator = ObjectAnimator.ofPropertyValuesHolder(this, translation, scaleX).apply {
            duration = 600
            repeatMode = ValueAnimator.REVERSE
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
        }

        animator.start()

    }
}