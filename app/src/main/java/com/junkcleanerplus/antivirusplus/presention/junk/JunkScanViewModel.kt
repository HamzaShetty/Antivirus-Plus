package com.junkcleanerplus.antivirusplus.presention.junk

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import android.os.Environment
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.junkcleanerplus.antivirusplus.raw_code.getAllFilesCount
import kotlinx.coroutines.Job
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.lang.SecurityException
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.roundToInt



class JunkScanViewModel : ViewModel() {

    private val _scanState = MutableStateFlow<JunkScanState>(JunkScanState.Idle)
    val scanState = _scanState.asStateFlow()
    private var scanJob: Job? = null

    private val junkExtensions = setOf("tmp", "temp", "log", "exo", "thumb", "thumbnail", "bak", "old")
    private val junkNameContains = listOf("cache", "tmp", "thumbnail", "thumb", "residual", "trash", "temp", "cache")
    private val emitEvery = 200 // emit progress every N files (tweakable)

    /**
     * Start scanning the whole external storage using Environment.getExternalStorageDirectory().
     * NOTE: requires appropriate permissions (MANAGE_EXTERNAL_STORAGE on Android 11+), otherwise many files will be inaccessible.
     */
    fun startScan() {
        if (scanJob?.isActive == true) return
        scanJob = viewModelScope.launch(Dispatchers.IO) {
            try {
                _scanState.value = JunkScanState.Started
                _scanState.value = JunkScanState.Fetching

                // Root: external storage
                val root = try {
                    Environment.getExternalStorageDirectory() // deprecated in API 29+, but used per request
                } catch (se: SecurityException) {
                    _scanState.value = JunkScanState.Error("Access denied to external storage: ${se.message}")
                    return@launch
                } catch (t: Throwable) {
                    _scanState.value = JunkScanState.Error("Unable to get external storage root: ${t.message}")
                    return@launch
                }

                if (root == null || !root.exists() || !root.canRead()) {
                    _scanState.value = JunkScanState.Error("External storage root not accessible")
                    return@launch
                }

                // First pass: attempt to count total files to provide percent. This can be slow.
                var totalFiles = 0
                getAllFilesCount { totalFiles = it }

                // Second pass: inspect each file and collect junk. Using walkTopDown() again.
                val foundItems = mutableListOf<JunkItem>()
                val foundBytes = AtomicLong(0)
                var scanned: Long = 0L

                // Use sequence to avoid building giant lists (walkTopDown already returns a Sequence)
                try {
                    val seq = root.walkTopDown()
                    val fileIterator = seq.iterator()
                    var idx = 0
                    while (fileIterator.hasNext()) {
                        val f = try {
                            fileIterator.next()
                        } catch (se: SecurityException) {
                            // skip inaccessible path
                            continue
                        } catch (t: Throwable) {
                            continue
                        }

                        if (!f.exists()) continue
                        if (f.isFile) {
                            scanned++
                            idx++

                            // heuristic check
                            if (looksLikeJunk(f)) {
                                val size = safeFileSize(f)
                                foundItems.add(JunkItem(f.absolutePath, size, identifyType(f)))
                                foundBytes.addAndGet(size)
                            }

                            // emit periodically
                            if (idx % emitEvery == 0 || !fileIterator.hasNext()) {
                                val percent = if (totalFiles > 0) {
                                    ((scanned.toDouble() / totalFiles.toDouble()) * 100.0).roundToInt().coerceIn(0, 100)
                                } else {
                                    // if total unknown, estimate percent by capping at 99 while scanning
                                    ((scanned % 1000).toInt()) // arbitrary placeholder when total unknown
                                }
                                _scanState.value = JunkScanState.Progress(
                                    percent = if (totalFiles > 0) percent else 0,
                                    scannedFiles = scanned,
                                    foundFiles = foundItems.size,
                                    foundSize = foundBytes.get()
                                )
                            }
                        }
                        // continue walking directories (walkTopDown does it automatically)
                    }
                } catch (se: SecurityException) {
                    _scanState.value = JunkScanState.Error("Security exception during scan: ${se.message}")
                    return@launch
                } catch (t: Throwable) {
                    // other I/O errors - still attempt to finish gracefully
                }

                // Completed
                _scanState.value = JunkScanState.Completed(
                    totalFiles = foundItems.size,
                    totalSize = foundBytes.get(),
                    items = foundItems.toList()
                )
            } catch (t: Throwable) {
                _scanState.value = JunkScanState.Error("Scan failed: ${t.message ?: t.javaClass.simpleName}")
            }
        }
    }

    fun stopScan() {
        scanJob?.cancel()
        scanJob = null
        _scanState.value = JunkScanState.Idle
    }

    fun deleteItems(items: List<JunkItem>) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _scanState.value = JunkScanState.Started
                var freed = 0L
                items.forEachIndexed { idx, item ->
                    try {
                        val f = File(item.path)
                        if (f.exists() && f.isFile && f.canWrite()) {
                            val size = safeFileSize(f)
                           // (f.delete())
                            freed += size
                        }
                    } catch (_: Throwable) {}
                    val percent = (((idx + 1).toDouble() / items.size.toDouble()) * 100.0).roundToInt()
                    _scanState.value = JunkScanState.Progress(percent, idx + 1L, items.size, freed)
                }
                _scanState.value = JunkScanState.Completed(items.size, freed, emptyList())
            } catch (t: Throwable) {
                _scanState.value = JunkScanState.Error("Delete failed: ${t.message ?: t.javaClass.simpleName}")
            }
        }
    }

    // Helpers (same heuristics as before)
    private fun looksLikeJunk(file: File): Boolean {
        val name = file.name.lowercase()
        val dotIndex = name.lastIndexOf('.')
        if (dotIndex != -1) {
            val ext = name.substring(dotIndex + 1)
            if (ext in junkExtensions) return true
        }
        for (s in junkNameContains) if (name.contains(s)) return true
        if (name.contains("exo")) return true
        if (file.length() == 0L) return true
        if (name.startsWith("._")) return true
        return false
    }

    private fun identifyType(file: File): String {
        val n = file.name.lowercase()
        return when {
            n.contains("thumbnail") || n.contains("thumb") -> "thumbnail"
            n.contains("exo") -> "exo"
            n.endsWith(".log") -> "log"
            n.endsWith(".tmp") || n.endsWith(".temp") -> "temp"
            n.contains("cache") -> "cache"
            else -> "residual"
        }
    }

    private fun safeFileSize(file: File): Long {
        return try {
            if (!file.exists() || !file.isFile) 0L else file.length()
        } catch (_: Throwable) {
            0L
        }
    }
}

@Parcelize
data class JunkItem(
    val path: String,
    val size: Long,
    val type: String
) : Parcelable

sealed class JunkScanState {
    object Idle : JunkScanState()
    object Started : JunkScanState()
    object Fetching : JunkScanState()
    data class Progress(val percent: Int, val scannedFiles: Long, val foundFiles: Int, val foundSize: Long) : JunkScanState()
    data class Completed(val totalFiles: Int, val totalSize: Long, val items: List<JunkItem>) : JunkScanState()
    data class Error(val message: String) : JunkScanState()
}
