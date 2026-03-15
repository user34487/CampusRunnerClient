package com.example.campusrunner.viewmodel.activity

import com.example.campusrunner.base.BaseViewModel
import com.example.campusrunner.data.model.entity.NetMediaModel
import com.example.campusrunner.data.model.request.PostCommentRequest
import com.example.campusrunner.data.model.response.PostResponse
import com.example.campusrunner.data.model.response.CommentResponse
import com.example.campusrunner.data.source.remote.NetworkClient
import com.example.campusrunner.util.toNetMediaModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow

class PostDetailViewModel : BaseViewModel() {

    var id = -1L
    var mediaUrl = listOf<NetMediaModel>()

    val refreshEvent = MutableSharedFlow<Boolean>()
    val loadEvent = MutableSharedFlow<Boolean>()

    val post = MutableStateFlow<PostResponse?>(null)

    var current = 0
    var total = Int.MAX_VALUE
    val records = MutableStateFlow<List<CommentResponse>>(emptyList())

    var isCollected = MutableStateFlow(false)
    var isLiked = MutableStateFlow(false)

    fun getPostById() {
        request({
            NetworkClient.apiService.getPostById(id).onSuccess {
                mediaUrl = it.media.toNetMediaModel()
                isCollected.value = it.isCollected
                isLiked.value = it.isLiked
                post.value = it
                refreshEvent.emit(true)
                getComment(1)
            }.onFailure {
                errorMsg.emit(it)
                refreshEvent.emit(false)
            }
        }, {
            refreshEvent.emit(false)
        })
    }

    fun getComment(page: Int) {
        current = page
        request({
            NetworkClient.apiService.getPostComment(id, current).onSuccess {
                var temp = records.value.toMutableList()
                if (current == 1) {
                    temp = mutableListOf()
                    total = it.pages
                }
                temp.addAll(it.records)
                records.value = temp
                loadEvent.emit(true)
            }.onFailure {
                errorMsg.emit(it)
                loadEvent.emit(false)
            }
        }, {
            loadEvent.emit(false)
        })
    }

    fun createComment(comment: String) {
        val request = PostCommentRequest(id, comment)
        request({
            NetworkClient.apiService.createPostComment(request).onSuccess {
                val temp = records.value.toMutableList()
                temp.add(0, it)
                records.value = temp
                loadEvent.emit(true)
            }.onFailure {
                errorMsg.emit(it)
                loadEvent.emit(false)
            }
        }, {
            loadEvent.emit(false)
        })
    }

    fun deleteCommentById(id: Long) {
        request({
            NetworkClient.apiService.deletePostComment(id).onSuccess {
                val temp = records.value.toMutableList()
                val delete = temp.find {
                    it.id == id
                }
                temp.remove(delete)
                records.value = temp
                loadEvent.emit(true)
            }.onFailure {
                errorMsg.emit(it)
                loadEvent.emit(false)
            }
        }, {
            loadEvent.emit(false)
        })
    }

    fun like() {
        if (isLiked.value) {
            request({
                NetworkClient.apiService.unlikePost(id).onSuccess {
                    isLiked.value = false
                }.onFailure {
                    errorMsg.emit(it)
                }
            })
        } else {
            request({
                NetworkClient.apiService.likePost(id).onSuccess {
                    isLiked.value = true
                }.onFailure {
                    errorMsg.emit(it)
                }
            })
        }
    }

    fun collect() {
        if (isCollected.value) {
            request({
                NetworkClient.apiService.unCollectPost(id).onSuccess {
                    isCollected.value = false
                }.onFailure {
                    errorMsg.emit(it)
                }
            })
        } else {
            request({
                NetworkClient.apiService.collectPost(id).onSuccess {
                    isCollected.value = true
                }.onFailure {
                    errorMsg.emit(it)
                }
            })
        }
    }
}