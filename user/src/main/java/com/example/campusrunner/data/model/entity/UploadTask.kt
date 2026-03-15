package com.example.campusrunner.data.model.entity

import android.net.Uri
import java.io.File

data class UploadTask(
    val uri: Uri,
    val type: MediaType,
    var file: File? = null, // 压缩后的文件
    var serverUrl: String? = null, // 上传成功后的 URL
    var status: UploadStatus = UploadStatus.IDLE
)
