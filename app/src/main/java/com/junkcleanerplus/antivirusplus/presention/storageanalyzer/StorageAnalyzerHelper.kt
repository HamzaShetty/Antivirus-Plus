package com.junkcleanerplus.antivirusplus.presention.storageanalyzer

import android.content.Context
import android.content.pm.PackageManager
import android.os.Environment
import android.os.StatFs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

data class StorageCategory(
    val name: String,
    var size: Long = 0L,
    val color: Int
)

data class StorageAnalysis(
    val totalStorage: Long,
    val occupiedStorage: Long,
    val freeStorage: Long,
    val categories: List<StorageCategory>
)

object StorageAnalyzerHelper {
    
    private val imageExtensions = setOf("jpg", "jpeg", "png", "gif", "bmp", "webp", "heic", "heif")
    private val videoExtensions = setOf("mp4", "avi", "mkv", "mov", "wmv", "flv", "webm", "3gp", "m4v")
    private val audioExtensions = setOf("mp3", "wav", "flac", "aac", "ogg", "wma", "m4a", "opus")
    private val pdfExtensions = setOf("pdf")
    private val docExtensions = setOf("doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt", "rtf", "odt", "ods", "odp")
    
    fun getTotalStorage(): Long {
        val stat = StatFs(Environment.getDataDirectory().path)
        return stat.blockCountLong * stat.blockSizeLong
    }
    
    fun getFreeStorage(): Long {
        val stat = StatFs(Environment.getDataDirectory().path)
        return stat.availableBlocksLong * stat.blockSizeLong
    }
    
    fun getOccupiedStorage(): Long {
        return getTotalStorage() - getFreeStorage()
    }
    
    suspend fun analyzeStorage(context: Context): StorageAnalysis = withContext(Dispatchers.IO) {
        val totalStorage = getTotalStorage()
        val freeStorage = getFreeStorage()
        val occupiedStorage = totalStorage - freeStorage
        
        val categories = mutableListOf<StorageCategory>().apply {
            add(StorageCategory("Apps", 0L, 0xFF8A53D9.toInt())) // primary_two
            add(StorageCategory("Photos", 0L, 0xFF03A1A1.toInt())) // primary
            add(StorageCategory("Videos", 0L, 0xFF00C614.toInt())) // green_battery_color
            add(StorageCategory("Audios", 0L, 0xFFFFA800.toInt())) // orange_device_info_color
            add(StorageCategory("PDFs", 0L, 0xFFBB0000.toInt())) // red_junk_color
            add(StorageCategory("Docs", 0L, 0xFF03DAC5.toInt())) // teal_200
            add(StorageCategory("Others", 0L, 0xFF03A1A1.toInt())) // gray for others
        }
        
        // Calculate app storage
        val appSize = calculateAppStorage(context)
        categories[0].size = appSize
        
        // Calculate file storage
        val root = try {
            Environment.getExternalStorageDirectory()
        } catch (e: Exception) {
            null
        }
        
        if (root != null && root.exists() && root.canRead()) {
            val fileSizes = calculateFileStorage(root)
            categories[1].size = fileSizes.images
            categories[2].size = fileSizes.videos
            categories[3].size = fileSizes.audios
            categories[4].size = fileSizes.pdfs
            categories[5].size = fileSizes.docs
            categories[6].size = fileSizes.others
        }
        
        StorageAnalysis(
            totalStorage = totalStorage,
            occupiedStorage = occupiedStorage,
            freeStorage = freeStorage,
            categories = categories
        )
    }
    
    private fun calculateAppStorage(context: Context): Long {
        return try {
            val pm = context.packageManager
            val packages = pm.getInstalledApplications(PackageManager.GET_META_DATA)
            var totalSize = 0L
            
            packages.forEach { appInfo ->
                try {
                    // Include the primary APK size
                    val apkFile = File(appInfo.sourceDir)
                    val dataDir = File(appInfo.dataDir)
                    val publicDir = File(appInfo.publicSourceDir)
                    val nativeDir = File(appInfo.nativeLibraryDir)
                    val protectedDataDir = File(appInfo.deviceProtectedDataDir)

                    if (apkFile.exists()) {
                        totalSize += apkFile.length()

                    }
                    if(dataDir.exists()){
                        totalSize += dataDir.length()
                    }
                    if(publicDir.exists()){
                        totalSize += publicDir.length()
                    }
                    if(nativeDir.exists()){
                        totalSize += nativeDir.length()
                    }


                    if(protectedDataDir.exists()){
                        totalSize += protectedDataDir.length()
                    }

                    
                    // Include sizes of split APKs (common in modern apps/App Bundles)
                    appInfo.splitSourceDirs?.forEach { splitPath ->
                        val splitFile = File(splitPath)
                        if (splitFile.exists()) {
                            totalSize += splitFile.length()
                        }
                    }

                    appInfo.splitPublicSourceDirs?.forEach {
                        val splitFile = File(it)
                        if (splitFile.exists()){
                            totalSize += splitFile.length()
                        }
                    }
                    
                    // Note: We cannot easily access internal /data/data/ package directories
                    // for other apps on Android 6.0+ without special permissions like StorageStatsManager.
                    // This now returns the total installation size of all apps.
                } catch (e: Exception) {
                    // Skip apps/files we can't access
                }
            }
            totalSize
        } catch (e: Exception) {
            0L
        }
    }
    
    private data class FileStorageSizes(
        var images: Long = 0L,
        var videos: Long = 0L,
        var audios: Long = 0L,
        var pdfs: Long = 0L,
        var docs: Long = 0L,
        var others: Long = 0L
    )
    
    private fun calculateFileStorage(root: File): FileStorageSizes {
        val sizes = FileStorageSizes()
        
        try {
            root.walkTopDown().forEach { file ->
                if (file.isFile) {
                    try {
                        val size = file.length()
                        val extension = file.extension.lowercase(Locale.getDefault())
                        
                        when {
                            imageExtensions.contains(extension) -> sizes.images += size
                            videoExtensions.contains(extension) -> sizes.videos += size
                            audioExtensions.contains(extension) -> sizes.audios += size
                            pdfExtensions.contains(extension) -> sizes.pdfs += size
                            docExtensions.contains(extension) -> sizes.docs += size
                            else -> sizes.others += size
                        }
                    } catch (e: Exception) {
                        // Skip files we can't read
                    }
                }
            }
        } catch (e: Exception) {
            // Handle permission errors
        }
        
        return sizes
    }
    
//    private fun getDirectorySize(directory: File): Long {
//        var size = 0L
//        try {
//            if (directory.exists() && directory.isDirectory) {
//                directory.listFiles()?.forEach { file ->
//                    size += if (file.isFile) {
//                        file.length()
//                    } else {
//                        getDirectorySize(file)
//                    }
//                }
//            }
//        } catch (e: Exception) {
//            // Skip directories we can't access
//        }
//        return size
//    }
    
    fun formatBytes(bytes: Long, showDecimals: Boolean = false): String {
        if (bytes <= 0) return "0 B"
        val units = arrayOf("B", "KB", "MB", "GB", "TB")
        var b = bytes.toDouble()
        var idx = 0
        while (b >= 1024 && idx < units.lastIndex) {
            b /= 1024
            idx++
        }
        
        val format = if (showDecimals) "%.1f %s" else "%.0f %s"
        return String.format(Locale.US, format, b, units[idx])
    }
}

