package com.example.campusrunner.data.model.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "table_chat_session")
data class ChatSession(
    @PrimaryKey
    val targetId: Long, // 对方ID (如果是私聊)

    val targetName: String?,
    val targetAvatar: String?,

    var lastMsgContent: String,
    var lastMsgTime: String,
    var unreadCount: Int = 0
)