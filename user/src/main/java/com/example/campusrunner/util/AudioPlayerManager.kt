package com.example.campusrunner.util

import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper

object AudioPlayerManager {

    private var mediaPlayer: MediaPlayer? = null
    private var currentPath: String? = null // 当前播放的音频路径/URL
    private var isPaused = false

    // 进度回调 (总时长, 当前进度, 剩余时间字符串)
    private var onProgress: ((Int, Int, String) -> Unit)? = null

    // 完成/停止回调
    private var onStop: ((isPause: Boolean) -> Unit)? = null

    private val handler = Handler(Looper.getMainLooper())
    private val progressRunnable = object : Runnable {
        override fun run() {
            mediaPlayer?.let { player ->
                if (player.isPlaying) {
                    val total = player.duration
                    val current = player.currentPosition

                    val left = (total - current) / 1000 + 1
                    val leftStr = String.format("%02d:%02d", left / 60, left % 60)

                    onProgress?.invoke(total, current, leftStr)

                    // 100ms 刷新一次
                    handler.postDelayed(this, 100)
                }
            }
        }
    }

    /**
     * 播放/暂停
     * @param path 音频路径 (本地或网络)
     * @param listener 进度监听
     * @param stopListener 停止监听
     */
    fun play(
        path: String,
        listener: (Int, Int, String) -> Unit,
        stopListener: (isPause: Boolean) -> Unit
    ) {
        // 1. 如果点击的是当前正在播放的
        if (currentPath == path) {
            if (mediaPlayer?.isPlaying == true) {
                // 正在播 -> 暂停
                pause()
            } else if (isPaused) {
                // 暂停中 -> 继续
                resume()
            }
            // 更新回调引用 (防止 View 复用导致回调断了)
            this.onProgress = listener
            this.onStop = stopListener
            return
        }

        // 2. 如果点击的是新的 -> 停止旧的，播新的
        stopAudio()

        try {
            currentPath = path
            this.onProgress = listener
            this.onStop = stopListener

            mediaPlayer = MediaPlayer().apply {
                setDataSource(path)
                prepareAsync() // 异步准备，防止卡顿
                setOnPreparedListener {
                    start()
                    isPaused = false
                    handler.post(progressRunnable) // 开始倒计时
                }
                setOnCompletionListener {
                    stopAudio() // 播完自动停止
                }
                setOnErrorListener { _, _, _ ->
                    stopAudio()
                    false
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            stopAudio()
        }
    }

    fun pause() {
        mediaPlayer?.pause()
        isPaused = true
        handler.removeCallbacks(progressRunnable)
        // 回调一次更新 UI 图标
        onStop?.invoke(isPaused)
    }

    fun resume() {
        mediaPlayer?.start()
        isPaused = false
        handler.post(progressRunnable)
    }

    fun stopAudio() {
        if (mediaPlayer != null) {
            mediaPlayer?.stop()
            mediaPlayer?.release()
            mediaPlayer = null
        }
        currentPath = null
        isPaused = false
        handler.removeCallbacks(progressRunnable)

        // 通知 UI 恢复初始状态
        onStop?.invoke(isPaused)
    }

    // 判断某个路径是否正在播放
    fun isPlaying(path: String): Boolean {
        return currentPath == path && mediaPlayer?.isPlaying == true
    }

    // 页面销毁时调用
    fun release() {
        stopAudio()
    }
}