package com.example.campusrunner.util

import android.util.Log
import com.example.campusrunner.data.model.entity.AudioInfo
import com.example.campusrunner.data.model.entity.ChatMsg
import com.example.campusrunner.data.model.entity.MediaType
import com.example.campusrunner.data.model.entity.MsgTask
import com.example.campusrunner.data.model.request.ChatMsgRequest
import com.example.campusrunner.data.source.local.DbManager
import com.example.campusrunner.data.source.remote.NetworkClient
import com.example.campusrunner.data.source.remote.WebSocketManager
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

object MessageDispatcher {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val gson = Gson()

    // 队列 1：上传队列 (串行上传)
    private val uploadChannel = Channel<MsgTask.Upload>(Channel.UNLIMITED)

    // 队列 2：发送队列 (串行发送)
    private val sendChannel = Channel<MsgTask.Send>(Channel.UNLIMITED)

    init {
        startUploadLoop()
        startSendLoop()
    }

    // --- 入口 ---
    fun submitUpload(task: MsgTask.Upload) {
        uploadChannel.trySend(task)
    }

    fun submitSend(task: MsgTask.Send) {
        sendChannel.trySend(task)
    }

    // --- 消费者 1: 上传循环 ---
    private fun startUploadLoop() = scope.launch {
        for (task in uploadChannel) {
            try {
                // 执行上传 (伪代码，同之前逻辑)
                val url = uploadMedia(task.file, task.mediaType)

                if (url != null) {
                    var newMsg: ChatMsg

                    if(task.mediaType == MediaType.AUDIO){
                        val content = gson.fromJson(task.msg.content, AudioInfo::class.java)
                        val newContent = content.copy(
                            content = url
                        )
                        newMsg = task.msg.copy(content = gson.toJson(newContent))
                    }else{
                        newMsg = task.msg.copy(content = url)
                    }
                    // 更新数据库 (content 变了)
                    DbManager.chatDao().insertOrUpdateMsg(newMsg)

                    // 进入下一阶段
                    sendChannel.send(MsgTask.Send(newMsg))
                } else {
                    // 上传失败
                    markFailed(task.msg.uuid)
                }
            } catch (e: Exception) {
                markFailed(task.msg.uuid)
            }
        }
    }

    // --- 消费者 2: WS 发送循环 (带超时控制) ---
    private fun startSendLoop() = scope.launch {
        for (task in sendChannel) {
            try {
                // 1. 发送 WS
                val req = ChatMsgRequest(
                    task.msg.uuid,
                    task.msg.receiverId,
                    task.msg.content,
                    task.msg.type
                )
                val isSent = WebSocketManager.send(Gson().toJson(req))

                if (!isSent) {
                    markFailed(task.msg.uuid)
                    continue
                }

                // 2. 启动超时监听 (5秒)
                // 这里我们不需要阻塞 sendChannel 5秒 (那样发消息太慢了)
                // 我们可以启动一个独立的协程去等，让 sendLoop 继续处理下一条
                // 也就是：发送动作是串行的，但等待 ACK 是并行的
                monitorTimeout(task.msg.uuid)

            } catch (e: Exception) {
                markFailed(task.msg.uuid)
            }
        }
    }

    // --- 辅助：超时监测 ---
    private fun monitorTimeout(uuid: String) {
        scope.launch {
            delay(5000) // 等待 5 秒

            // 检查数据库状态
            // 如果后端回了 ACK，WebSocketService 会把 status 改为 1
            val currentMsg = DbManager.chatDao().getMsgByUuid(uuid)

            // 如果还是 0 (发送中)，说明超时了
            if (currentMsg != null && currentMsg.sendStatus == 0) {
                markFailed(uuid)
            }
        }
    }

    // ... uploadFile, markFailed 实现 ...
    // --- 内部私有方法 ---

    private suspend fun uploadMedia(file: File, type: MediaType): String? {
        return try {
            val mimeType =
                if (type == MediaType.VIDEO) "video/mp4" else if (type == MediaType.AUDIO) "audio/mp4" else "image/jpeg"
            val body = MultipartBody.Part.createFormData(
                "file",
                file.name,
                file.asRequestBody(mimeType.toMediaTypeOrNull())
            )
            val module = "chat".toRequestBody("text/plain".toMediaTypeOrNull())

            val resp = NetworkClient.apiService.uploadFile(body, module)
            if (resp.isSuccess) resp.data else null
        } catch (e: Exception) {
            null
        }
    }

    private suspend fun markFailed(uuid: String) {
        DbManager.chatDao().markMsgFailed(uuid)
    }
}