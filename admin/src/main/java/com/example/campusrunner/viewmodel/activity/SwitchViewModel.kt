package com.example.campusrunner.viewmodel.activity

import com.example.campusrunner.R
import com.example.campusrunner.base.BaseViewModel
import com.example.campusrunner.data.model.entity.LoginAdminInfo
import com.example.campusrunner.data.model.entity.MineMenuModel
import com.example.campusrunner.data.model.entity.Role
import com.example.campusrunner.data.source.local.DbManager
import com.example.campusrunner.data.source.remote.NetworkClient
import com.example.campusrunner.util.TokenUtil
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class SwitchViewModel : BaseViewModel() {

    val userList = MutableStateFlow<List<Any>?>(null)

    val switchData = MutableStateFlow(SwitchData())

    fun getAllUsers() {
        request({
            val users = DbManager.loginAdminDao().getAllUsers()
            val data = mutableListOf<Any>()
            data.addAll(users)
            data.add(MineMenuModel(0, R.drawable.ic_add, "添加新账号"))
            userList.value = data
        })
    }

    fun switchAccount(token: String) {
        val previousToken = TokenUtil.getToken() ?: ""
        TokenUtil.saveToken(token)
        request({
            NetworkClient.apiService.getAdminInfo().onSuccess {
                val loginAdminInfo = LoginAdminInfo(it, token)
                DbManager.loginAdminDao().saveLoginAdmin(loginAdminInfo)
                val role = Role.from(it.role)
                switchData.update { data ->
                    data.copy(
                        isSwitchSuccess = true,
                        role = role
                    )
                }
            }.onFailure {
                TokenUtil.saveToken(previousToken)
                errorMsg.emit(it)
            }
        }, {
            TokenUtil.saveToken(previousToken)
        })
    }

    fun deleteAccount(name: String) {
        request({
            if (DbManager.loginAdminDao().deleteUserByName(name) > 0) {
                getAllUsers()
            }
        })
    }
}

data class SwitchData(
    val isSwitchSuccess: Boolean = false,
    val role: Role = Role.OTHER
)