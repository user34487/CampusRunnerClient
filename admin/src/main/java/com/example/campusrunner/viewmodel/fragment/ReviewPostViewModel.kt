package com.example.campusrunner.viewmodel.fragment

import com.example.campusrunner.base.BaseViewModel
import com.example.campusrunner.data.model.response.Post
import com.example.campusrunner.data.source.remote.NetworkClient
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow

class ReviewPostViewModel : BaseViewModel(){
    var total: Int = Int.MAX_VALUE
    var current: Int = 0

    val records = MutableStateFlow<List<Post>>(emptyList())
    val loadEvent = MutableSharedFlow<Boolean>()

    fun getPostUnreviewed(page: Int) {
        current = page
        request({
            NetworkClient.apiService.getPost(current, 0).onSuccess {
                var temp = records.value.toMutableList()
                if (current == 1) {
                    temp = mutableListOf()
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
    }
}