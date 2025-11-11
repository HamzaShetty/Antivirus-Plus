package com.junkcleanerplus.antivirusplus.raw_code

import android.os.Environment

fun getAllFilesCount() : Int{
    return Environment.getExternalStorageDirectory().walkTopDown().count{it.isFile}
}