package com.junkcleanerplus.antivirusplus.presention.menu

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.junkcleanerplus.antivirusplus.R

class SuggestionFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_suggestion, container, false)
        
        val btnBack = view.findViewById<ImageView>(R.id.btnBack)
        val btnSubmit = view.findViewById<Button>(R.id.btnSubmit)
        val etSuggestion = view.findViewById<EditText>(R.id.etSuggestion)

        btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        btnSubmit.setOnClickListener {
            val suggestionText = etSuggestion.text.toString().trim()
            if (suggestionText.isEmpty()) {
                Toast.makeText(requireContext(), "Please enter a suggestion", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Using an email intent to send suggestions
            val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:")
                putExtra(Intent.EXTRA_EMAIL, arrayOf("support@example.com")) // Replace with actual support email if needed
                putExtra(Intent.EXTRA_SUBJECT, "App Suggestion - Antivirus Plus")
                putExtra(Intent.EXTRA_TEXT, suggestionText)
            }

            try {
                startActivity(Intent.createChooser(emailIntent, "Send Email..."))
                Toast.makeText(requireContext(), R.string.thank_you_feedback, Toast.LENGTH_SHORT).show()
                findNavController().navigateUp()
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "No email app found", Toast.LENGTH_SHORT).show()
            }
        }

        return view
    }
}
