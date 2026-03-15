package com.example.campusrunner.service

import android.content.Intent
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.campusrunner.data.model.entity.ChatMsg
import com.example.campusrunner.data.model.entity.ChatSession
import com.example.campusrunner.data.model.response.ChatMsgResponse
import com.example.campusrunner.data.source.local.DbManager
import com.example.campusrunner.data.source.remote.NetworkClient
import com.example.campusrunner.data.source.remote.WebSocketManager
import com.example.campusrunner.util.NotificationHelper
import com.example.campusrunner.util.UserInfoUtil
import kotlinx.coroutines.launch

class ChatService : LifecycleService() {

    override fun onCreate() {
        super.onCreate()

        WebSocketManager.connect()

        // 2. 监听消息流 (MessageFlow)
        // 这里的消息已经是解析好的 ChatMsgResponse
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                WebSocketManager.messageFlow.collect { resp ->
                    handleIncomingMessage(resp)
                }
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        // START_STICKY: 如果被系统杀掉，会自动重启
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        WebSocketManager.close()
        WebSocketManager.destroy()
    }

    /**
     * 处理收到的新消息
     * 核心原则：先存库，再通知
     */
    private suspend fun handleIncomingMessage(resp: ChatMsgResponse) {
        val myId = UserInfoUtil.getUserId()

        // === 特殊处理：已读回执 (Type=10) ===
        if (resp.type == 10) {
            // 这条回执表示：receiverId (我) 发给 senderId (对方) 的消息，对方已读了
            // 所以我们要更新：senderId=我, receiverId=对方 的消息状态
            DbManager.chatDao().markMyMessagesAsRead(
                myId = myId,
                targetId = resp.senderId // 这里的 senderId 是发回执的人(即对方)
            )
            return // 回执不需要存库显示，处理完直接结束
        }


        // A. 转换实体
        val msg = ChatMsg(resp)
        val exists = DbManager.chatDao().getMsgByUuid(resp.uuid)
        if (exists != null) {
            if (exists.msgId != null) {
                if (exists == msg) {
                    return
                }

                if (exists.isRead) {
                    return
                }

                DbManager.chatDao().insertOrUpdateMsg(msg)
                return
            }
        }

        // B. 存入消息表
        DbManager.chatDao().insertOrUpdateMsg(msg)

        // C. 更新会话表 (Session)
        // 逻辑：如果是别人发给我的 -> 对方就是 targetId
        // 如果是我发给别人的(多端同步) -> 接收者是 targetId
        val targetId = if (msg.senderId == myId) msg.receiverId else msg.senderId

        // 查找旧会话以累加未读数
        val oldSession = DbManager.chatDao().getSession(targetId)
        var name: String?
        var avatar: String?
        var count: Int
        if (oldSession == null) {
            val user = NetworkClient.apiService.getOtherUserInfo(targetId).data
            name = user?.nickname
            avatar = user?.avatar
            count = if (msg.senderId == myId) 0 else 1
        } else {
            name = oldSession.targetName
            avatar = oldSession.targetAvatar
            if (name == null || avatar == null) {
                val user = NetworkClient.apiService.getOtherUserInfo(targetId).data
                name = user?.nickname
                avatar = user?.avatar
            }
            // 判断是否需要增加未读数
            // 如果是我发的(多端同步)，未读数不加；如果是别人发的，加1
            // 注意：如果当前正好在聊天窗口，ChatActivity 会负责清零，这里先无脑加
            count = if (msg.senderId == myId) 0 else oldSession.unreadCount + 1
        }

        val session = ChatSession(
            targetId = targetId,
            targetName = name,
            targetAvatar = avatar,
            lastMsgContent = msg.summary,
            lastMsgTime = msg.createTime,
            unreadCount = count
        )
        DbManager.chatDao().insertSession(session)

        // D. 全局通知 (交给 NotificationHelper 决策)
        // 只有别人发给我的消息才弹窗，自己发的(多端同步)不弹
        if (msg.senderId != myId) {
            NotificationHelper.onNewMessage(this@ChatService, msg)
        }
    }
}