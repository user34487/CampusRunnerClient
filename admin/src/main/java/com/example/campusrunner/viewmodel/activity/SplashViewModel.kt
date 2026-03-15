package com.example.campusrunner.viewmodel.activity

import com.example.campusrunner.base.BaseViewModel
import com.example.campusrunner.data.model.entity.LoginAdminInfo
import com.example.campusrunner.data.model.entity.Role
import com.example.campusrunner.data.source.local.DbManager
import com.example.campusrunner.data.source.remote.NetworkClient
import com.example.campusrunner.util.TokenUtil
import kotlinx.coroutines.flow.MutableStateFlow

class SplashViewModel : BaseViewModel() {

    val role = MutableStateFlow<Role?>(null)

    fun getAdminToken() {
        request({
            val loginAdminInfo = DbManager.loginAdminDao().getCurrentAdmin()
            if (loginAdminInfo != null) {
                val token = loginAdminInfo.token
                TokenUtil.saveToken(token)
                getAdminInfo(token)
            } else {
                role.value = Role.OTHER
            }
        }, {
            role.value = Role.OTHER
        })
    }

    private fun getAdminInfo(token: String) {
        request({
            NetworkClient.apiService.getAdminInfo().onSuccess {
                val loginAdminInfo = LoginAdminInfo(it, token)
                DbManager.loginAdminDao().saveLoginAdmin(loginAdminInfo)
                role.value = Role.Companion.from(it.role)
            }.onFailure {
                errorMsg.emit(it)
                role.value = Role.OTHER
            }
        }, {
            role.value = Role.OTHER
        })
    }
}