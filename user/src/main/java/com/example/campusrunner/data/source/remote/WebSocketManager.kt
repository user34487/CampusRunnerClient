package com.example.campusrunner.data.source.remote

import android.util.Log
import com.example.campusrunner.data.model.response.ChatMsgResponse
import com.example.campusrunner.util.UrlUtil
import com.example.campusrunner.util.UserInfoUtil
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import okhttp3.*
import java.util.concurrent.TimeUnit

object WebSocketManager {
    private var webSocket: WebSocket? = null

    // 连接状态
    private var isConnected = false
    private var isConnecting = false

    // 消息分发流 (热流，SharedFlow)
    // 收到任何 JSON，解析成 ChatMsgResponse 后分发
    // 注意：这里用 Response 接收，因为后端推过来的肯定都是带 ID 的完整数据
    private val _messageFlow = MutableSharedFlow<ChatMsgResponse>(
        extraBufferCapacity = 20,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val messageFlow = _messageFlow.asSharedFlow()

    private val client = OkHttpClient.Builder()
        .pingInterval(30, TimeUnit.SECONDS) // 自动心跳
        .retryOnConnectionFailure(true)
        .build()

    private val gson = Gson()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /**
     * 连接 WebSocket
     * 建议在 App 启动或登录成功后调用
     */
    fun connect() {
        if (isConnected || isConnecting) return

        val ws = UrlUtil.getWs()
        val token = UserInfoUtil.getToken()
        if (ws.isBlank() || token.isNullOrBlank()) return

        isConnecting = true
        val request = Request.Builder().url(ws + token).build()

        webSocket = client.newWebSocket(request, createListener())
    }

    /**
     * 发送消息 (字符串/JSON)
     */
    fun send(text: String): Boolean {
        return if (webSocket != null && isConnected) {
            webSocket!!.send(text)
        } else {
            false
        }
    }

    fun reconnect() {
        close()
        connect() // 使用新的 Token
    }

    /**
     * 断开连接
     */
    fun close() {
        webSocket?.close(1000, "Logout")
        webSocket = null
        isConnected = false
        isConnecting = false
    }

    fun destroy() {
        scope.cancel()
    }

    private fun createListener(): WebSocketListener {
        return object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                isConnected = true
                isConnecting = false
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                try {
                    // 解析 JSON
                    val msg = gson.fromJson(text, ChatMsgResponse::class.java)

                    // 分发消息 (GlobalScope 确保不会因为生命周期被取消)
                    scope.launch {
                        _messageFlow.emit(msg)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                isConnected = false
                isConnecting = false
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                isConnected = false
                isConnecting = false

                // 简单的重连机制
                scope.launch {
                    delay(5000) // 5秒后重连
                    connect()
                }
            }
        }
    }
}