package com.example.campusrunner.util

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

/**
 * 通用 SharedPreferences 工具类
 */
object SPUtil {
    private const val FILE_NAME = "campus_runner_sp"
    private lateinit var sp: SharedPreferences

    // 在 Application 的 onCreate 中初始化
    fun init(context: Context) {
        sp = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
    }

    // 保存数据

    fun putString(key: String, value: String) {
        sp.edit { putString(key, value) }
    }

    fun putBoolean(key: String, value: Boolean) {
        sp.edit { putBoolean(key, value) }
    }

    fun putInt(key: String, value: Int) {
        sp.edit { putInt(key, value) }
    }

    fun putLong(key: String, value: Long) {
        sp.edit { putLong(key, value) }
    }


    // 获取数据

    fun getString(key: String, defValue: String? = null): String? {
        return sp.getString(key, defValue)
    }

    fun getBoolean(key: String, defValue: Boolean = false): Boolean {
        return sp.getBoolean(key, defValue)
    }

    fun getInt(key: String, defValue: Int = 0): Int {
        return sp.getInt(key, defValue)
    }

    fun getLong(key: String, defValue: Long = 0L): Long {
        return sp.getLong(key, defValue)
    }


    // 移除与清除

    fun remove(key: String) {
        sp.edit { remove(key) }
    }

    fun clear() {
        sp.edit { clear() }
    }
}