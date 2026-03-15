package com.example.campusrunner.data.source.local

import android.content.Context
import com.example.campusrunner.data.source.local.dao.LoginAdminDao

object DbManager {
    private lateinit var db: AppDatabase

    // 在 BaseApplication 中初始化
    fun init(context: Context) {
        db = AppDatabase.getDatabase(context)
    }

    fun loginAdminDao(): LoginAdminDao {
        checkDbInit()
        return db.loginAdminDao()
    }

    private fun checkDbInit() {
        if (!::db.isInitialized) {
            throw IllegalStateException("DbManager 未初始化！")
        }
    }
}