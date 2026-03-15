package com.example.campusrunner.ui.activity

import android.content.Intent
import android.graphics.drawable.Drawable
import android.view.View
import androidx.core.graphics.toColorInt
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.drake.brv.utils.divider
import com.drake.brv.utils.linear
import com.drake.brv.utils.models
import com.drake.brv.utils.setup
import com.example.campusrunner.R
import com.example.campusrunner.base.BaseActivity
import com.example.campusrunner.data.model.entity.AudioInfo
import com.example.campusrunner.data.model.entity.ChatMsg
import com.example.campusrunner.data.model.entity.LocalMediaModel
import com.example.campusrunner.data.model.entity.MediaType
import com.example.campusrunner.data.model.entity.NetMediaModel
import com.example.campusrunner.databinding.ActivityChatBinding
import com.example.campusrunner.databinding.ItemMessageReceiveBinding
import com.example.campusrunner.databinding.ItemMessageSendBinding
import com.example.campusrunner.ui.dialog.MediaSelectDialog
import com.example.campusrunner.ui.dialog.RecordVoiceDialog
import com.example.campusrunner.util.AudioPlayerManager
import com.example.campusrunner.util.MediaHelper
import com.example.campusrunner.util.NotificationHelper
import com.example.campusrunner.util.UserInfoUtil
import com.example.campusrunner.util.singleClick
import com.example.campusrunner.util.toFullUrl
import com.example.campusrunner.util.toNoSecond
import com.example.campusrunner.viewmodel.activity.ChatViewModel
import com.google.gson.Gson
import kotlinx.coroutines.launch
import java.io.File

class ChatActivity : BaseActivity<ActivityChatBinding, ChatViewModel>() {

    private lateinit var mediaHelper: MediaHelper

    override fun initData() {
        mViewModel.targetId = intent.getLongExtra("id", -1L)
        NotificationHelper.currentChatTargetId = mViewModel.targetId
        mViewModel.markReadSender()
        mViewModel.markReadReceiver()
        mViewModel.setMessages()

        mediaHelper = MediaHelper(this) { uri, type ->
            if (uri != null) {
                mViewModel.sendImage(uri, type)
            }
        }
    }

    override fun initView() {
        mBinding.tvNickname.text = intent.getStringExtra("name") ?: ""

        mBinding.rvContent.linear(reverseLayout = true)
            .divider {
                startVisible = true
                endVisible = true
                setDivider(12, true)
            }
            .setup {
                addType<ChatMsg> {
                    val layout = if (senderId == UserInfoUtil.getUserId()) {
                        R.layout.item_message_send
                    } else {
                        R.layout.item_message_receive
                    }

                    layout
                }

                onBind {
                    val model = getModel<ChatMsg>()

                    if (model.senderId == UserInfoUtil.getUserId()) {
                        val binding = getBinding<ItemMessageSendBinding>()

                        Glide.with(this@ChatActivity).load(model.senderAvatar.toFullUrl())
                            .circleCrop().into(binding.ivAvatar)

                        when (model.sendStatus) {
                            -1 -> {
                                binding.pbSending.visibility = View.GONE
                                binding.btnRetry.visibility = View.VISIBLE
                            }

                            0 -> {
                                binding.pbSending.visibility = View.VISIBLE
                                binding.btnRetry.visibility = View.GONE
                            }

                            1 -> {
                                binding.pbSending.visibility = View.GONE
                                binding.btnRetry.visibility = View.GONE
                            }
                        }

                        if (model.isRead) {
                            binding.tvIsRead.text = "已读"
                            binding.tvIsRead.setTextColor("#FF228AD6".toColorInt())
                        } else {
                            binding.tvIsRead.text = "未读"
                            binding.tvIsRead.setTextColor("#FF999999".toColorInt())
                        }

                        binding.tvTime.text = model.createTime.toNoSecond()

                        when (model.type) {
                            0 -> {
                                binding.tvText.visibility = View.VISIBLE
                                binding.cvMedia.visibility = View.GONE
                                binding.clAudio.visibility = View.GONE

                                binding.tvText.text = model.content
                            }

                            1, 2 -> {
                                binding.tvText.visibility = View.GONE
                                binding.cvMedia.visibility = View.VISIBLE
                                if (model.type == 1) {
                                    binding.ivPlay.visibility = View.GONE
                                } else {
                                    binding.ivPlay.visibility = View.VISIBLE
                                }
                                binding.clAudio.visibility = View.GONE

                                val content = if (model.content.startsWith("/files")) {
                                    model.content.toFullUrl()
                                } else {
                                    File(model.content)
                                }

                                Glide.with(this@ChatActivity)
                                    .load(content)
                                    .error(R.drawable.ic_no_image)
                                    .into(object : CustomTarget<Drawable>() {
                                        override fun onResourceReady(
                                            resource: Drawable,
                                            transition: Transition<in Drawable>?
                                        ) {
                                            binding.ivMedia.setImageDrawable(resource)
                                        }

                                        override fun onLoadCleared(placeholder: Drawable?) {

                                        }
                                    })
                            }

                            3 -> {
                                binding.tvText.visibility = View.GONE
                                binding.cvMedia.visibility = View.GONE
                                binding.clAudio.visibility = View.VISIBLE

                                val audioInfo = try {
                                    Gson().fromJson(model.content, AudioInfo::class.java)
                                } catch (e: Exception) {
                                    return@onBind
                                }
                                val path =
                                    if (audioInfo.content.startsWith("/files")) audioInfo.content.toFullUrl() else audioInfo.content
                                val totalSeconds = audioInfo.duration
                                val min = totalSeconds / 60
                                val sec = totalSeconds % 60
                                binding.tvDuration.text = String.format("%02d:%02d", min, sec)

                                // 3. 检查当前是否正在播放这条
                                if (AudioPlayerManager.isPlaying(path)) {
                                    binding.ivPlayIcon.setImageResource(R.drawable.ic_pause)
                                    // 如果正在播放，这里其实很难瞬间恢复进度条位置，
                                    // 依赖点击事件里的回调来接管后续更新即可，或者 Manager 提供 getCurrentPosition
                                }

                                // 4. 点击事件
                                binding.clAudio.setOnClickListener {
                                    AudioPlayerManager.play(
                                        path,
                                        listener = { total, current, leftStr ->
                                            // === 播放中 ===
                                            binding.ivPlayIcon.setImageResource(R.drawable.ic_pause)
                                            binding.tvDuration.text = leftStr

                                            // 核心修改：直接更新 ProgressBar
                                            // 进度 = 当前 / 总 * 100
                                            val progress =
                                                (current.toFloat() / total.toFloat() * 100).toInt()
                                            binding.pbVoice.progress = progress
                                        },
                                        stopListener = { isPause ->
                                            binding.ivPlayIcon.setImageResource(R.drawable.ic_play)
                                            // === 停止 ===

                                            if (!isPause) {
                                                binding.pbVoice.progress = 0 // 归零

                                                // 恢复文字为总时长 (假设 model.duration 存的是秒)
                                                val min = totalSeconds / 60
                                                val sec = totalSeconds % 60
                                                binding.tvDuration.text =
                                                    String.format("%02d:%02d", min, sec)
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    } else {
                        val binding = getBinding<ItemMessageReceiveBinding>()
                        Glide.with(this@ChatActivity).load(model.senderAvatar.toFullUrl())
                            .circleCrop().into(binding.ivAvatar)

                        binding.tvTime.text = model.createTime.toNoSecond()

                        when (model.type) {
                            0 -> {
                                binding.tvText.visibility = View.VISIBLE
                                binding.cvMedia.visibility = View.GONE
                                binding.clAudio.visibility = View.GONE

                                binding.tvText.text = model.content
                            }

                            1, 2 -> {
                                binding.tvText.visibility = View.GONE
                                binding.cvMedia.visibility = View.VISIBLE
                                if (model.type == 1) {
                                    binding.ivPlay.visibility = View.GONE
                                } else {
                                    binding.ivPlay.visibility = View.VISIBLE
                                }
                                binding.clAudio.visibility = View.GONE

                                val content = if (model.content.startsWith("/files")) {
                                    model.content.toFullUrl()
                                } else {
                                    File(model.content)
                                }

                                Glide.with(this@ChatActivity)
                                    .load(content)
                                    .error(R.drawable.ic_no_image)
                                    .into(object : CustomTarget<Drawable>() {
                                        override fun onResourceReady(
                                            resource: Drawable,
                                            transition: Transition<in Drawable>?
                                        ) {
                                            binding.ivMedia.setImageDrawable(resource)
                                        }

                                        override fun onLoadCleared(placeholder: Drawable?) {

                                        }
                                    })
                            }

                            3 -> {
                                binding.tvText.visibility = View.GONE
                                binding.cvMedia.visibility = View.GONE
                                binding.clAudio.visibility = View.VISIBLE

                                val audioInfo = try {
                                    Gson().fromJson(model.content, AudioInfo::class.java)
                                } catch (e: Exception) {
                                    return@onBind
                                }
                                val path =
                                    if (audioInfo.content.startsWith("/files")) audioInfo.content.toFullUrl() else audioInfo.content
                                val totalSeconds = audioInfo.duration
                                val min = totalSeconds / 60
                                val sec = totalSeconds % 60
                                binding.tvDuration.text = String.format("%02d:%02d", min, sec)


                                // 3. 检查当前是否正在播放这条
                                if (AudioPlayerManager.isPlaying(path)) {
                                    binding.ivPlayIcon.setImageResource(R.drawable.ic_pause)
                                    // 如果正在播放，这里其实很难瞬间恢复进度条位置，
                                    // 依赖点击事件里的回调来接管后续更新即可，或者 Manager 提供 getCurrentPosition
                                }

                                // 4. 点击事件
                                binding.clAudio.setOnClickListener {
                                    AudioPlayerManager.play(
                                        path,
                                        listener = { total, current, leftStr ->
                                            // === 播放中 ===
                                            binding.ivPlayIcon.setImageResource(R.drawable.ic_pause)
                                            binding.tvDuration.text = leftStr

                                            // 核心修改：直接更新 ProgressBar
                                            // 进度 = 当前 / 总 * 100
                                            val progress =
                                                (current.toFloat() / total.toFloat() * 100).toInt()
                                            binding.pbVoice.progress = progress
                                        },
                                        stopListener = { isPause ->
                                            binding.ivPlayIcon.setImageResource(R.drawable.ic_play)
                                            // === 停止 ===

                                            if (!isPause) {
                                                binding.pbVoice.progress = 0 // 归零

                                                // 恢复文字为总时长 (假设 model.duration 存的是秒)
                                                val min = totalSeconds / 60
                                                val sec = totalSeconds % 60
                                                binding.tvDuration.text =
                                                    String.format("%02d:%02d", min, sec)
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                R.id.btn_retry.onClick {
                    val model = getModel<ChatMsg>()

                    mViewModel.retry(model)
                }

                R.id.cl_root.onClick {
                    val model = getModel<ChatMsg>()

                    when (model.type) {
                        1 -> {
                            previewMedia(model.content, MediaType.IMAGE)
                        }

                        2 -> {
                            previewMedia(model.content, MediaType.VIDEO)
                        }
                    }
                }
            }

        mBinding.btnSend.singleClick {
            val message = mBinding.etMessage.text.toString()
            if (message.isNotBlank()) {
                mBinding.etMessage.text?.clear()
                mViewModel.sendText(message, 0)
            }
        }

        mBinding.btnInfo.singleClick {
            val intent = Intent(this@ChatActivity, OtherUserInfoActivity::class.java)
            intent.putExtra("id", mViewModel.targetId)
            startActivity(intent)
        }

        mBinding.btnReturn.singleClick {
            finish()
        }

        mBinding.btnMedia.singleClick {
            selectMedia()
        }

        mBinding.btnRecord.singleClick {
            RecordVoiceDialog(this, mediaHelper) { uri, duration ->
                // 发送语音
                mViewModel.sendImage(uri, MediaType.AUDIO, duration)
            }.show()
        }
    }

    override fun initObserver() {
        super.initObserver()

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                mViewModel.messages.collect { list ->
                    // 数据源变了 (无论是刚发出去的，还是发送成功回执改了状态)
                    // BRV 会自动 Diff 刷新
                    if (list.isEmpty()) {
                        mBinding.prlContent.showEmpty()
                    } else {
                        mBinding.rvContent.models = list
                        mBinding.prlContent.showContent(false)
                    }

                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)


    }

    override fun onDestroy() {
        super.onDestroy()
        NotificationHelper.currentChatTargetId = -1L
        AudioPlayerManager.release()
    }

    private fun selectMedia() {
        MediaSelectDialog(
            context = this,
            onTakePhoto = {
                mediaHelper.takePhoto()
            },
            onRecordVideo = {
                mediaHelper.takeVideo()
            },
            onOpenGallery = {
                mediaHelper.openGalleryMulti { uris, types ->
                    for (i in uris.indices) {
                        val uri = uris[i]
                        val type = types[i]
                        mViewModel.sendImage(uri, type)
                    }
                }
            }
        ).show()
    }

    private fun previewMedia(content: String, type: MediaType) {
        val list = if (content.startsWith("/files")) {
            listOf(NetMediaModel(content.toFullUrl(), type))
        } else {
            listOf(LocalMediaModel(File(content).toUri(), type))
        }
        DataHolder.previewList = list
        val intent = Intent(this, MediaPreviewActivity::class.java)
        intent.putExtra("position", 0)
        startActivity(intent)
    }
}