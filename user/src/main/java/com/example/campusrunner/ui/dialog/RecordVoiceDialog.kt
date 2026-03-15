package com.example.campusrunner.ui.dialog

import android.annotation.SuppressLint
import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.view.View
import com.example.campusrunner.databinding.DialogRecordVoiceBinding
import com.example.campusrunner.util.MediaHelper
import com.google.android.material.bottomsheet.BottomSheetDialog

class RecordVoiceDialog(
    context: Context,
    private val mediaHelper: MediaHelper, // 传入 Helper
    private val onSend: (Uri, Int) -> Unit // 回调 Uri 和 时长(秒)
) : BottomSheetDialog(context) {

    private val binding = DialogRecordVoiceBinding.inflate(layoutInflater)
    private var currentState = RecordState.IDLE

    // 计时器相关
    private val handler = Handler(Looper.getMainLooper())
    private var recordSeconds = 0
    private var timerRunnable = object : Runnable {
        override fun run() {
            recordSeconds++
            updateTimerUI()
            // 限制最大录音时长 (比如 60秒)
            if (recordSeconds >= 60) {
                stopRecording()
            } else {
                handler.postDelayed(this, 1000)
            }
        }
    }

    // 录音结果缓存
    private var recordedUri: Uri? = null

    init {
        setContentView(binding.root)
        initView()
        updateState(RecordState.IDLE)
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun initView() {
        // 1. 关闭按钮
        binding.btnClose.setOnClickListener {
            cancelRecording()
            dismiss()
        }

        // 2. 删除按钮
        binding.btnDelete.setOnClickListener {
            cancelRecording() // 删除文件并重置
            updateState(RecordState.IDLE)
        }

        // 3. 发送按钮
        binding.btnSend.setOnClickListener {
            if (recordedUri != null) {
                onSend(recordedUri!!, recordSeconds)
                dismiss()
            }
        }

        // 4. 长按录音逻辑
        binding.btnMic.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    // 开始录音
                    if (currentState == RecordState.IDLE) {
                        startRecording()
                    }
                    true
                }

                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    // 结束录音
                    if (currentState == RecordState.RECORDING) {
                        stopRecording()
                    }
                    true
                }

                else -> false
            }
        }
    }

    // --- 核心动作 ---

    private fun startRecording() {
        // 调用 Helper 开始录音
        // 注意：这里需要你修改 MediaHelper，提供一个 callback 或者同步返回
        // 假设 MediaHelper.startRecording 是异步的，并且会在 stop 时回调
        // 为了配合 Dialog，我们需要让 Helper 的回调能传出来

        // 既然 Helper 是在 Activity 初始化时绑定的回调，这里直接调 startRecording 没问题
        // 但是！Helper 的回调是在 Activity 里的，Dialog 拿不到 Uri。
        // **解决方案**：MediaHelper 需要支持临时覆盖回调，或者提供一个本次录音的 file 引用。

        // 简单做法：我们修改 MediaHelper，增加一个 setOnRecordListener
        // 或者更简单：MediaHelper.startRecording 返回 File 对象(如果同步)，或者这里只是触发 UI

        // 鉴于之前 MediaHelper 的设计，我们这里只负责触发
        // 但这有个问题：Activity 的回调会收到 Uri，怎么传给 Dialog 呢？
        // 所以，MediaHelper 必须改造成支持在这里获取结果。

        // 这里假设 MediaHelper 已经改造好，支持返回 File
        mediaHelper.startRecording()

        // UI 状态
        recordSeconds = 0
        updateTimerUI()
        handler.postDelayed(timerRunnable, 1000)
        updateState(RecordState.RECORDING)
    }

    private fun stopRecording() {
        handler.removeCallbacks(timerRunnable)

        // 调用 Helper 停止，并拿到 Uri
        // 这里我们需要 MediaHelper 提供一个同步方法或者回调
        // 假设我们给 MediaHelper 加一个 stopRecordingAndGetUri()

        mediaHelper.stopRecording { uri ->
            recordedUri = uri
            updateState(RecordState.FINISHED)
        }
    }

    private fun cancelRecording() {
        handler.removeCallbacks(timerRunnable)
        mediaHelper.stopRecording(cancel = true) // 告诉 Helper 删除文件
        recordedUri = null
    }

    // --- UI 更新 ---

    private fun updateState(state: RecordState) {
        currentState = state
        when (state) {
            RecordState.IDLE -> {
                binding.tvStatus.text = "长按开始录制"
                binding.progressBar.progress = 0
                binding.btnDelete.visibility = View.GONE
                binding.btnSend.visibility = View.GONE
                binding.btnMic.isEnabled = true
                binding.tvTimer.text = "00:00"
            }

            RecordState.RECORDING -> {
                binding.tvStatus.text = "录制中..."
                binding.btnDelete.visibility = View.GONE
                binding.btnSend.visibility = View.GONE
                // 可以在这里做波纹动画
            }

            RecordState.FINISHED -> {
                binding.tvStatus.text = "录制完成"
                binding.progressBar.progress = 100
                binding.btnDelete.visibility = View.VISIBLE
                binding.btnSend.visibility = View.VISIBLE // 显示发送按钮
                binding.btnMic.isEnabled = false // 禁止再次长按
            }
        }
    }

    private fun updateTimerUI() {
        val min = recordSeconds / 60
        val sec = recordSeconds % 60
        binding.tvTimer.text = String.format("%02d:%02d", min, sec)
        // 更新进度条 (假设最大 60秒)
        binding.progressBar.progress = (recordSeconds * 100 / 60)
    }
}

enum class RecordState {
    IDLE,       // 初始/空闲 (显示提示长按)
    RECORDING,  // 录制中 (倒计时走动，波纹动画)
    FINISHED    // 录制完成 (显示发送/删除按钮)
}