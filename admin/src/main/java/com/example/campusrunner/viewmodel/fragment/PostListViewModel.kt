package com.example.campusrunner.viewmodel.fragment

import com.example.campusrunner.base.BaseViewModel
import com.example.campusrunner.data.model.response.Post
import com.example.campusrunner.data.source.remote.NetworkClient
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow

class PostListViewModel : BaseViewModel() {
    // 默认展开
    var isExpanded = true

    var total: Int = Int.MAX_VALUE
    var current: Int = 0

    var isRange = true

    var postId: Long? = null
    var userId: Long? = null
    var status = PostStatus.ALL

    val records = MutableStateFlow<List<Post>>(emptyList())
    val loadEvent = MutableSharedFlow<Boolean>()

    val updateOrder = MutableSharedFlow<Pair<Int, Post>>()

    fun getPostByIdToUpdate(id: Long, position: Int) {
        request({
            NetworkClient.apiService.getPostById(id).onSuccess {
                updateOrder.emit(Pair(position, it))
            }
        })
    }

    fun getPost(page: Int) {
        current = page
        request({
            NetworkClient.apiService.getPost(
                current,
                postStatusToInt(status),
                userId
            ).onSuccess {
                var temp = records.value.toMutableList()
                if (current == 1) {
                    temp = mutableListOf()
                    total = it.pages
                }
                temp.addAll(it.records)
                records.value = temp
                loadEvent.emit(true)
            }.onFailure {
                loadEvent.emit(false)
                errorMsg.emit(it)
            }
        }, {
            loadEvent.emit(false)
        })
    }

    fun getPostById() {
        postId?.let { id ->
            request({
                NetworkClient.apiService.getPostById(id).onSuccess {
                    total = 1
                    records.value = listOf(it)
                    loadEvent.emit(true)
                }.onFailure {
                    loadEvent.emit(false)
                    errorMsg.emit(it)
                }
            }, {
                loadEvent.emit(false)
            })
        }
    }

    fun postStatusToInt(status: PostStatus?): Int? = when (status) {
        PostStatus.ALL -> null
        PostStatus.REVIEWING -> 0
        PostStatus.COMPLETED -> 1
        PostStatus.REJECTED -> -1
        PostStatus.DELETED -> -2
        else -> null
    }
}

enum class PostStatus {
    ALL, // 全部
    REVIEWING, // 待审核
    COMPLETED, // 发布成功（审核成功）
    REJECTED, // 审核失败
    DELETED // 已下架
}