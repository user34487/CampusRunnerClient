package com.example.campusrunner.viewmodel.activity

import com.example.campusrunner.base.BaseViewModel
import com.example.campusrunner.data.model.response.PostResponse
import com.example.campusrunner.data.source.remote.NetworkClient
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow

class SearchPostViewModel : BaseViewModel() {

    var total: Int = Int.MAX_VALUE
    var current: Int = 0

    var keyword = ""

    val records = MutableStateFlow<List<PostResponse>>(emptyList())

    val loadEvent = MutableSharedFlow<Boolean>()

    fun getSquareByKeyword(page: Int) {
        if (keyword.isNotBlank()) {
            current = page
            request({
                NetworkClient.apiService.getSquare(current, keyword).onSuccess {
                    val temp = records.value.toMutableList()
                    if (current == 1) {
                        temp.clear()
                        total = it.pages
                    }
                    temp.addAll(it.records)
                    records.value = temp
                    loadEvent.emit(true)
                }.onFailure {
                    loadEvent.emit(false)
                    errorMsg.emit(it)
                }
            }, {
                loadEvent.emit(false)
            })
        } else {
            loadEvent.tryEmit(false)
            errorMsg.tryEmit("搜索内容不能为空")
        }
    }
}