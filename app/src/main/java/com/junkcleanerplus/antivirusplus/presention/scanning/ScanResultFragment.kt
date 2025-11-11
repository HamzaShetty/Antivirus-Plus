package com.junkcleanerplus.antivirusplus.presention.scanning

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.junkcleanerplus.antivirusplus.R
import com.junkcleanerplus.antivirusplus.databinding.FragmentScanResultBinding

class ScanResultFragment : Fragment() {

    private var _binding: FragmentScanResultBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentScanResultBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupBackButton()
        displayScanResults()
        setupSuggestions()
    }

    private fun setupBackButton() {
        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun displayScanResults() {
        val virusCount = arguments?.getInt("virus_count")?:0
        
        // Update virus count text
        binding.tvVirusCount.text = if (virusCount == 0) {
            "0 Virus Found!"
        } else {
            "$virusCount Virus Found!"
        }

        // Update device safe message based on virus count
        if (virusCount > 0) {
            binding.tvDeviceSafe.text = "Threats Detected"
            binding.tvDeviceSafe.setTextColor(requireContext().getColor(R.color.white))
        } else {
            binding.tvDeviceSafe.text = "Your Device is Safe"
            binding.tvDeviceSafe.setTextColor(requireContext().getColor(R.color.white))
        }
    }

    private fun setupSuggestions() {
        // Set up junk files suggestion card
        binding.cardJunkFiles.setOnClickListener {
            // Navigate to junk files screen or perform action
            // For now, just show a placeholder
        }

        binding.btnClearJunk.setOnClickListener {
            // Navigate to junk cleaner screen
            // You can add navigation here when that screen is ready
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

