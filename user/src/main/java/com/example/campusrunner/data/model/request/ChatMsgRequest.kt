package com.example.campusrunner.data.model.request

import java.util.UUID

data class ChatMsgRequest(
    val uuid: String,
    val receiverId: Long,
    val content: String,
    val type: Int
) {

    companion object {
        fun create(receiverId: Long, content: String, type: Int): ChatMsgRequest {
            val uuid = UUID.randomUUID().toString()
            return ChatMsgRequest(uuid, receiverId, content, type)
        }
    }
}