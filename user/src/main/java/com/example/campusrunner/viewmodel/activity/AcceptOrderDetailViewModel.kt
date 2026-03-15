package com.example.campusrunner.viewmodel.activity

import com.example.campusrunner.base.BaseViewModel
import com.example.campusrunner.data.model.entity.NetMediaModel
import com.example.campusrunner.data.model.response.OrderResponse
import com.example.campusrunner.data.source.remote.NetworkClient
import com.example.campusrunner.ui.view.StepItem
import com.example.campusrunner.ui.view.StepState
import com.example.campusrunner.util.toNetMediaModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow

class AcceptOrderDetailViewModel : BaseViewModel() {

    var id = -1L
    var mediaUrl = listOf<NetMediaModel>()

    var step = listOf<StepItem>()

    val completeEvent = MutableSharedFlow<Boolean>()

    val order = MutableStateFlow<OrderResponse?>(null)

    fun getOrderById() {
            request({
                NetworkClient.apiService.getOrderById(id).onSuccess {
                    mediaUrl = it.images.toNetMediaModel()
                    step = buildSteps(it)
                    order.value = it
                }.onFailure {
                    errorMsg.emit(it)
                }
            })
    }

    fun complete() {
            request({
                NetworkClient.apiService.completeOrder(id).onSuccess {
                    completeEvent.emit(true)
                }.onFailure {
                    errorMsg.emit(it)
                }
            })
    }

    private fun buildSteps(order: OrderResponse): List<StepItem> {

        val steps = mutableListOf(
            StepItem("接单", order.grabTime),
            StepItem("完成", order.deliverTime),
            StepItem("确认", order.finishTime)
        )

        val completedCount = when (order.status) {
            2 -> 1 // 接单完成
            3 -> 2 // 送达完成
            4 -> 3 // 确认完成 (全通)
            -2 -> 0 // 特殊处理 (取消可能在任意阶段)
            else -> 0
        }

        // 3. 批量设置 COMPLETED 状态
        if (order.status >= 0) {
            for (i in 0 until completedCount) {
                steps[i] = steps[i].copy(state = StepState.COMPLETED)
            }
        }

        // 4. 处理异常状态 (取消)
        if (order.status == -2) {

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

        return steps
    }
}