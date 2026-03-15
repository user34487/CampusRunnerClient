package com.example.campusrunner.data.source.local.dao

import androidx.room.*
import com.example.campusrunner.data.model.entity.ChatMsg
import com.example.campusrunner.data.model.entity.ChatSession
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatDao {

    // ================== 消息表 (table_chat_msg) ==================

    // 插入 (如果 uuid 冲突，直接替换，这能解决重试成功后的更新问题)
    // 因为 ACK 回来的消息 uuid 和本地一样，REPLACE 会自动更新 msgId 和 createTime
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateMsg(msg: ChatMsg)

    // 标记失败
    @Query("UPDATE table_chat_msg SET sendStatus = -1 WHERE uuid = :uuid")
    suspend fun markMsgFailed(uuid: String)

    // 获取消息 (用于重试前检查)
    @Query("SELECT * FROM table_chat_msg WHERE uuid = :uuid")
    suspend fun getMsgByUuid(uuid: String): ChatMsg?

    // --- 核心修改：返回 Flow 实现实时监听 ---
    // UI 层 (ChatActivity) 收集这个 Flow，数据库一变，界面自动变
    @Query(" SELECT * FROM table_chat_msg WHERE (senderId = :myId AND receiverId = :targetId) OR (senderId = :targetId AND receiverId = :myId) ORDER BY createTime DESC LIMIT :limit OFFSET :offset")
    fun getMessagesFlow(myId: Long, targetId: Long, limit: Int, offset: Int): Flow<List<ChatMsg>>

    /**
     * 如果你不想更新时间，只想改状态
     */
    @Query("UPDATE table_chat_msg SET sendStatus = 0 WHERE uuid = :uuid")
    suspend fun resetMsgStatusSending(uuid: String)

    // --- 新增：处理已读回执 (Type=10) ---
    // 收到回执后，把"我发给对方"的所有消息(或指定时间之前的消息)设为已读
    // 简单做法：把所有我发给这个人的未读消息都设为已读
    @Query("UPDATE table_chat_msg SET isRead = 1 WHERE senderId = :myId AND receiverId = :targetId AND isRead = 0")
    suspend fun markMyMessagesAsRead(myId: Long, targetId: Long)

    // --- 新增：处理"我已读对方" ---
    // 进入 ChatActivity 时，把对方发给我的消息设为已读
    @Query("UPDATE table_chat_msg SET isRead = 1 WHERE senderId = :targetId AND receiverId = :myId AND isRead = 0")
    suspend fun markPeerMessagesAsRead(myId: Long, targetId: Long)

    @Query("UPDATE table_chat_msg SET isRead = 1 WHERE receiverId = :targetId AND isRead = 0 AND msgId <= :maxMsgId")
    suspend fun markMessagesAsRead(targetId: Long, maxMsgId: Long)


    // ================== 会话表 (table_chat_session) ==================

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: ChatSession)

    // 会话列表也是 Flow，自动刷新
    @Query("SELECT * FROM table_chat_session ORDER BY lastMsgTime DESC")
    fun getSessionListFlow(): Flow<List<ChatSession>>

    @Query("SELECT * FROM table_chat_session WHERE targetId = :targetId")
    suspend fun getSession(targetId: Long): ChatSession?

    // 清空未读数 (进入 ChatActivity 时调用)
    @Query("UPDATE table_chat_session SET unreadCount = 0 WHERE targetId = :targetId")
    suspend fun clearUnread(targetId: Long)
}