package com.example.campusrunner.data.model.common

import com.example.campusrunner.data.model.entity.MediaType

/**
 * 预览媒体通用接口
 */
interface IPreviewMedia {
    fun getMediaUrl(): String
    fun getMediaType(): MediaType
}