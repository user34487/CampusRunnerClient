package com.example.campusrunner.viewmodel.activity

import com.example.campusrunner.base.BaseViewModel
import com.example.campusrunner.data.model.entity.NetMediaModel
import com.example.campusrunner.data.model.response.OrderResponse
import com.example.campusrunner.data.source.remote.NetworkClient
import com.example.campusrunner.util.toNetMediaModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow

class OrderDetailViewModel : BaseViewModel() {

    var id = -1L

    var mediaUrl = listOf<NetMediaModel>()

    var isGrab = false

    val grabEvent = MutableSharedFlow<Boolean>()
    val order = MutableStateFlow<OrderResponse?>(null)

    var isCollected = MutableStateFlow(false)

    fun getOrderById() {
        request({
            NetworkClient.apiService.getOrderById(id).onSuccess {
                mediaUrl = it.images.toNetMediaModel()
                isCollected.value = it.isCollected
                order.value = it
            }.onFailure {
                errorMsg.emit(it)
            }
        })
    }

    fun grab() {
            request({
                NetworkClient.apiService.grabTask(id).onSuccess {
                    grabEvent.emit(true)
                }.onFailure {
                    grabEvent.emit(false)
                    errorMsg.emit(it)
                }
            })
    }

    fun collect() {
        if (isCollected.value) {
            request({
                NetworkClient.apiService.unCollectOrder(id).onSuccess {
                    isCollected.value = false
                }.onFailure {
                    errorMsg.emit(it)
                }
            })
        } else {
            request({
                NetworkClient.apiService.collectOrder(id).onSuccess {
                    isCollected.value = true
                }.onFailure {
                    errorMsg.emit(it)
                }
            })
        }
    }
}