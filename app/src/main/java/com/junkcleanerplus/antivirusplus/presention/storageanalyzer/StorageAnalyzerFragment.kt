package com.junkcleanerplus.antivirusplus.presention.storageanalyzer

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.junkcleanerplus.antivirusplus.R
import com.junkcleanerplus.antivirusplus.databinding.FragmentStorageAnalyzerBinding
import com.junkcleanerplus.antivirusplus.utils.PieChartData
import kotlinx.coroutines.launch

class StorageAnalyzerFragment : Fragment() {

    private var _binding: FragmentStorageAnalyzerBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStorageAnalyzerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupBackButton()
        analyzeStorage()
    }

    private fun setupBackButton() {
        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun analyzeStorage() {
        binding.progressBar.visibility = View.VISIBLE
        
        lifecycleScope.launch {
            try {
                val analysis = StorageAnalyzerHelper.analyzeStorage(requireContext())
                displayStorageAnalysis(analysis)
            } catch (e: Exception) {
                // Handle error
            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    private fun displayStorageAnalysis(analysis: StorageAnalysis) {
        // Display overview
        binding.tvTotalStorageValue.text = StorageAnalyzerHelper.formatBytes(analysis.totalStorage)
        binding.tvOccupiedStorageValue.text = StorageAnalyzerHelper.formatBytes(analysis.occupiedStorage)
        binding.tvFreeStorageValue.text = StorageAnalyzerHelper.formatBytes(analysis.freeStorage)

        // Prepare pie chart data - only show categories that represent occupied storage
        // Calculate total of all categories
        val totalCategoriesSize = analysis.categories.sumOf { it.size.toDouble() }.toLong()
        
        val chartData = mutableListOf<PieChartData>().apply {
            // Add categories with size > 0
            analysis.categories
                .filter { it.size > 0 }
                .forEach { category ->
                    add(
                        PieChartData(
                            label = category.name,
                            value = category.size.toFloat(),
                            color = category.color
                        )
                    )
                }
            
            // If categories don't add up to occupied storage, add "Unaccounted" category
            // to make the pie chart represent 100% of occupied storage
            if (totalCategoriesSize < analysis.occupiedStorage && analysis.occupiedStorage > 0) {
                val unaccounted = analysis.occupiedStorage - totalCategoriesSize
                if (unaccounted > 0) {
                    add(
                        PieChartData(
                            label = "Unaccounted",
                            value = unaccounted.toFloat(),
                            color = 0xFF666666.toInt() // gray for unaccounted
                        )
                    )
                }
            }
        }

        // Set pie chart data - this will show full circle representing occupied storage breakdown
        binding.pieChartView.setData(chartData)

        // Create legend - show categories first, then free storage separately
        createLegend(analysis, chartData, totalCategoriesSize)
    }

    private fun createLegend(
        analysis: StorageAnalysis,
        chartData: List<PieChartData>,
        totalCategoriesSize: Long
    ) {
        binding.llLegend.removeAllViews()

        // Add categories first (these are shown in the pie chart)
        analysis.categories.forEach { category ->
            if (category.size > 0) {
                addLegendItem(category.name, category.color, category.size)
            }
        }
        
        // Add unaccounted if it exists in chart data
        val unaccountedData = chartData.find { it.label == "Unaccounted" }
        if (unaccountedData != null) {
            val unaccountedSize = analysis.occupiedStorage - totalCategoriesSize
            addLegendItem("Unaccounted", unaccountedData.color, unaccountedSize)
        }
        
        // Add free storage separately at the end (not in pie chart)
        if (analysis.freeStorage > 0) {
            addLegendItem("Free Storage", 0xFF222324.toInt(), analysis.freeStorage)
        }
    }

    private fun addLegendItem(label: String, color: Int, size: Long) {
        val itemLayout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._8sdp), 0, 0)
            }
        }

        // Color indicator
        val colorView = View(requireContext()).apply {
            layoutParams = LinearLayout.LayoutParams(
                resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._16sdp),
                resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._16sdp)
            ).apply {
                setMargins(0, 0, resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._12sdp), 0)
            }
            setBackgroundColor(color)
            // Make it circular by using a drawable or just a square for simplicity
        }

        // Label and size
        val textLayout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        }

        val labelText = TextView(requireContext()).apply {
            text = label
            setTextColor(resources.getColor(R.color.white, null))
            textSize = 12f
        }

        val sizeText = TextView(requireContext()).apply {
            text = StorageAnalyzerHelper.formatBytes(size)
            setTextColor(0x80FFFFFF.toInt())
            textSize = 10f
        }

        textLayout.addView(labelText)
        textLayout.addView(sizeText)
        itemLayout.addView(colorView)
        itemLayout.addView(textLayout)

        binding.llLegend.addView(itemLayout)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

