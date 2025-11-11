package com.junkcleanerplus.antivirusplus.raw_code

import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Environment
import android.util.Log
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.navigation.fragment.findNavController
import com.junkcleanerplus.antivirusplus.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Dispatchers.Main
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.URL

class RawCode {


//    private suspend fun copyAssetsToInternalStorage() {
//        val file = File(requireContext().filesDir, "a.txt")
//        if(!file.exists()) {
//            try {
//                // Open the asset file
//                requireContext().assets.open("virus_definitions.txt").use { input ->
//                    // Create output file
//                    FileOutputStream(file).use { output ->
//                        // Copy the file
//                        input.copyTo(output)
//                        Log.d("Assets", "Successfully copied virus definitions to internal storage")
//                    }
//                }
//
//                // Navigate to home after a short delay
//                delay(1000)
//                withContext(Main) {
//                    findNavController().navigate(R.id.homeFragment)
//                }
//            } catch (e: IOException) {
//                Log.e("Assets", "Failed to copy asset file: ${e.message}")
//                withContext(Main) {
//                    Toast.makeText(requireContext(), "Error loading virus definitions", Toast.LENGTH_SHORT).show()
//                }
//            }
//        } else {
//            delay(1000)
//            withContext(Main) {
//                findNavController().navigate(R.id.homeFragment)
//            }
//        }
//    }

    // Method to copy virus definitions from assets to internal storage if needed
    suspend fun copyVirusDefinitionsFromAssets(context: Context) {
        withContext(Dispatchers.IO) {
            val file = File(context.filesDir, "a.txt")
            if (!file.exists()) {
                try {
                    // Open the asset file
                    context.assets.open("virus_definitions.txt").use { input ->
                        // Create output file
                        FileOutputStream(file).use { output ->
                            // Copy the file
                            input.copyTo(output)
                            Log.d("Assets", "Successfully copied virus definitions to internal storage")
                        }
                    }
                } catch (e: IOException) {
                    Log.e("Assets", "Failed to copy asset file: ${e.message}")
                }
            }
        }
    }

    // Helper method to read virus definitions from internal storage
//    fun readVirusDefinitions(context: Context): List<String> {
//        val file = File(context.filesDir, "a.txt")
//        val definitions = mutableListOf<String>()
//
//        if (file.exists()) {
//            try {
//                file.forEachLine { line ->
//                    // Skip comment lines and empty lines
//                    if (!line.startsWith("#") && line.isNotBlank()) {
//                        definitions.add(line.trim())
//                    }
//                }
//                Log.d("VirusDefinitions", "Loaded ${definitions.size} virus definitions")
//            } catch (e: IOException) {
//                Log.e("VirusDefinitions", "Error reading definitions: ${e.message}")
//            }
//        } else {
//            Log.e("VirusDefinitions", "Definitions file not found")
//        }
//
//        return definitions
//        }
//
//        val downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
//        val downloadId = downloadManager.enqueue(request)
//
//        // Optional: Listen to when download is complete
//        val onComplete = object : BroadcastReceiver() {
//
//
//            override fun onReceive(ctxt: Context, intent: Intent) {
//                val id = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1)
//                if (id == downloadId) {
//                    Toast.makeText(context, "Download complete!", Toast.LENGTH_SHORT).show()
//
//                    // Move file to internal storage if needed
//                    //val externalFile = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), fileName)
//                    val internalFile = File(context.filesDir, fileName)
//
//                    if (internalFile.exists()) {
//                        //Log.d("Download", "File  ${readTextFromFile(internalFile)}")
//
//                        //externalFile.copyTo(internalFile, overwrite = true)
//                        // externalFile.delete()
//                        Log.d("Download", "File moved to internal storage: ${internalFile.absolutePath}")
//                    }
//
//                    context.unregisterReceiver(this)
//                }
//            }
//        }
//
//        ContextCompat.registerReceiver(
//           context,
//            onComplete,
//            IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE),
//            ContextCompat.RECEIVER_EXPORTED
//        )
//    }

    fun readTextFromFile(file: File): String {
        return if (file.exists()) {
            file.readText()
        } else {
            "File not found."
        }
    }

}