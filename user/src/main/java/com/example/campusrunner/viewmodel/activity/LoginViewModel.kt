package com.example.campusrunner.viewmodel.activity

import android.util.Log
import com.example.campusrunner.base.BaseViewModel
import com.example.campusrunner.data.model.entity.LoginUserInfo
import com.example.campusrunner.data.model.request.LoginRequest
import com.example.campusrunner.data.source.local.DbManager
import com.example.campusrunner.data.source.remote.NetworkClient
import com.example.campusrunner.util.UserInfoUtil
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow

class LoginViewModel : BaseViewModel() {

    var action = WSAction.START_SERVICE

    private var isAccountPassed = false
    private var isPasswordPassed = false

    val canLoginBtnClick = MutableStateFlow(false)

    val isLoginSuccess = MutableSharedFlow<Boolean>()

    fun checkAccount(account: String?) {
        isAccountPassed = if (account == null) {
            false
        } else if (account.length < 6) {
            false
        } else {
            true
        }
        canLoginBtnClick.value = isAccountPassed && isPasswordPassed
    }

    fun checkPassword(password: String?) {
        isPasswordPassed = if (password == null) {
            false
        } else if (password.length < 6) {
            false
        } else {
            true
        }
        canLoginBtnClick.value = isAccountPassed && isPasswordPassed
    }

    fun login(account: String?, password: String?) {
        if (account != null && password != null) {
            val requestBody = LoginRequest(account, password)
            request({
                NetworkClient.apiService.loginUser(requestBody).onSuccess {
                    UserInfoUtil.saveToken(it)
                    getUserInfo(it)
                }.onFailure {
                    errorMsg.emit(it)
                }
            })
        }
    }

    private fun getUserInfo(token: String) {
        request({
            NetworkClient.apiService.getUserInfo().onSuccess {
                UserInfoUtil.saveUserInfo(it.id, it.nickname, it.avatar)
                DbManager.initUserDb(it.id)
                val loginUserInfo = LoginUserInfo(it, token)
                DbManager.loginUserDao().saveLoginUser(loginUserInfo)
                isLoginSuccess.emit(true)
            }.onFailure {
                errorMsg.emit(it)
            }
        })
    }
}

enum class WSAction {
    START_SERVICE, CONNECT_WS, RECONNECT_WS
}