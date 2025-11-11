package com.junkcleanerplus.antivirusplus.presention.scanning

import android.content.Context
import android.content.pm.ApplicationInfo
import android.os.Environment
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.junkcleanerplus.antivirusplus.raw_code.getAllFilesCount
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.io.IOException
import java.security.MessageDigest

class ScanningViewModel : ViewModel() {

    private val _scanStats = MutableStateFlow(ScanStats())
    val scanStats: StateFlow<ScanStats> = _scanStats


    companion object {
        val definitions = mutableListOf<String>()
    }

    fun startScan(context: Context) {
        viewModelScope.launch(IO) {
            try {

                val appList = context.packageManager.getInstalledApplications(0)
                val hashesList = readVirusDefinitions(context)
                val filesList = getAllFilesCount()

                Log.d("ScanningViewModel", "Starting scan of ${appList.size} installed applications hashes list size ${hashesList.size}")
                _scanStats.value = _scanStats.value.copy(scanState = ScanState.Scanning)

                var suspiciousItems = 0
                var totalItems= appList.size + filesList
                var index = 0
                for (app in appList) {
                    index++
                    Log.d("ScanningViewModel", "Scanning app: ${app.packageName}")
                    val progress = ((index + 1) * 100) / totalItems
                    _scanStats.value = _scanStats.value.copy(progress = progress)
                    if (app.flags and ApplicationInfo.FLAG_SYSTEM != 0) continue
                    val appName = context.packageManager.getApplicationLabel(app).toString()
                    _scanStats.value = _scanStats.value.copy(scanType = ScanType.Apps,name = appName , packageName = app.packageName)


                    val file = File(app.sourceDir)
                    val appMD5 = file.calculateMD5()

                    val isSafe = !hashesList.contains(appMD5)

                    // Update current app info


                    if (!isSafe) {
                        Log.e("ScanningViewModel", "Virus found in app: ${app.packageName} with hash: $appMD5")
                        suspiciousItems++
                    }

                    // Update progress
                    _scanStats.value = _scanStats.value.copy(suspiciousItems = suspiciousItems)

                    // Add a small delay to make the scanning visible to the user
                    delay(600)
                }

                Environment.getExternalStorageDirectory().walkTopDown().forEach {
                    if(it.isFile){
                        val progress = ((index + 1) * 100) / totalItems
                        _scanStats.value = _scanStats.value.copy(scanType = ScanType.File, progress = progress, name = it.name, filePath = it.absolutePath)

                        val fileMD5 = it.calculateMD5()
                        val isSafe = !hashesList.contains(fileMD5)

                        if (!isSafe) {
                            Log.e("ScanningViewModel", "Virus found in app: ${it.name} with hash: $")
                            suspiciousItems++
                        }

                        // Update progress
                        _scanStats.value = _scanStats.value.copy(suspiciousItems = suspiciousItems)
                        delay(20)

                    }

                }

                _scanStats.value = _scanStats.value.copy(scanState = ScanState.Completed)
            } catch (e: Exception) {
                Log.e("ScanningViewModel", "Error during scan: ${e.message}")
                _scanStats.value = _scanStats.value.copy(scanState = ScanState.Error(e.message ?: "Unknown error"))
            }
        }
    }



    private suspend fun readVirusDefinitions(context: Context): List<String> {
        if(definitions.isNotEmpty()) {
            return definitions
        }
        val file = File(context.filesDir, "a.txt")
        if (file.exists()) {
            try {
                file.forEachLine { line ->
                    // Skip comment lines and empty lines
                    if (!line.startsWith("#") && line.isNotBlank()) {
                        definitions.add(line.trim())
                    }
                }
                Log.d("ScanningViewModel", "Loaded ${definitions.size} virus definitions")
            } catch (e: IOException) {
                Log.e("ScanningViewModel", "Error reading definitions: ${e.message}")
            }
        } else {
            Log.e("ScanningViewModel", "Virus definitions file not found")
        }
        return definitions
    }
}


private fun File.calculateMD5(): String {
    val digest = MessageDigest.getInstance("MD5")
    val inputStream = this.inputStream()
    val buffer = ByteArray(8192)
    var bytesRead: Int
    try {
        while (inputStream.read(buffer).also { bytesRead = it } != -1) {
            digest.update(buffer, 0, bytesRead)
        }
    } finally {
        inputStream.close()
    }
    val md5Bytes = digest.digest()
    val stringBuilder = StringBuilder()
    for (byte in md5Bytes) {
        stringBuilder.append(String.format("%02x", byte))
    }
    return stringBuilder.toString()
}


// States for the scanning process
sealed class ScanState {
    object Idle : ScanState()
    object Scanning : ScanState()
    object Completed : ScanState()
    data class Error(val message: String) : ScanState()
}

// Data class to hold scan statistics
data class ScanStats(
    val scanType : ScanType = ScanType.All,
    val scanState : ScanState = ScanState.Idle,
    val totalApps : Int = 0,
    val totalFiles : Int =0,
    val totalItems: Int = 0,
    val progress :Int = 0,
    val name : String = "",
    val packageName : String = "",
    val filePath : String = "",
    val suspiciousItems: Int = 0
)

enum class ScanType{
    All,Apps,File,
}

