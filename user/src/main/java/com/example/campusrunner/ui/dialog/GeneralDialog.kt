package com.example.campusrunner.ui.dialog

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import com.example.campusrunner.databinding.DialogGeneralBinding
import androidx.core.graphics.drawable.toDrawable
import com.example.campusrunner.util.singleClick

class GeneralDialog(
    context: Context,
    val title: String,
    val confirm: String = "确认",
    val cancel: String = "取消",
    val onConfirm: () -> Unit = {},
    val onCancel: () -> Unit = {}
) : Dialog(context) {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val binding = DialogGeneralBinding.inflate(LayoutInflater.from(context))
        setContentView(binding.root)

        window?.let {
            it.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())
            // 设置宽度为屏幕宽度的 80%
            val width = (context.resources.displayMetrics.widthPixels * 0.8).toInt()
            it.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT)
        }

        binding.tvTitle.text = title
        binding.btnConfirm.text = confirm
        binding.btnCancel.text = cancel

        binding.btnConfirm.singleClick {
            onConfirm.invoke()
            dismiss()
        }

        binding.btnCancel.singleClick {
            onCancel.invoke()
            dismiss()
        }
    }
}