package com.example.campusrunner.viewmodel.activity

import com.example.campusrunner.base.BaseViewModel
import com.example.campusrunner.data.model.response.OrderResponse
import com.example.campusrunner.data.model.response.PostResponse
import com.example.campusrunner.data.model.response.UserResponse
import com.example.campusrunner.data.source.remote.NetworkClient
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow

class OtherUserInfoViewModel : BaseViewModel() {
    var id = -1L
    val userInfo = MutableStateFlow<UserResponse?>(null)
    fun getOtherUserInfo(){
        request({
            NetworkClient.apiService.getOtherUserInfo(id).onSuccess {
                userInfo.value = it
            }.onFailure {
                errorMsg.emit(it)
            }
        })
    }
}