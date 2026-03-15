package com.example.campusrunner.base

data class BaseListResponse<T>(
    val records: List<T>,
    val total: Int, // 总数
    val size: Int, // 每页大小
    val current: Int, // 当前页码
    val pages: Int // 总页码
)
