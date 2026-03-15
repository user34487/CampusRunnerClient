package com.example.campusrunner.viewmodel.activity

import android.net.Uri
import androidx.lifecycle.viewModelScope
import com.example.campusrunner.base.BaseViewModel
import com.example.campusrunner.data.model.entity.AudioInfo
import com.example.campusrunner.data.model.entity.ChatMsg
import com.example.campusrunner.data.model.entity.MediaType
import com.example.campusrunner.data.model.entity.MsgTask
import com.example.campusrunner.data.model.request.ChatMsgRequest
import com.example.campusrunner.data.source.local.DbManager
import com.example.campusrunner.data.source.remote.NetworkClient
import com.example.campusrunner.util.FileUtil
import com.example.campusrunner.util.MessageDispatcher
import com.example.campusrunner.util.UserInfoUtil
import com.google.gson.Gson
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import java.io.File

class ChatViewModel : BaseViewModel() {

    var targetId = -1L

    val gson = Gson()
    private val myId = UserInfoUtil.getUserId()

    // 1. 消息数据流 (UI 监听这个)
    // 监听数据库变化，limit 初始 50 条，倒序
    lateinit var messages: StateFlow<List<ChatMsg>>

    fun setMessages() {
        messages = DbManager.chatDao()
            .getMessagesFlow(myId, targetId, limit = 50, offset = 0)
            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    }

    // 发文本
    fun sendText(text: String, type: Int) {
        if (type != 0 && type != 4) {
            return
        }
        // 1. 存库
        val req = ChatMsgRequest.create(targetId, text, type)
        val msg = ChatMsg(req)
        request({
            DbManager.chatDao().insertOrUpdateMsg(msg)
        })


        // 2. 直接扔进发送队列
        MessageDispatcher.submitSend(MsgTask.Send(msg))
    }

    // 发图片
    fun sendImage(uri: Uri, mediaType: MediaType, duration: Int = 0) { // 注意：传本地路径
        // 1. 存库 (content = 本地路径，方便 UI 显示)
        val type = when (mediaType) {
            MediaType.IMAGE -> 1
            MediaType.VIDEO -> 2
            MediaType.AUDIO -> 3
            else -> 1
        }

        request({
            val file = FileUtil.getCompressedFile(uri, false)
            if (file != null) {
                val content = if (type == 3) {
                    gson.toJson(AudioInfo(file.absolutePath, duration))
                } else {
                    file.absolutePath
                }

                val req = ChatMsgRequest.create(targetId, content, type)
                val msg = ChatMsg(req)

                DbManager.chatDao().insertOrUpdateMsg(msg)
                MessageDispatcher.submitUpload(MsgTask.Upload(msg, file, mediaType))
            } else {
                errorMsg.emit("文件不存在")
            }
        })
    }

    fun retry(msg: ChatMsg) {
        when (msg.type) {
            0, 4 -> {
                MessageDispatcher.submitSend(MsgTask.Send(msg))
            }

            1, 2, 3 -> {
                if (msg.content.startsWith("/files")) {
                    MessageDispatcher.submitSend(MsgTask.Send(msg))
                } else {
                    request({
                        DbManager.chatDao().resetMsgStatusSending(msg.uuid)
                        val file = File(msg.content)
                        MessageDispatcher.submitUpload(
                            MsgTask.Upload(
                                msg,
                                file,
                                MediaType.IMAGE
                            )
                        )
                    })
                }
            }
        }
    }

    fun markReadReceiver() {
        request({
            NetworkClient.apiService.markRead(targetId)
            DbManager.chatDao().clearUnread(targetId)
        })
    }

    fun markReadSender() {
        request({
            NetworkClient.apiService.getLastReadId(targetId).onSuccess {
                DbManager.chatDao().markMessagesAsRead(targetId, it)
            }
        })
    }

}