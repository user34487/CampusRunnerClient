package com.example.campusrunner.viewmodel.activity

import com.example.campusrunner.base.BaseViewModel
import com.example.campusrunner.data.model.entity.LoginUserInfo
import com.example.campusrunner.data.model.entity.LocalMediaModel
import com.example.campusrunner.data.model.entity.MediaType
import com.example.campusrunner.data.model.entity.UploadStatus
import com.example.campusrunner.data.model.entity.UploadTask
import com.example.campusrunner.data.model.request.PostOrderRequest
import com.example.campusrunner.data.model.request.PostPostRequest
import com.example.campusrunner.data.source.local.DbManager
import com.example.campusrunner.data.source.remote.NetworkClient
import com.example.campusrunner.util.FileUtil
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody

class PostViewModel : BaseViewModel() {

    private val currentList = mutableListOf<Any>(0)

    val mediaList = MutableStateFlow(currentList.toList())

    var isPriceLayoutVisible = true

    private lateinit var loginUserInfo: LoginUserInfo

    // 任务列表
    private val uploadTasks = mutableListOf<UploadTask>()
    private lateinit var content: String
    private lateinit var price: String

    val uploadState = MutableStateFlow(UploadState())

    val isPostSuccess = MutableSharedFlow<Boolean>()

    fun addMedia(media: LocalMediaModel) {

        val addIconIndex = currentList.indexOfFirst { it is Int }

        if (addIconIndex != -1) {
            currentList.add(addIconIndex, media)
        } else {
            currentList.add(media)
        }

        if (currentList.size > 9) {
            currentList.removeAt(currentList.size - 1)
        }

        mediaList.value = currentList.toList()
    }

    fun deleteMedia(position: Int) {
        if (position in currentList.indices) {
            currentList.removeAt(position)

            val hasAddIcon = currentList.any { it is Int }
            if (!hasAddIcon) {
                currentList.add(0)
            }

            mediaList.value = currentList.toList()
        }
    }

    fun onMediaMoved(fromPosition: Int, toPosition: Int) {
        if (fromPosition < currentList.size && toPosition < currentList.size) {
            val temp = currentList[fromPosition]
            currentList.removeAt(fromPosition)
            currentList.add(toPosition, temp)
        }
    }

    fun getMediaList(): List<LocalMediaModel> {
        return currentList.filterIsInstance<LocalMediaModel>()
    }

    fun getLoginUserInfo() {
        request(
            {
                loginUserInfo = DbManager.loginUserDao().getCurrentUser()!!
            }
        )
    }

    fun post(content: String, price: String) {
        if (checkInput(content, price)) {
            this.content = content
            this.price = price

            if (getMediaList().isNotEmpty()) {
                uploadTasks.clear()
                getMediaList().forEach {
                    uploadTasks.add(UploadTask(it.uri, it.type))
                }

                request({
                    compressAllFiles()
                    uploadFilesAndSubmit()
                }, {
                    clearCache()
                })
            } else {
                val title = content.trimStart().take(16)
                postPost(title)
            }
        }
    }

    private fun checkInput(content: String, price: String): Boolean {
        if (getMediaList().isEmpty() && isPriceLayoutVisible) {
            errorMsg.tryEmit("你还没有选择图片或视频")
            return false
        }

        if (content.isBlank()) {
            errorMsg.tryEmit("你还没有输入内容")
            return false
        }

        if (isPriceLayoutVisible) {
            if (price.isBlank()) {
                errorMsg.tryEmit("你还没有输入金额")
                return false
            }

            if (price.toInt() > loginUserInfo.coins) {
                errorMsg.tryEmit("余额不足，无法支付")
                return false
            }
        }

        return true
    }

    /**
     * 压缩图片与检查视频大小
     */
    private suspend fun compressAllFiles() {
        for (task in uploadTasks) {
            task.status = UploadStatus.COMPRESSING
            val file = FileUtil.getCompressedFile(task.uri, task.type == MediaType.VIDEO)

            if (file == null) {
                task.status = UploadStatus.FAILED
                break
            } else {
                task.file = file
                task.status = UploadStatus.READY
            }
        }
    }

    /**
     * 串行上传 + 提交
     * 支持重试：从第一个 FAILED/IDLE 的任务开始
     */
    private suspend fun uploadFilesAndSubmit() {

        // 找到第一个没成功的任务开始
        val size = uploadTasks.size
        var start = uploadTasks.indexOfFirst { it.status != UploadStatus.SUCCESS }

        if (start in 0..<size) {
            uploadState.update {
                it.copy(
                    size = uploadTasks.size,
                    finished = start,
                    status = UploadStatus.UPLOADING
                )
            }
        } else {
            return
        }

        loop@ for (task in uploadTasks) {
            if (task.status == UploadStatus.SUCCESS) {
                continue
            }

            task.status = UploadStatus.UPLOADING

            val file = task.file!!

            val mimeType = if (task.type == MediaType.VIDEO) "video/mp4" else "image/jpeg"
            val body = MultipartBody.Part.createFormData(
                "file",
                file.name,
                file.asRequestBody(mimeType.toMediaTypeOrNull())
            )
            val type = if (isPriceLayoutVisible) "task" else "forum"
            val module = type.toRequestBody("text/plain".toMediaTypeOrNull())

            NetworkClient.apiService.uploadFile(body, module).onSuccess {
                task.serverUrl = it
                task.status = UploadStatus.SUCCESS
            }.onFailure {
                task.status = UploadStatus.FAILED
                uploadState.update {
                    it.copy(
                        status = UploadStatus.FAILED
                    )
                }
                break@loop
            }

            start += 1
            uploadState.update {
                it.copy(
                    finished = start,
                )
            }
        }

        if (start == size) {
            uploadState.update {
                it.copy(
                    status = UploadStatus.SUCCESS
                )
            }
            // 全部成功，拼接 URL 提交
            val urls = uploadTasks.joinToString(",") { it.serverUrl!! }
            submitPost(urls)
        }
    }

    fun onConfirm() {
        request({
            uploadFilesAndSubmit()
        })
    }

    fun onCancel() {
        clearCache()
    }

    private fun submitPost(urls: String) {
        val title = content.trimStart().take(16)
        if (isPriceLayoutVisible) {
            postOrder(title, urls)
        } else {
            postPost(title, urls)
        }
        clearCache()
    }

    private fun postOrder(title: String, urls: String) {
        request({
            val request = PostOrderRequest(title, content, price, urls)
            NetworkClient.apiService.createOrder(request).onSuccess {
                isPostSuccess.emit(true)
            }.onFailure {
                errorMsg.emit(it)
            }
        })
    }

    private fun postPost(title: String, urls: String? = null) {
        request({
            val request = PostPostRequest(title, content, urls)
            NetworkClient.apiService.createPost(request).onSuccess {
                isPostSuccess.emit(true)
            }.onFailure {
                errorMsg.emit(it)
            }
        })
    }

    private fun clearCache() {
        // 删除所有压缩生成的临时文件
        uploadTasks.forEach { it.file?.delete() }
    }
}

data class UploadState(
    val size: Int = 0,
    val finished: Int = 0,
    val status: UploadStatus = UploadStatus.READY
)