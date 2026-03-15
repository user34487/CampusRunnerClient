package com.example.campusrunner.viewmodel.activity

import com.example.campusrunner.base.BaseViewModel
import com.example.campusrunner.data.model.entity.NetMediaModel
import com.example.campusrunner.data.model.request.PostCommentRequest
import com.example.campusrunner.data.model.response.PostResponse
import com.example.campusrunner.data.model.response.CommentResponse
import com.example.campusrunner.data.source.remote.NetworkClient
import com.example.campusrunner.ui.view.StepItem
import com.example.campusrunner.ui.view.StepState
import com.example.campusrunner.util.toNetMediaModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow

class MyPostDetailViewModel : BaseViewModel() {

    var id = -1L
    var status = -2
    var mediaUrl = listOf<NetMediaModel>()
    var step = listOf<StepItem>()

    val refreshEvent = MutableSharedFlow<Boolean>()
    val loadEvent = MutableSharedFlow<Boolean>()

    val post = MutableStateFlow<PostResponse?>(null)

    var current = 0
    var total = Int.MAX_VALUE
    val records = MutableStateFlow<List<CommentResponse>>(emptyList())

    fun getPostById() {
        request({
            NetworkClient.apiService.getPostById(id).onSuccess {
                mediaUrl = it.media.toNetMediaModel()
                step = buildSteps(it)
                refreshEvent.emit(true)
                post.value = it
                status = it.status
                getComment(1)
            }.onFailure {
                refreshEvent.emit(false)
                errorMsg.emit(it)
            }
        }, {
            refreshEvent.emit(false)
        })
    }

    fun deletePostById() {
        request({
            NetworkClient.apiService.deleteMyPost(id).onSuccess {
                getPostById()
            }.onFailure {
                errorMsg.emit(it)
            }
        })
    }

    fun getComment(page: Int) {
        current = page
        request({
            NetworkClient.apiService.getPostComment(id, current).onSuccess {
                val temp = records.value.toMutableList()
                if (current == 1) {
                    temp.clear()
                    total = it.pages
                }
                temp.addAll(it.records)
                records.value = temp
                loadEvent.emit(true)
            }.onFailure {
                errorMsg.emit(it)
                loadEvent.emit(false)
            }
        }, {
            loadEvent.emit(false)
        })
    }

    fun createComment(comment: String) {
        val request = PostCommentRequest(id, comment)
        request({
            NetworkClient.apiService.createPostComment(request).onSuccess {
                val temp = records.value.toMutableList()
                temp.add(0, it)
                records.value = temp
                loadEvent.emit(true)
            }.onFailure {
                errorMsg.emit(it)
                loadEvent.emit(false)
            }
        }, {
            loadEvent.emit(false)
        })
    }

    fun deleteCommentById(id: Long) {
        request({
            NetworkClient.apiService.deletePostComment(id).onSuccess {
                val temp = records.value.toMutableList()
                val delete = temp.find {
                    it.id == id
                }
                temp.remove(delete)
                records.value = temp
                loadEvent.emit(true)
            }.onFailure {
                errorMsg.emit(it)
                loadEvent.emit(false)
            }
        }, {
            loadEvent.emit(false)
        })
    }

    private fun buildSteps(post: PostResponse): List<StepItem> {

        // 1. 定义标准流程 (所有节点默认 TODO)
        // 注意：这里用 var 是为了稍后修改状态
        val steps = mutableListOf(
            StepItem("提交", post.createTime),
            StepItem("审核", post.auditTime),
            StepItem("发布", post.auditTime)
        )

        // 2. 根据 status 决定哪些节点是 COMPLETED
        // 使用 take(n) 来确定进度走到哪一步了
        val completedCount = when (post.status) {
            0 -> 1 // 提交完成
            1 -> 3 // 审核完成，同时发布完成
            -1 -> 1 // 提交完成 (审核挂了)
            -2 -> 0 // 特殊处理 (取消可能在任意阶段)
            else -> 0
        }

        // 3. 批量设置 COMPLETED 状态
        if (post.status >= 0) {
            for (i in 0 until completedCount) {
                steps[i] = steps[i].copy(state = StepState.COMPLETED)
            }
        }

        // 4. 处理异常状态 (拒审 & 取消)
        when (post.status) {
            -1 -> {
                // 审核不通过：第2个节点变红
                steps[0] = steps[0].copy(state = StepState.COMPLETED) // 提交肯定成了
                steps[1] = steps[1].copy(state = StepState.REJECTED, time = post.auditTime) // 审核红叉
            }

            -2 -> {
                // 取消：最麻烦的情况，需要插入节点
                // 假设后端没有字段告诉我是在哪一步取消的，
                // 我们可以根据那个时间字段非空来推断走到哪了

                // 找到最后一个非空时间的节点索引
                var lastActiveIndex = steps.indexOfLast { it.time != null }
                if (lastActiveIndex == -1) lastActiveIndex = 0

                // 把前面的都设为完成
                for (i in 0..lastActiveIndex) {
                    steps[i] = steps[i].copy(state = StepState.COMPLETED)
                }

                // 在后面插入取消节点
                val cancelStep = StepItem("取消", post.removeTime, StepState.REJECTED)
                steps.add(lastActiveIndex + 1, cancelStep)
            }
        }

        return steps
    }
}