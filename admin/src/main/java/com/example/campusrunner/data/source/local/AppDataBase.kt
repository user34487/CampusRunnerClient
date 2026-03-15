package com.example.campusrunner.data.source.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.campusrunner.data.model.entity.LoginAdminInfo
import com.example.campusrunner.data.source.local.dao.LoginAdminDao

@Database(
    entities = [LoginAdminInfo::class], // 注册表
    version = 1,                       // 版本号
    exportSchema = false               // 不导出 Schema 文件
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun loginAdminDao(): LoginAdminDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "campus_runner.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}