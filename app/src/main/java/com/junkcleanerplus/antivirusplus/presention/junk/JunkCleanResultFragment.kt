package com.junkcleanerplus.antivirusplus.presention.junk

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.junkcleanerplus.antivirusplus.R
import com.junkcleanerplus.antivirusplus.databinding.FragmentJunkCleanResultBinding
import com.junkcleanerplus.antivirusplus.raw_code.formatBytes

class JunkCleanResultFragment : Fragment() {

    private var _binding: FragmentJunkCleanResultBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentJunkCleanResultBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupBackButton()
        displayCleanupResults()
    }

    private fun setupBackButton() {
        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun displayCleanupResults() {
        val totalSize = arguments?.getLong("total_size") ?: 0L
        val totalFiles = arguments?.getInt("total_files") ?: 0

        // Format and display cleaned size
        val formattedSize = formatBytes(totalSize)
        
        // Update cleaned size text
        binding.tvCleanedSize.text = "$formattedSize Junk Cleaned"
        
        // Update file count
        binding.tvFileCount.text = "$totalFiles files cleaned"
        
        // Set success message
        binding.tvCleanedSuccess.text = "Cleaned Successfully"
        
        // Show checkmark icon (already set in XML)
        binding.ivCheckmark.setImageResource(R.drawable.ic_checkmark)
        
        // Setup feature suggestion card click listeners
        setupFeatureSuggestions()
    }

    private fun setupFeatureSuggestions() {
        // Virus Scanner suggestion
        binding.cardVirusScan.setOnClickListener {
            // Navigate to virus scanner
            findNavController().navigate(R.id.scanningFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
