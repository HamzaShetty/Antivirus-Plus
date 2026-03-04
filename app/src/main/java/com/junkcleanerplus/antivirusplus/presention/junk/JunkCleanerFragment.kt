package com.junkcleanerplus.antivirusplus.presention.junk

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.junkcleanerplus.antivirusplus.R
import com.junkcleanerplus.antivirusplus.databinding.FragmentJunkCleanerBinding
import com.junkcleanerplus.antivirusplus.raw_code.formatBytes
import com.junkcleanerplus.antivirusplus.dialog.StopScanDialog
import com.junkcleanerplus.antivirusplus.raw_code.handleBackPress


class JunkCleanerFragment : Fragment() {

    private lateinit var binding: FragmentJunkCleanerBinding
    private val vm: JunkScanViewModel by viewModels()
    private var junkItems: List<JunkItem> = emptyList()
    private var isScanning: Boolean = false


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentJunkCleanerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Setup back button
        binding.imageView6.setOnClickListener {
            handleBack()
        }

        // Handle system back press
        handleBackPress {
            handleBack()
        }

        // Start scanning
        vm.startScan()

        // Observe scan state
        lifecycleScope.launchWhenStarted {
            vm.scanState.collect { state ->
                when (state) {
                    is JunkScanState.Idle -> {
                        isScanning = false
                        /* show idle UI */
                    }
                    is JunkScanState.Started -> {
                        isScanning = true
                        /* show spinner / "Scanning started" */
                    }
                    is JunkScanState.Fetching -> {
                        isScanning = true
                        showScanningState()
                        binding.tvProgress.text = "Fetching files..."
                        binding.tvScanStatus.text = "Please wait..."
                        binding.imageViewScannerLine.visibility = View.GONE
                    }
                    is JunkScanState.Progress -> {
                        isScanning = true
                        showScanningState()
                        binding.imageViewScannerLine.visibility = View.VISIBLE
                        binding.tvProgress.text = "${state.percent}%"
                        binding.tvScanStatus.text = "Scanned: ${state.scannedFiles}, Found: ${state.foundFiles}, ${formatBytes(state.foundSize)}"
                    }
                    is JunkScanState.Completed -> {
                        isScanning = false
                        junkItems = state.items
                        showResultState(state.totalSize, state.totalFiles)
                    }
                    is JunkScanState.Error -> {
                        isScanning = false
                        Toast.makeText(requireContext(), state.message, Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    private fun handleBack() {
        val inProgress = isScanning || when (vm.scanState.value) {
            is JunkScanState.Started,
            is JunkScanState.Fetching,
            is JunkScanState.Progress -> true
            else -> false
        }

        if (inProgress) {
            showStopScanDialog()
        } else {
            findNavController().navigateUp()
        }
    }

    private fun showStopScanDialog() {
        StopScanDialog(requireContext(), object : StopScanDialog.StopScanListener {
            override fun onStopConfirmed() {
                vm.stopScan()
                findNavController().navigateUp()
            }

            override fun onKeepScanning() {
                // Do nothing, just dismiss
            }
        }).show()
    }

    private fun showScanningState() {
        // Show scanning UI elements
        binding.imageViewJunkTypebg.visibility = View.VISIBLE
        binding.imageViewAppIcon.visibility = View.VISIBLE
        binding.imageViewScannerLine.visibility = View.VISIBLE
        binding.tvProgress.visibility = View.VISIBLE
        binding.tvScanStatus.visibility = View.VISIBLE
        
        // Hide result UI elements
        binding.tvJunkSize.visibility = View.GONE
        binding.tvUnit.visibility = View.GONE
        binding.tvJunkFound.visibility = View.GONE
        binding.tvDisclaimer.visibility = View.GONE
        binding.btnClean.visibility = View.GONE
        
        // Update title
        binding.textView3.text = "Scanning"
    }

    private fun showResultState(totalSize: Long, totalFiles: Int) {
        // Hide scanning UI elements
        binding.dottedRingView.stop()
        binding.imageViewJunkTypebg.visibility = View.GONE
        binding.imageViewAppIcon.visibility = View.GONE
        binding.imageViewScannerLine.visibility = View.GONE
        binding.tvProgress.visibility = View.GONE
        binding.tvScanStatus.visibility = View.GONE
        
        // Show result UI elements
        binding.tvJunkSize.visibility = View.VISIBLE
        binding.tvUnit.visibility = View.VISIBLE
        binding.tvJunkFound.visibility = View.VISIBLE
        binding.tvDisclaimer.visibility = View.VISIBLE
        binding.btnClean.visibility = View.VISIBLE
        
        // Update title
        binding.textView3.text = "Junk Files"
        
        // Format and display junk size
        val formattedSize = formatBytes(totalSize)
        val parts = formattedSize.split(" ")
        if (parts.size >= 2) {
            binding.tvJunkSize.text = parts[0]
            binding.tvUnit.text = parts[1]
        } else {
            binding.tvJunkSize.text = formattedSize
            binding.tvUnit.text = ""
        }
        
        // Update button text
        binding.btnClean.text = "Clean $formattedSize"
        
        // Handle clean button click
        binding.btnClean.setOnClickListener {
            if (junkItems.isNotEmpty()) {
                performCleanup()
            } else {
                Toast.makeText(
                    requireContext(),
                    "No junk files to clean",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun performCleanup() {
        val totalSize = junkItems.sumOf { it.size }
        val totalFiles = junkItems.size
        
        Toast.makeText(requireContext(), "Cleaning $totalFiles junk files...", Toast.LENGTH_SHORT).show()
        
        // Trigger cleanup via ViewModel
        vm.deleteItems(junkItems)
        
        // Navigate to result screen with cleaned size
        lifecycleScope.launchWhenStarted {
            vm.scanState.collect { state ->
                if (state is JunkScanState.Completed) {
                    // Navigate to junk clean result screen
                    val bundle = Bundle().apply {
                        putLong("total_size", totalSize)
                        putInt("total_files", totalFiles)
                    }
                    findNavController().navigate(
                        R.id.action_junkCleanerFragment_to_junkResultFragment,
                        bundle
                    )
                }
            }
        }
    }
}