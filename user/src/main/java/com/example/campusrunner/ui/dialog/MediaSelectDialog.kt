package com.example.campusrunner.ui.dialog

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import androidx.core.graphics.drawable.toDrawable
import com.example.campusrunner.databinding.DialogMediaSelectBinding
import com.example.campusrunner.util.singleClick
import com.google.android.material.bottomsheet.BottomSheetDialog

class MediaSelectDialog(
    context: Context,
    val onTakePhoto: () -> Unit,
    val onRecordVideo: () -> Unit,
    val onOpenGallery: () -> Unit
) : BottomSheetDialog(context) {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val binding = DialogMediaSelectBinding.inflate(LayoutInflater.from(context))
        setContentView(binding.root)

        window?.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())

        binding.btnTakePhotos.singleClick {
            onTakePhoto.invoke()
            dismiss()
        }

        binding.btnRecordVideos.singleClick {
            onRecordVideo.invoke()
            dismiss()
        }

        binding.btnGallery.singleClick {
            onOpenGallery.invoke()
            dismiss()
        }
    }
}