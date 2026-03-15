package com.example.campusrunner.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.example.campusrunner.R
import com.example.campusrunner.data.model.entity.ChatMsg
import com.example.campusrunner.data.source.remote.NetworkClient
import com.example.campusrunner.ui.activity.ChatActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch

object NotificationHelper {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    // 记录当前正在聊天的对象 ID
    // 进入 ChatActivity 时设为 targetId，退出时设为 -1
    var currentChatTargetId: Long = -1

    // 应用内弹窗事件 (Title, Content, TargetId)
    val topPopupFlow = MutableSharedFlow<ChatMsg>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )

    private const val CHANNEL_ID = "chat_msg"
    private var isChannelCreated = false

    /**
     * 处理新消息通知
     * @param context Application Context
     */
    fun onNewMessage(context: Context, msg: ChatMsg) {
        // 1. 如果正在和这个人聊天，标记已读
        if (msg.senderId == currentChatTargetId) {
            scope.launch {
                NetworkClient.apiService.markRead(currentChatTargetId)
            }
        } else {
            // 2. 判断前后台
            if (AppUtil.isForeground()) {
                // 前台 -> 发送顶部弹窗指令
                scope.launch {
                    topPopupFlow.emit(msg)
                }
            } else {
                // 后台 -> 发系统通知栏
                showSystemNotification(context, msg)
            }
        }
    }

    private fun showSystemNotification(context: Context, msg: ChatMsg) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // 8.0+ 必须建渠道
        if (!isChannelCreated) {
            val channel =
                NotificationChannel(CHANNEL_ID, "聊天消息", NotificationManager.IMPORTANCE_HIGH)
            manager.createNotificationChannel(channel)
            isChannelCreated = true
        }

        // 点击跳转 Intent
        val intent = Intent(context, ChatActivity::class.java).apply {
            putExtra("id", msg.senderId)
            putExtra("name", msg.senderNickname)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            msg.senderId.toInt(),
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_logo) // 必填：小图标
            .setContentTitle(msg.senderNickname)
            .setContentText(msg.summary)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL) // 声音震动
            .build()

        // notifyId 用 targetId，这样同一个人的消息会更新，不同人的会并列
        manager.notify(msg.senderId.toInt(), notification)
    }

}