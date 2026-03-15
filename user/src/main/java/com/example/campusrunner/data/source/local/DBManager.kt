package com.example.campusrunner.data.source.local

import android.content.Context
import androidx.room.Room
import com.example.campusrunner.data.source.local.dao.ChatDao
import com.example.campusrunner.data.source.local.dao.LoginUserDao

object DbManager {
    private var appContext: Context? = null

    // 1. 公共库 (单例，永不关闭)
    private var globalDb: GlobalDatabase? = null

    // 2. 私有库 (动态切换)
    private var userDb: UserDatabase? = null

    // 1. App 启动时只需传入 Context
    fun init(context: Context) {
        appContext = context.applicationContext

        // 初始化公共库
        globalDb = GlobalDatabase.getDatabase(appContext!!)
    }

    // 2. 登录成功/切换账号/Splash检测到登录 后调用
    // 根据 userId 创建或打开专属数据库
    fun initUserDb(userId: Long) {
        if (appContext == null) throw IllegalStateException("DbManager context not initialized")

        // 如果已经打开了别人的库，先关掉
        if (userDb != null && userDb?.isOpen == true) {
            userDb?.close()
        }

        userDb = synchronized(this) {
            Room.databaseBuilder(
                appContext!!,
                UserDatabase::class.java,
                "db_user_$userId.db"
            ).build()
        }
    }

    // 3. 退出登录时调用
    fun closeUserDb() {
        userDb?.close()
        userDb = null
    }

    // --- 获取 DAO ---
    // 加个非空检查，防止未登录就调用

    fun chatDao(): ChatDao {
        return userDb?.chatDao()
            ?: throw IllegalStateException("User DB not initialized! Call initUserDb first.")
    }

    fun loginUserDao(): LoginUserDao {
        return globalDb?.loginUserDao()
            ?: throw IllegalStateException("User DB not initialized!")
    }
}