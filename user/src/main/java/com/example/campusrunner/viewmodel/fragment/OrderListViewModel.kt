package com.example.campusrunner.viewmodel.fragment

import com.example.campusrunner.base.BaseViewModel
import com.example.campusrunner.data.model.common.IFilterItem
import com.example.campusrunner.data.model.response.OrderResponse
import com.example.campusrunner.data.source.remote.NetworkClient
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow

class OrderListViewModel : BaseViewModel() {

    var total: Int = Int.MAX_VALUE
    var current: Int = 0
    var status = OrderStatus.ALL

    val records = MutableStateFlow<List<OrderResponse>>(emptyList())

    val loadEvent = MutableSharedFlow<Boolean>()

    val updateOrder = MutableSharedFlow<Pair<Int, OrderResponse>>()

    fun getOrderByIdToUpdate(id: Long, position: Int) {
        request({
            NetworkClient.apiService.getOrderById(id).onSuccess {
                updateOrder.emit(Pair(position, it))
            }
        })
    }

    fun getOrderList(p: Int) {
        current = p
        request({
            NetworkClient.apiService.getMyOrderList(current, postStatusToInt(status)).onSuccess {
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

    fun postStatusToInt(status: OrderStatus): Int? = when (status) {
        OrderStatus.ALL -> null
        OrderStatus.REVIEWING -> 0
        OrderStatus.WAITING -> 1
        OrderStatus.PERFORMING -> 2
        OrderStatus.CONFIRMING -> 3
        OrderStatus.COMPLETED -> 4
        OrderStatus.REJECTED -> -1
        OrderStatus.CANCELED -> -2
    }
}

enum class OrderStatus(val text: String) : IFilterItem {
    ALL("全部"),
    REVIEWING("待审核"),
    WAITING("待接单"),
    PERFORMING("进行中"),
    CONFIRMING("待确认"),
    COMPLETED("已完成"),
    REJECTED("审核不通过"),
    CANCELED("已取消");

    override fun getDisplayText() = text
}