package com.junkcleanerplus.antivirusplus.application

import android.app.Application
import android.util.Log

class MyApplication : Application() {


    override fun onCreate() {
        super.onCreate()
    }

    fun printLog(text: String){
        Log.d("aTag", "printLog: ")
    }
}