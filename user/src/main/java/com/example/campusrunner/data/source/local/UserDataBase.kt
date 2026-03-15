package com.example.campusrunner.data.source.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.campusrunner.data.model.entity.ChatMsg
import com.example.campusrunner.data.model.entity.ChatSession
import com.example.campusrunner.data.source.local.dao.ChatDao

@Database(
    entities = [ChatMsg::class, ChatSession::class],// 注册表
    version = 1,                       // 版本号
    exportSchema = false               // 不导出 Schema 文件
)
abstract class UserDatabase : RoomDatabase() {

    // 暴露 DAO
    abstract fun chatDao(): ChatDao
}