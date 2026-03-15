package com.example.campusrunner.data.model.response

data class ChatMsgResponse(
    val id: Long,
    val uuid: String,
    val senderId: Long,
    val receiverId: Long,

    /**
     * 内容：
     * type=0: 纯文本
     * type=1: 图片URL (/files/chat/img.jpg)
     * type=2: 语音URL (/files/chat/voice.mp3)
     * type=3: 视频URL (/files/chat/video.mp4)
     * type=4: 位置JSON字符串 (例如: {"lat":39.9,"lng":116.4,"addr":"xx小区"})
     */
    val content: String,
    /**
     * 类型: 0-文字, 1-图片, 2-语音, 3-视频, 4-位置
     */
    val type: Int,

    val isRead: Int, // 0-未读
    val createTime: String,
    val senderNickname: String,
    val senderAvatar: String
)