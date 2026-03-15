package com.example.campusrunner.data.model.entity

import android.net.Uri
import com.example.campusrunner.data.model.common.IPreviewMedia

data class LocalMediaModel(
    val uri: Uri,
    val type: MediaType
) : IPreviewMedia {
    override fun getMediaUrl(): String = uri.toString()

    override fun getMediaType(): MediaType = type

}