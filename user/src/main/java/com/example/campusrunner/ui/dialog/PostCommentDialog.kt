package com.example.campusrunner.ui.dialog

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import androidx.core.graphics.drawable.toDrawable
import com.example.campusrunner.databinding.DialogMediaSelectBinding
import com.example.campusrunner.databinding.DialogPostCommentBinding
import com.example.campusrunner.util.hideKeyboard
import com.example.campusrunner.util.singleClick
import com.google.android.material.bottomsheet.BottomSheetDialog

class PostCommentDialog(
    context: Context,
    val onPost: (String) -> Unit,
) : BottomSheetDialog(context) {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val binding = DialogPostCommentBinding.inflate(LayoutInflater.from(context))
        setContentView(binding.root)

        window?.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())

        binding.btnPost.singleClick {
            val text = binding.etContent.text.toString()
            if (text.isNotBlank()) {
                onPost(text)
                it.hideKeyboard()
                dismiss()
            }
        }
    }
}