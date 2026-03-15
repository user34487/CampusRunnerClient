package com.example.campusrunner.util

import com.example.campusrunner.data.model.entity.MediaType
import com.example.campusrunner.data.model.entity.NetMediaModel
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * 时间格式转换扩展函数
 * 输入：2025-12-12 06:07:18
 * 输出：2025-12-12 06:07
 */
fun String?.toNoSecond(): String {
    if (this.isNullOrEmpty()) return ""

    return try {
        val inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

        val date = LocalDateTime.parse(this, inputFormatter)

        val outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

        date.format(outputFormatter)

    } catch (e: Exception) {
        e.printStackTrace()
        this
    }
}

/**
 * 后端返回url转完整url
 */
fun String?.toFullUrl(): String {
    if (this.isNullOrEmpty()) return ""

    return UrlUtil.getUrl() + this
}

/**
 * 后端返回url转第一个文件完整url
 */
fun String?.toFirstUrl(): String {
    if (this.isNullOrEmpty()) return ""

    return UrlUtil.getUrl() + this.split(",").first()
}

/**
 * 后端返回媒体文件url字符串数组转完整url
 */
fun String?.toUrls(): List<String> {
    if (this.isNullOrEmpty()) return emptyList()

    val baseUrl = UrlUtil.getUrl()
    val temp = mutableListOf<String>()
    this.split(",").forEach {
        temp.add(baseUrl + it)
    }

    return temp
}

/**
 * 后端返回媒体文件url字符串数组转完整url+媒体类型
 */
fun String?.toNetMediaModel(): List<NetMediaModel> {
    if (this.isNullOrEmpty()) return emptyList()

    val baseUrl = UrlUtil.getUrl()
    val temp = mutableListOf<NetMediaModel>()
    this.split(",").forEach {
        if (it.contains(".png") || it.contains(".jpg") || it.contains(".jpeg") || it.contains(".gif")) {
            temp.add(NetMediaModel(baseUrl + it, MediaType.IMAGE))
        } else if (it.contains(".mp4") || it.contains(".avi") || it.contains(".mov") || it.contains(".mkv")
        ) {
            temp.add(NetMediaModel(baseUrl + it, MediaType.VIDEO))
        } else if (it.contains(".mp3") || it.contains(".flac") || it.contains(".m4a")) {
            temp.add(NetMediaModel(baseUrl + it, MediaType.AUDIO))
        }
    }

    return temp
}
