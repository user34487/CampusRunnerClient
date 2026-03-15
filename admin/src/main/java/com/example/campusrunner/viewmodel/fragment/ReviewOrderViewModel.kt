package com.example.campusrunner.viewmodel.fragment

import com.example.campusrunner.base.BaseViewModel
import com.example.campusrunner.data.model.response.Order
import com.example.campusrunner.data.source.remote.NetworkClient
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow

class ReviewOrderViewModel : BaseViewModel() {

    var total: Int = Int.MAX_VALUE
    var current: Int = 0

    val records = MutableStateFlow<List<Order>>(emptyList())
    val loadEvent = MutableSharedFlow<Boolean>()

    fun getOrderUnreviewed(page: Int) {
        current = page
        request({
            NetworkClient.apiService.getTaskOrder(current, 0).onSuccess {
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
}