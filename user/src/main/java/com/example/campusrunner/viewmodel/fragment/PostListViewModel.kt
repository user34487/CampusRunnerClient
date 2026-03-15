package com.example.campusrunner.viewmodel.fragment

import com.example.campusrunner.base.BaseViewModel
import com.example.campusrunner.data.model.common.IFilterItem
import com.example.campusrunner.data.model.response.PostResponse
import com.example.campusrunner.data.source.remote.NetworkClient
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow

class PostListViewModel : BaseViewModel() {

    var total: Int = Int.MAX_VALUE
    var current: Int = 0

    var status = PostStatus.ALL

    val records = MutableStateFlow<List<PostResponse>>(emptyList())
    val loadEvent = MutableSharedFlow<Boolean>()

    val updateOrder = MutableSharedFlow<Pair<Int, PostResponse>>()

    fun getPostByIdToUpdate(id: Long, position: Int) {
        request({
            NetworkClient.apiService.getPostById(id).onSuccess {
                updateOrder.emit(Pair(position, it))
            }
        })
    }

    fun getPostList(page: Int) {
        current = page
        request({
            NetworkClient.apiService.getMyPostList(current, postStatusToInt(status)).onSuccess {
                val temp = records.value.toMutableList()
                if (current == 1) {
                    temp.clear()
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

    fun postStatusToInt(status: PostStatus?): Int? = when (status) {
        PostStatus.ALL -> null
        PostStatus.REVIEWING -> 0
        PostStatus.COMPLETED -> 1
        PostStatus.REJECTED -> -1
        PostStatus.DELETED -> -2
        else -> null
    }
}

enum class PostStatus(val text: String) : IFilterItem {
    ALL("全部"),
    REVIEWING("待审核"),
    COMPLETED("发布成功"),
    REJECTED("审核失败"),
    DELETED("已下架");

    override fun getDisplayText() = text
}