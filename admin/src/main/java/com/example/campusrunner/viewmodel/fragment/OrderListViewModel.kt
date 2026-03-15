package com.example.campusrunner.viewmodel.fragment

import com.example.campusrunner.base.BaseViewModel
import com.example.campusrunner.data.model.response.Order
import com.example.campusrunner.data.source.remote.NetworkClient
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow

class OrderListViewModel : BaseViewModel() {
    // 默认展开
    var isExpanded = true
    var total: Int = Int.MAX_VALUE
    var current: Int = 0

    var isRange = true

    var orderId: Long? = null
    var userId: Long? = null
    var userType = UserType.ALL
    var status = OrderStatus.ALL

    val records = MutableStateFlow<List<Order>>(emptyList())
    val loadEvent = MutableSharedFlow<Boolean>()

    val updateOrder = MutableSharedFlow<Pair<Int, Order>>()

    fun getOrderByIdToUpdate(id: Long, position: Int) {
        request({
            NetworkClient.apiService.getOrderById(id).onSuccess {
                updateOrder.emit(Pair(position, it))
            }
        })
    }

    fun getOrder(page: Int) {
        current = page
        request({
            NetworkClient.apiService.getTaskOrder(
                current,
                orderStatusToInt(status),
                userId,
                userTypeToString(userType)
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

    fun getOrderById() {
        orderId?.let { id ->
            request({
                NetworkClient.apiService.getOrderById(id).onSuccess {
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

    fun orderStatusToInt(status: OrderStatus?): Int? = when (status) {
        OrderStatus.ALL -> null
        OrderStatus.REVIEWING -> 0
        OrderStatus.WAITING -> 1
        OrderStatus.PERFORMING -> 2
        OrderStatus.CONFIRMING -> 3
        OrderStatus.COMPLETED -> 4
        OrderStatus.REJECTED -> -1
        OrderStatus.CANCELED -> -2
        else -> null
    }

    fun userTypeToString(type: UserType): String? = when (type) {
        UserType.ALL -> null
        UserType.PUBLISHER -> "publisher"
        UserType.EXECUTOR -> "executor"
    }
}

enum class OrderStatus {
    ALL,
    REVIEWING,
    WAITING,
    PERFORMING,
    CONFIRMING,
    COMPLETED,
    REJECTED,
    CANCELED
}

enum class UserType {
    ALL, PUBLISHER, EXECUTOR
}