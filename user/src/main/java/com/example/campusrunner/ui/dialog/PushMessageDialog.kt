package com.example.campusrunner.ui.dialog

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import com.bumptech.glide.Glide
import com.example.campusrunner.R
import com.example.campusrunner.data.model.entity.ChatMsg
import com.example.campusrunner.databinding.DialogPushMessageBinding
import com.example.campusrunner.ui.activity.ChatActivity
import com.example.campusrunner.util.singleClick
import com.example.campusrunner.util.toFullUrl
import java.lang.ref.WeakReference

object PushMessageDialog {

    private var binding: DialogPushMessageBinding? = null
    private var currentActivityRef: WeakReference<Activity>? = null

    // 倒计时 Handler
    private val handler = Handler(Looper.getMainLooper())
    private var removeRunnable = Runnable { hide() }

    // --- 状态记忆 ---
    private var currentSenderId: Long = -1L
    private var currentCount: Int = 0

    /**
     * 在 BaseActivity onResume 调用
     */
    fun attach(activity: Activity) {
        currentActivityRef = WeakReference(activity)
    }

    /**
     * 在 BaseActivity onPause 调用
     */
    fun detach() {
        // 切页面时，如果弹窗还在，应该立即移除，防止泄漏
        removeViewFromParent()
        currentActivityRef = null
    }

    /**
     * 显示/更新消息
     */
    /**
     * 显示/更新消息
     * @param msg 完整的消息实体，包含头像、昵称、内容、SenderId
     */
    fun show(msg: ChatMsg) {
        val activity = currentActivityRef?.get() ?: return

        // 1. 取消倒计时 (因为来了新消息，无论是谁发的，都要重置2秒倒计时)
        handler.removeCallbacks(removeRunnable)

        // 2. 检查是否需要切换对话人
        if (msg.senderId != currentSenderId) {
            // 是新人发的消息 -> 重置计数，甚至先隐藏旧的再显示新的(这里我们直接刷UI，更流畅)
            currentSenderId = msg.senderId
            currentCount = 1
        } else {
            // 是同一个人 -> 累加计数
            currentCount++
        }

        // 3. 确保 View 存在
        if (binding == null || binding?.root?.parent == null) {
            createAndAddView(activity)
        }

        // 4. 更新 UI 内容
        binding?.apply {
            // 头像 (假设用了 Glide)
            Glide.with(root)
                .load(msg.senderAvatar.toFullUrl())
                .error(R.mipmap.ic_logo_round)
                .circleCrop().into(ivAvatar)
            // 这里简单设置占位
            // ivAvatar.setImageResource(R.drawable.ic_default_avatar)

            tvNickname.text = msg.senderNickname ?: "未知用户"

            // 消息数逻辑：只有 > 1 条才显示 "[2条]:"
            if (currentCount > 1) {
                tvCount.visibility = View.VISIBLE
                tvCount.text = "[${currentCount}条]："
            } else {
                tvCount.visibility = View.GONE
            }

            tvMessage.text = msg.summary // "你好" 或 "[图片]"

            // 5. 点击跳转
            val jumpAction = {
                val intent = Intent(root.context, ChatActivity::class.java).apply {
                    putExtra("id", msg.senderId)
                    putExtra("name", msg.senderNickname)
                    // 加上这个 flag，如果 ChatActivity 已经在栈顶，就不会重新创建
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                root.context.startActivity(intent)
                hide()
            }

            llSender.singleClick { jumpAction() }
            llMessage.singleClick { jumpAction() }

            // 6. 提前关闭
            btnClose.setOnClickListener {
                hide()
            }

            // 7. 进场动画 (仅当 View 之前不可见时)
            if (root.visibility != View.VISIBLE) {
                root.visibility = View.VISIBLE
                root.translationY = -root.height.toFloat()
                root.animate().translationY(0f).setDuration(300).start()
            }
        }

        // 8. 重新倒计时 2秒
        handler.postDelayed(removeRunnable, 2000)
    }


    private fun hide() {
        binding?.root?.animate()
            ?.translationY(-binding!!.root.height.toFloat())
            ?.setDuration(300)
            ?.withEndAction {
                binding?.root?.visibility = View.GONE
                removeViewFromParent()
            }?.start()
    }

    private fun createAndAddView(activity: Activity) {
        removeViewFromParent()

        // 3. 使用 ViewBinding Inflate
        // 注意：传入 activity.layoutInflater
        binding = DialogPushMessageBinding.inflate(activity.layoutInflater)

        // 设置 LayoutParams (顶部，宽全屏)
        val params = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            gravity = Gravity.TOP
            topMargin = getStatusBarHeight(activity) // 避开状态栏 (可选，看你布局)
        }

        // 添加 binding.root
        (activity.window.decorView as ViewGroup).addView(binding?.root, params)
    }

    private fun removeViewFromParent() {
        binding?.root?.parent?.let {
            (it as ViewGroup).removeView(binding!!.root)
        }
        binding = null
    }

    private fun getStatusBarHeight(context: Context): Int {
        var result = 0
        val resourceId = context.resources.getIdentifier("status_bar_height", "dimen", "android")
        if (resourceId > 0) {
            result = context.resources.getDimensionPixelSize(resourceId)
        }
        return result
    }
}