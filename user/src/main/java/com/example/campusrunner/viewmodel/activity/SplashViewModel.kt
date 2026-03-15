package com.example.campusrunner.viewmodel.activity

import com.example.campusrunner.base.BaseViewModel
import com.example.campusrunner.data.model.entity.LoginUserInfo
import com.example.campusrunner.data.source.local.DbManager
import com.example.campusrunner.data.source.remote.NetworkClient
import com.example.campusrunner.util.UserInfoUtil
import kotlinx.coroutines.flow.MutableStateFlow

class SplashViewModel : BaseViewModel() {

    val jumpTo = MutableStateFlow<String?>(null)

    fun getUserToken() {
        request ({
            val loginUserInfo = DbManager.loginUserDao().getCurrentUser()
            if (loginUserInfo != null) {
                val token = loginUserInfo.token
                UserInfoUtil.saveToken(token)
                getUserInfo(token)
            } else {
                jumpTo.value = "LoginActivity"
            }
        },{
            jumpTo.value = "LoginActivity"
        })
    }

    private fun getUserInfo(token: String) {
        request ({
            NetworkClient.apiService.getUserInfo().onSuccess {
                UserInfoUtil.saveUserInfo(it.id,it.nickname,it.avatar)
                DbManager.initUserDb(it.id)
                val loginUserInfo = LoginUserInfo(it, token)
                DbManager.loginUserDao().saveLoginUser(loginUserInfo)
                jumpTo.value = "MainActivity"
            }.onFailure {
                errorMsg.emit(it)
                jumpTo.value = "LoginActivity"
            }
        },{
            jumpTo.value = "LoginActivity"
        })
    }
}