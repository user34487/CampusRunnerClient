package com.example.campusrunner.viewmodel.activity

import com.example.campusrunner.base.BaseViewModel
import com.example.campusrunner.data.model.entity.LoginAdminInfo
import com.example.campusrunner.data.model.entity.Role
import com.example.campusrunner.data.model.request.LoginRequest
import com.example.campusrunner.data.source.local.DbManager
import com.example.campusrunner.data.source.remote.NetworkClient
import com.example.campusrunner.util.TokenUtil
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class LoginViewModel : BaseViewModel() {

    private var isAccountPassed = false
    private var isPasswordPassed = false

    val canLoginBtnClick = MutableStateFlow(false)

    val loginData = MutableStateFlow(LoginData())

    fun checkAccount(account: String?) {
        isAccountPassed = if (account == null) {
            false
        } else if (account.length < 4) {
            false
        } else {
            true
        }
        canLoginBtnClick.value = isAccountPassed && isPasswordPassed
    }

    fun checkPassword(password: String?) {
        isPasswordPassed = if (password == null) {
            false
        } else if (password.length < 4) {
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
                NetworkClient.apiService.loginAdmin(requestBody).onSuccess {
                    TokenUtil.saveToken(it)
                    getAdminInfo(it)
                }.onFailure {
                    errorMsg.emit(it)
                }
            })
        }
    }

    private fun getAdminInfo(token: String) {
        request({
            NetworkClient.apiService.getAdminInfo().onSuccess {
                val loginAdminInfo = LoginAdminInfo(it, token)
                DbManager.loginAdminDao().saveLoginAdmin(loginAdminInfo)
                val role = Role.from(it.role)
                loginData.update { data ->
                    data.copy(
                        isLoginSuccess = true,
                        role = role
                    )
                }
            }.onFailure {
                errorMsg.emit(it)
            }
        })
    }
}

data class LoginData(
    val isLoginSuccess: Boolean = false,
    val role: Role = Role.OTHER
)