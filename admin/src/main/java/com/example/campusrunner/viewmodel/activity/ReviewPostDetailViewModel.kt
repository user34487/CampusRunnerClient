package com.example.campusrunner.viewmodel.activity

import com.example.campusrunner.base.BaseViewModel
import com.example.campusrunner.data.model.entity.NetMediaModel
import com.example.campusrunner.data.model.response.Post
import com.example.campusrunner.data.source.remote.NetworkClient
import com.example.campusrunner.ui.view.StepItem
import com.example.campusrunner.ui.view.StepState
import com.example.campusrunner.util.toNetMediaModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow

class ReviewPostDetailViewModel: BaseViewModel() {
    var mediaUrl = listOf<NetMediaModel>()

    var step = listOf<StepItem>()

    val auditEvent = MutableSharedFlow<Boolean>()

    var id = -1L
    val post = MutableStateFlow<Post?>(null)

    fun getPostById() {
        request({
            NetworkClient.apiService.getPostById(id).onSuccess {
                mediaUrl = it.media.toNetMediaModel()
                step = buildSteps(it)
                post.value = it
            }.onFailure {
                errorMsg.emit(it)
            }
        })
    }

    fun audit(pass: Boolean) {
        request({
            NetworkClient.apiService.auditPost(id, pass).onSuccess {
                auditEvent.emit(true)
            }.onFailure {
                auditEvent.emit(false)
                errorMsg.emit(it)
            }
        })
    }

    private fun buildSteps(post: Post): List<StepItem> {

        val steps = mutableListOf(
            StepItem("提交", post.createTime),
            StepItem("审核", post.auditTime),
            StepItem("发布", post.auditTime)
        )

        val completedCount = when (post.status) {
            0 -> 1 // 提交完成
            1 -> 3 // 审核完成，同时发布完成
            -1 -> 1 // 提交完成 (审核挂了)
            -2 -> 0 // 特殊处理 (取消可能在任意阶段)
            else -> 0
        }

        if (post.status >= 0) {
            for (i in 0 until completedCount) {
                steps[i] = steps[i].copy(state = StepState.COMPLETED)
            }
        }

        // 处理异常状态 (拒审 & 取消)
        when (post.status) {
            -1 -> {
                // 审核不通过：第2个节点变红
                steps[0] = steps[0].copy(state = StepState.COMPLETED) // 提交肯定成了
                steps[1] = steps[1].copy(state = StepState.REJECTED, time = post.auditTime) // 审核红叉
            }

            -2 -> {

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