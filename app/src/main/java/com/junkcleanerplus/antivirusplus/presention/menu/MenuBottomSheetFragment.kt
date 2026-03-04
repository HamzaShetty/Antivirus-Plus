package com.junkcleanerplus.antivirusplus.presention.menu

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.navigation.fragment.findNavController
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.junkcleanerplus.antivirusplus.R

class MenuBottomSheetFragment : BottomSheetDialogFragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_menu_bottom_sheet, container, false)

        // Cards
        val cardRateApp = view.findViewById<View>(R.id.cardRateApp)
        val cardSuggestions = view.findViewById<View>(R.id.cardSuggestions)
        val cardExitApp = view.findViewById<View>(R.id.cardExitApp)

        // Footer views
        val tvPrivacyPolicy = view.findViewById<TextView>(R.id.tvPrivacyPolicy)
        val tvVersion = view.findViewById<TextView>(R.id.tvVersion)

        // Show dynamic version
        try {
            val pInfo = requireContext().packageManager.getPackageInfo(requireContext().packageName, 0)
            tvVersion.text = "Version ${pInfo.versionName}"
        } catch (e: Exception) {
            tvVersion.text = "Version 1.0.0"
        }

        // Rate App
        cardRateApp.setOnClickListener {
            val ratingDialog = RatingDialog(requireContext())
            ratingDialog.show()
            dismiss()
        }

        // Suggestions
        cardSuggestions.setOnClickListener {
            findNavController().navigate(R.id.suggestionFragment)
            dismiss()
        }

        // Privacy Policy (link text)
        tvPrivacyPolicy.setOnClickListener {
            val url = "https://example.com/privacy-policy" // Replace with real URL
            val intent = Intent(Intent.ACTION_VIEW)
            intent.data = Uri.parse(url)
            try {
                startActivity(intent)
            } catch (e: ActivityNotFoundException) {
                Toast.makeText(requireContext(), "No browser found", Toast.LENGTH_SHORT).show()
            }
            dismiss()
        }

        // Exit App
        cardExitApp.setOnClickListener {
            dismiss()
            requireActivity().finishAffinity()
        }

        return view
    }
}
