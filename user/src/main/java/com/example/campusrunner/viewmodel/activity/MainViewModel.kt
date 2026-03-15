package com.example.campusrunner.viewmodel.activity

import com.example.campusrunner.base.BaseViewModel
import com.example.campusrunner.data.model.entity.LoginUserInfo
import com.example.campusrunner.data.source.local.DbManager
import com.example.campusrunner.data.source.remote.NetworkClient
import com.example.campusrunner.util.UserInfoUtil

class MainViewModel : BaseViewModel(){

    fun getUserInfo() {
        val token = UserInfoUtil.getToken()
        if (token != null) {
            request({
                NetworkClient.apiService.getUserInfo().onSuccess {
                    val loginUserInfo = LoginUserInfo(it, token)
                    DbManager.loginUserDao().insertUser(loginUserInfo)
                }.onFailure {
                    errorMsg.emit(it)
                }
            })
        }
    }

}