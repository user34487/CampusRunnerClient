package com.example.campusrunner.viewmodel.fragment

import com.example.campusrunner.base.BaseViewModel
import com.example.campusrunner.data.model.request.RegisterRequest
import com.example.campusrunner.data.source.remote.NetworkClient
import kotlinx.coroutines.flow.MutableStateFlow

class RegisterViewModel : BaseViewModel() {

    private var isAccountPassed = false
    private var isFirstPasswordPassed = false
    private var isSecondPasswordPassed = false

    val canRegisterBtnClick = MutableStateFlow(false)

    val isRegisterSuccess = MutableStateFlow(false)

    fun checkAccount(account: String?) {
        isAccountPassed = if (account == null) {
            false
        } else if (account.length < 4) {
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
        } else if (password.length < 4) {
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
        } else if (password.length < 4) {
            false
        } else {
            true
        }
        canRegisterBtnClick.value = isAccountPassed && isFirstPasswordPassed && isSecondPasswordPassed
    }

    fun register(account: String?, password1: String?, password2: String?) {
        if (account != null && password1 != null && password2 != null) {
            if (password1 == password2) {
                val requestBody = RegisterRequest(account, password1)
                request({
                    NetworkClient.apiService.createAdmin(requestBody).onSuccess {
                        isRegisterSuccess.value = true
                    }.onFailure {
                        errorMsg.emit(it)
                    }
                })
            } else {
                errorMsg.tryEmit("两次密码不相同！")
            }
        }
    }
}