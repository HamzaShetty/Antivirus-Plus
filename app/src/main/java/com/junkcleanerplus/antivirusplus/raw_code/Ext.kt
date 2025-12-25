package com.junkcleanerplus.antivirusplus.raw_code

import android.annotation.SuppressLint
import android.os.Environment
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import java.util.Locale

//fun getAllFilesCount() : Int{
//    return Environment.getExternalStorageDirectory().walkTopDown().count{it.isFile}
//}

@Volatile
var totalFilesCount: Int? = null

//suspend fun getAllFilesCount(): Int = coroutineScope {
//    totalFilesCount?.let { return@coroutineScope it }
//    totalFilesCount = async(IO) {
//        Environment.getExternalStorageDirectory().walkTopDown().count { it.isFile }
//    }.await()
//    totalFilesCount?:0
//}
fun getAllFilesCount(callback : (totalFiles : Int) -> Unit){
    CoroutineScope(IO).launch {
        totalFilesCount?.let { callback(it) }
        totalFilesCount = Environment.getExternalStorageDirectory().walkTopDown().count { it.isFile }
        callback(totalFilesCount?:0)
    }
}

fun formatBytes(bytes: Long, showDecimals: Boolean = false): String {
    if (bytes <= 0) return "0 B"
    val units = arrayOf("B","KB","MB","GB")
    var b = bytes.toDouble()
    var idx = 0
    while (b >= 1024 && idx < units.lastIndex) {
        b /= 1024
        idx++
    }

    val format = if (showDecimals) "%.1f %s" else "%.0f %s"
    return String.format(Locale.US, format, b, units[idx])
}


fun Fragment.handleBackPress(onBackPress : () -> Unit){
    requireActivity().onBackPressedDispatcher.addCallback(
        viewLifecycleOwner, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                // Your back press logic here
               onBackPress()
            }
        })
}