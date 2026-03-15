package com.example.campusrunner.viewmodel.fragment

import com.example.campusrunner.base.BaseViewModel
import com.example.campusrunner.data.model.response.PostResponse
import com.example.campusrunner.data.source.remote.NetworkClient
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow

class PostCollectionListViewModel: BaseViewModel() {

    var total: Int = Int.MAX_VALUE
    var current: Int = 0

    val records = MutableStateFlow<List<PostResponse>>(emptyList())

    val loadEvent = MutableSharedFlow<Boolean>()

    fun getMyCollectedPostList(page: Int){
        current = page
        request({
            NetworkClient.apiService.getMyCollectedPostList(current).onSuccess {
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
    }

}