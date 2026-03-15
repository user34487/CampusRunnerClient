package com.example.campusrunner.data.model.entity

import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.campusrunner.data.model.request.ChatMsgRequest
import com.example.campusrunner.data.model.response.ChatMsgResponse
import com.example.campusrunner.util.UserInfoUtil
import java.time.Duration
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Entity(
    tableName = "table_chat_msg",
    indices = [Index(value = ["uuid"], unique = true)] // uuid 必须唯一索引
)
data class ChatMsg(

    @PrimaryKey(autoGenerate = true)
    var localId: Long = 0,

    val uuid: String,

    var msgId: Long? = null,
    val senderId: Long,
    val receiverId: Long,

    val content: String,
    val type: Int,

    val createTime: String,
    val isRead: Boolean = false, // 是否已读
    val sendStatus: Int,     // 发送状态：1-失败，0-发送中，1-成功

    val senderNickname: String? = null,
    val senderAvatar: String? = null,
) {

    val summary: String
        @Ignore
        get() = when (type) {
            0 -> content
            1 -> "[图片]"
            2 -> "[视频]"
            3 -> "[语音]"
            4 -> "[位置]"
            else -> "[未知消息]"
        }

    constructor(resp: ChatMsgResponse) : this(
        uuid = resp.uuid,
        msgId = resp.id,
        senderId = resp.senderId,
        receiverId = resp.receiverId,
        content = resp.content,
        type = resp.type,
        createTime = resp.createTime,
        isRead = (resp.isRead == 1),
        sendStatus = 1,
        senderNickname = resp.senderNickname,
        senderAvatar = resp.senderAvatar
    )

    constructor(req: ChatMsgRequest) : this(
        uuid = req.uuid,
        senderId = UserInfoUtil.getUserId(),
        receiverId = req.receiverId,
        content = req.content,
        type = req.type,
        createTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
        sendStatus = 0,
        senderNickname = UserInfoUtil.getUserName(),
        senderAvatar = UserInfoUtil.getUserAvatar(),
    )
}