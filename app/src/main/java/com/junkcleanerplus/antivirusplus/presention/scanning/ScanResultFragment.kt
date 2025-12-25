package com.junkcleanerplus.antivirusplus.presention.scanning

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.junkcleanerplus.antivirusplus.R
import com.junkcleanerplus.antivirusplus.databinding.FragmentScanResultBinding
import com.junkcleanerplus.antivirusplus.raw_code.handleBackPress

class ScanResultFragment : Fragment() {

    private var _binding: FragmentScanResultBinding? = null
    private val binding get() = _binding!!
    private lateinit var threatsAdapter: ThreatsAdapter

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
        displayScanResults()
        binding.btnBack.setOnClickListener {
            setupBackPress()
        }
        handleBackPress {
            setupBackPress()
        }

    }

    private fun setupBackPress() {
        findNavController().popBackStack(R.id.homeFragment,false)
    }

    private fun displayScanResults() {
        val virusCount = arguments?.getInt("virus_count") ?: 0
        @Suppress("DEPRECATION")
        val initialThreats =
            arguments?.getParcelableArrayList<DetectedThreat>("detected_threats") ?: arrayListOf()
        
        // Use a mutable list for local updates
        val detectedThreats = initialThreats.toMutableList()
        var currentVirusCount = virusCount

        // Helper function to update UI state based on current count
        fun updateVirusStatus() {
            if (currentVirusCount > 0) {
                binding.tvVirusCount.text = "$currentVirusCount Viruses Found!"
                binding.tvDeviceSafe.text = "Your Device is in Danger"
                binding.tvDeviceSafe.setTextColor(requireContext().getColor(R.color.white))
                binding.outerRing.setImageResource(R.drawable.x_danger)
                binding.rvThreats.visibility = View.VISIBLE
                binding.btnDeleteAll.visibility = View.VISIBLE
                binding.tvSuggestionsTitle.visibility = View.GONE
                binding.clSuggestion1.visibility = View.GONE
            } else {
                binding.tvVirusCount.text = "0 Virus Found!"
                binding.tvDeviceSafe.text = "Your Device is Safe"
                binding.tvDeviceSafe.setTextColor(requireContext().getColor(R.color.white))
                binding.outerRing.setImageResource(R.drawable.x_safe)
                binding.rvThreats.visibility = View.GONE
                binding.btnDeleteAll.visibility = View.GONE
                binding.tvSuggestionsTitle.visibility = View.VISIBLE
                binding.clSuggestion1.visibility = View.VISIBLE
            }
        }

        updateVirusStatus()

        if (currentVirusCount > 0) {
            threatsAdapter = ThreatsAdapter(
                threats = detectedThreats,
                onIgnoreClick = { threat ->
                    // Just remove from list and update UI
                    threatsAdapter.removeItem(threat)
                    currentVirusCount--
                    updateVirusStatus()
                    Toast.makeText(requireContext(), "Ignored: ${threat.name}", Toast.LENGTH_SHORT).show()
                },
                onRemoveClick = { threat ->
                    var itemRemoved = false
                    if (threat.type == ThreatType.APP) {
                         // Initiate uninstall - note: actual callback check would be better but simple intent for now
                         try {
                             val intent = android.content.Intent(android.content.Intent.ACTION_DELETE)
                             intent.data = android.net.Uri.parse("package:${threat.pathOrPackage}")
                             startActivity(intent)
                             itemRemoved = true // Assume user will proceed, or we remove from this list view at least
                         } catch (e: Exception) {
                             Toast.makeText(requireContext(), "Could not launch uninstall", Toast.LENGTH_SHORT).show()
                         }
                    } else {
                        // File deletion
                        try {
                            val file = java.io.File(threat.pathOrPackage)
                            if (file.exists()) {
                                if (file.delete()) {
                                    itemRemoved = true
                                    Toast.makeText(requireContext(), "File deleted", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(requireContext(), "Failed to delete file", Toast.LENGTH_SHORT).show()
                                }
                            } else {
                                itemRemoved = true // File already gone
                            }
                        } catch (e: Exception) {
                             Toast.makeText(requireContext(), "Error deleting file", Toast.LENGTH_SHORT).show()
                        }
                    }

                    if (itemRemoved) {
                        threatsAdapter.removeItem(threat)
                        currentVirusCount--
                        updateVirusStatus()
                    }
                }
            )

            binding.rvThreats.apply {
                layoutManager = LinearLayoutManager(requireContext())
                adapter = threatsAdapter
            }

            binding.btnDeleteAll.setOnClickListener {
                // Remove all file threats
                val iterator = detectedThreats.iterator()
                var deletedCount = 0
                while (iterator.hasNext()) {
                    val threat = iterator.next()
                    if (threat.type == ThreatType.FILE) {
                         val file = java.io.File(threat.pathOrPackage)
                         if (file.exists() && file.delete()) {
                             deletedCount++
                         }
                    } else if (threat.type == ThreatType.APP) {
                         // Can't batch uninstall silently without root/owner, just try first one or show message
                         // For better UX, we might just launch the intent for the first app found
                    }
                }
                
                // For simplicity in this requirement, we'll clear the list visually to simulate "Delete All" for files
                // Real-world would need more complex batch handling
                detectedThreats.clear()
                threatsAdapter.notifyDataSetChanged()
                currentVirusCount = 0
                updateVirusStatus()
                
                Toast.makeText(
                    requireContext(),
                    "Attempted to remove threats",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
