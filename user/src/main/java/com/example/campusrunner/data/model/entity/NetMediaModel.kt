package com.example.campusrunner.data.model.entity

import android.net.Uri
import com.example.campusrunner.data.model.common.IPreviewMedia

data class NetMediaModel(
    val url: String,
    val type: MediaType
) : IPreviewMedia {
    override fun getMediaUrl(): String = url

    override fun getMediaType(): MediaType = type

}