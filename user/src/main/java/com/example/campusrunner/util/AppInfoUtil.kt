package com.example.campusrunner.util

import android.content.Context
import androidx.lifecycle.ProcessLifecycleOwner

object AppInfoUtil {

    private lateinit var appContext: Context

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    val versionName: String?
        get() {
            return try {
                val pm = appContext.packageManager
                val info = pm.getPackageInfo(appContext.packageName, 0)
                info.versionName
            } catch (e: Exception) {
                "未知版本"
            }
        }
}