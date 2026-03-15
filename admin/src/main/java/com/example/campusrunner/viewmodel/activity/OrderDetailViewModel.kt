package com.example.campusrunner.viewmodel.activity

import com.example.campusrunner.base.BaseViewModel
import com.example.campusrunner.data.model.entity.AuditEvent
import com.example.campusrunner.data.model.entity.AuditStatus
import com.example.campusrunner.data.model.entity.NetMediaModel
import com.example.campusrunner.data.model.response.Order
import com.example.campusrunner.data.source.remote.NetworkClient
import com.example.campusrunner.ui.view.StepItem
import com.example.campusrunner.ui.view.StepState
import com.example.campusrunner.util.toNetMediaModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow

class OrderDetailViewModel : BaseViewModel() {
    var isReviewBtnVisible = false

    var isAudit = true

    var mediaUrl = listOf<NetMediaModel>()

    var step = listOf<StepItem>()

    var pass = false

    val auditEvent = MutableSharedFlow<AuditEvent>()

    val order = MutableStateFlow<Order?>(null)

    fun getOrderById(id: Long) {
        request({
            NetworkClient.apiService.getOrderById(id).onSuccess {
                mediaUrl = it.images.toNetMediaModel()
                if(!isReviewBtnVisible){
                    step = buildSteps(it)
                }
                order.value = it
            }.onFailure {
                errorMsg.emit(it)
            }
        })
    }

    fun audit(pass: Boolean) {
        if (order.value != null) {
            isAudit = true
            this.pass = pass
            request({
                NetworkClient.apiService.auditTask(order.value!!.id, this.pass).onSuccess {
                    auditEvent.emit(AuditEvent(AuditStatus.TRUE, it))
                }.onFailure {
                    auditEvent.emit(AuditEvent(AuditStatus.FALSE, it))
                }
            }, {
                auditEvent.emit(AuditEvent(AuditStatus.ERROR, it.message ?: "请求失败"))
            })
        }
    }

    fun cancel() {
        if (order.value != null) {
            isAudit = false
            request({
                NetworkClient.apiService.forceCancelTask(order.value!!.id).onSuccess {
                    auditEvent.emit(AuditEvent(AuditStatus.TRUE, it))
                }.onFailure {
                    auditEvent.emit(AuditEvent(AuditStatus.FALSE, it))
                }
            }, {
                auditEvent.emit(AuditEvent(AuditStatus.ERROR, it.message ?: "请求失败"))
            })
        }
    }

    fun onRetry() {
        if (isAudit) {
            audit(pass)
        } else {
            cancel()
        }
    }

    private fun buildSteps(order: Order): List<StepItem> {

        // 1. 定义标准流程 (所有节点默认 TODO)
        // 注意：这里用 var 是为了稍后修改状态
        val steps = mutableListOf(
            StepItem("提交", order.createTime),
            StepItem("审核", order.auditTime),
            StepItem("接单", order.grabTime),
            StepItem("完成", order.deliverTime),
            StepItem("确认", order.finishTime)
        )

        // 2. 根据 status 决定哪些节点是 COMPLETED
        // 使用 take(n) 来确定进度走到哪一步了
        val completedCount = when (order.status) {
            0 -> 1 // 提交完成
            1 -> 2 // 审核完成
            2 -> 3 // 接单完成
            3 -> 4 // 送达完成
            4 -> 5 // 确认完成 (全通)
            -1 -> 1 // 提交完成 (审核挂了)
            -2 -> 0 // 特殊处理 (取消可能在任意阶段)
            else -> 0
        }

        // 3. 批量设置 COMPLETED 状态
        if (order.status >= 0) {
            for (i in 0 until completedCount) {
                steps[i] = steps[i].copy(state = StepState.COMPLETED)
            }
        }

        // 4. 处理异常状态 (拒审 & 取消)
        when (order.status) {
            -1 -> {
                // 审核不通过：第2个节点变红
                steps[0] = steps[0].copy(state = StepState.COMPLETED) // 提交肯定成了
                steps[1] = steps[1].copy(state = StepState.REJECTED, time = order.auditTime) // 审核红叉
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
                val cancelStep = StepItem("取消", order.cancelTime, StepState.REJECTED)
                steps.add(lastActiveIndex + 1, cancelStep)
            }
        }

        return steps
    }
}