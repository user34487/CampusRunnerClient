package com.example.campusrunner.data.model.entity

import java.io.File

sealed class MsgTask {
    // 1. 待上传任务
    data class Upload(
        val msg: ChatMsg,      // 此时 content 是本地文件路径
        val file: File,        // 待上传的文件
        val mediaType: MediaType
    ) : MsgTask()

    // 2. 待发送任务 (文本，或已上传完毕的多媒体)
    data class Send(
        val msg: ChatMsg       // 此时 content 是最终内容 (文本或URL)
    ) : MsgTask()
}