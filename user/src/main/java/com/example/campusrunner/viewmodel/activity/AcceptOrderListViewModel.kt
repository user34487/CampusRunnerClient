package com.example.campusrunner.viewmodel.activity

import com.example.campusrunner.base.BaseViewModel
import com.example.campusrunner.data.model.common.IFilterItem
import com.example.campusrunner.data.model.response.OrderResponse
import com.example.campusrunner.data.source.remote.NetworkClient
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow

class AcceptOrderListViewModel: BaseViewModel() {
    var total: Int = Int.MAX_VALUE
    var current: Int = 0
    var status = GrabbedStatus.ALL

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

    fun getMyGrabbedOrderList(p: Int) {
        current = p
        request({
            NetworkClient.apiService.getMyGrabbedOrderList(current,grabbedStatusToInt(status)).onSuccess {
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

    fun grabbedStatusToInt(status: GrabbedStatus): Int? = when (status) {
        GrabbedStatus.ALL -> null
        GrabbedStatus.PERFORMING -> 2
        GrabbedStatus.CONFIRMING -> 3
        GrabbedStatus.COMPLETED -> 4
        GrabbedStatus.CANCELED -> -2
    }
}

enum class GrabbedStatus(val text: String) : IFilterItem {
    ALL("全部"),
    PERFORMING("待完成"),
    CONFIRMING("待确认"),
    COMPLETED("已完成"),
    CANCELED("已取消");

    override fun getDisplayText() = text
}