package com.example.campusrunner.ui.dialog

import android.animation.ObjectAnimator
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import com.example.campusrunner.databinding.DialogUploadProgressBinding

class UploadProgressDialog(
    context: Context,
    private val totalCount: Int
) : Dialog(context) {

    private lateinit var binding: DialogUploadProgressBinding
    private var currentProgress = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = DialogUploadProgressBinding.inflate(LayoutInflater.from(context))
        setContentView(binding.root)

        window?.let {
            it.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            val width = (context.resources.displayMetrics.widthPixels * 0.8).toInt()
            it.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT)
        }

        setCancelable(false)
        setCanceledOnTouchOutside(false)

        binding.pbUpload.max = totalCount * 100
        updateText(0)
    }

    /**
     * 更新进度
     * @param completedCount 当前已完成的数量 (1, 2, 3...)
     */
    fun updateProgress(completedCount: Int) {
        if (!::binding.isInitialized) return

        val targetProgress = completedCount * 100

        // 使用属性动画实现平滑增长
        val animator = ObjectAnimator.ofInt(binding.pbUpload, "progress", binding.pbUpload.progress, targetProgress)
        animator.duration = 500 // 500ms 动画时长
        animator.interpolator = DecelerateInterpolator() // 减速插值器，效果自然
        animator.start()

        updateText(completedCount)
    }

    private fun updateText(count: Int) {
        binding.tvProgress.text = "$count / $totalCount"
    }
}