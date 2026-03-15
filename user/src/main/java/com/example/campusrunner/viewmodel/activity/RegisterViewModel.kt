package com.example.campusrunner.viewmodel.activity

import com.example.campusrunner.base.BaseViewModel
import com.example.campusrunner.data.model.entity.LoginUserInfo
import com.example.campusrunner.data.model.request.RegisterRequest
import com.example.campusrunner.data.source.local.DbManager
import com.example.campusrunner.data.source.remote.NetworkClient
import com.example.campusrunner.util.UserInfoUtil
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow

class RegisterViewModel : BaseViewModel() {

    var action = WSAction.START_SERVICE

    private var isAccountPassed = false
    private var isFirstPasswordPassed = false
    private var isSecondPasswordPassed = false

    val canRegisterBtnClick = MutableStateFlow(false)

    val isRegisterSuccess = MutableSharedFlow<Boolean>()

    fun checkAccount(account: String?) {
        isAccountPassed = if (account == null) {
            false
        } else if (account.length < 6) {
            false
        } else {
            true
        }
        canRegisterBtnClick.value =
            isAccountPassed && isFirstPasswordPassed && isSecondPasswordPassed
    }

    fun checkFirstPassword(password: String?) {
        isFirstPasswordPassed = if (password == null) {
            false
        } else if (password.length < 6) {
            false
        } else {
            true
        }
        canRegisterBtnClick.value =
            isAccountPassed && isFirstPasswordPassed && isSecondPasswordPassed
    }

    fun checkSecondPassword(password: String?) {
        isSecondPasswordPassed = if (password == null) {
            false
        } else if (password.length < 6) {
            false
        } else {
            true
        }
        canRegisterBtnClick.value =
            isAccountPassed && isFirstPasswordPassed && isSecondPasswordPassed
    }

    fun register(account: String?, password1: String?, password2: String?) {
        if (account != null && password1 != null && password2 != null) {
            if (password1 == password2) {
                val requestBody = RegisterRequest(account, password1)
                request({
                    NetworkClient.apiService.registerUser(requestBody).onSuccess {
                        UserInfoUtil.saveToken(it)
                        getUserInfo(it)
                    }.onFailure {
                        errorMsg.emit(it)
                    }
                })
            } else {
                errorMsg.tryEmit("两次密码不相同！")
            }
        }
    }

    private fun getUserInfo(token: String) {
        request({
            NetworkClient.apiService.getUserInfo().onSuccess {
                UserInfoUtil.saveUserInfo(it.id,it.nickname,it.avatar)
                DbManager.initUserDb(it.id)
                val loginUserInfo = LoginUserInfo(it, token)
                DbManager.loginUserDao().saveLoginUser(loginUserInfo)
                isRegisterSuccess.emit(true)
            }.onFailure {
                errorMsg.emit(it)
            }
        })
    }
}