package com.example.campusrunner.data.source.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.campusrunner.data.model.entity.LoginUserInfo
import com.example.campusrunner.data.source.local.dao.LoginUserDao

@Database(
    entities = [LoginUserInfo::class],// 注册表
    version = 1,                       // 版本号
    exportSchema = false               // 不导出 Schema 文件
)
abstract class GlobalDatabase : RoomDatabase() {

    // 暴露 DAO
    abstract fun loginUserDao(): LoginUserDao


    companion object {
        @Volatile
        private var INSTANCE: GlobalDatabase? = null

        fun getDatabase(context: Context): GlobalDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GlobalDatabase::class.java,
                    "campus_runner.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}