package com.example.campusrunner.util

import android.annotation.SuppressLint
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import top.zibin.luban.Luban
import top.zibin.luban.OnCompressListener
import java.io.File
import java.io.FileOutputStream
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

@SuppressLint("StaticFieldLeak")
object FileUtil {

    private lateinit var appContext: Context

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    /**
     * 主入口：Uri -> 压缩后的 File
     * 该方法是挂起函数，必须在协程调用
     */
    suspend fun getCompressedFile(uri: Uri, isVideo: Boolean): File? = withContext(Dispatchers.IO) {
        // 1. 先把 Uri 转为本地原始 File (带正确后缀)
        val originalFile = uriToRawFile(uri) ?: return@withContext null

        val sizeInMb = originalFile.length() / (1024 * 1024)
        if (sizeInMb > 50) {
            // 这里可以通过抛异常通知 ViewModel
            throw RuntimeException("文件不能超过 50MB")
        }
        // 视频暂不压缩，直接返回原始文件
        return@withContext originalFile

        // 视频不能大于50MB，图片全部压缩
        /*
        if (isVideo) {
            // 2. 视频处理策略
            // 方案 A: 简单检查大小 (超过 50MB 报错)
            val sizeInMb = originalFile.length() / (1024 * 1024)
            if (sizeInMb > 50) {
                // 这里可以通过抛异常通知 ViewModel
                throw RuntimeException("视频不能超过 50MB")
            }
            // 视频暂不压缩，直接返回原始文件
            return@withContext originalFile
        } else {
            // 3. 图片压缩 (Luban)
            return@withContext compressImage(originalFile)
        }
         */
    }

    // --- 内部方法：Uri 转 File (带后缀) ---
    private fun uriToRawFile(uri: Uri): File? {
        try {
            val contentResolver = appContext.contentResolver

            // 1. 尝试获取真实文件名和后缀
            var fileName = getFileNameFromUri(uri)

            // 如果获取失败，尝试通过 MimeType 推断后缀
            if (fileName == null) {
                val mimeType = contentResolver.getType(uri)
                val extension = MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType) ?: "jpg"
                fileName = "${System.currentTimeMillis()}.$extension"
            }

            // 2. 创建缓存文件
            val cacheDir = File(appContext.cacheDir, "upload_cache")
            if (!cacheDir.exists()) cacheDir.mkdirs()
            val tempFile = File(cacheDir, fileName)

            // 3. 复制流
            contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(tempFile).use { output ->
                    input.copyTo(output)
                }
            }
            return tempFile
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    // --- 内部方法：获取文件名 ---
    private fun getFileNameFromUri(uri: Uri): String? {
        var name: String? = null
        val cursor = appContext.contentResolver.query(uri, null, null, null, null)
        cursor?.use {
            if (it.moveToFirst()) {
                val index = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index != -1) {
                    name = it.getString(index)
                }
            }
        }
        return name
    }

    // --- 内部方法：Luban 图片压缩 (封装为挂起函数) ---
    private suspend fun compressImage(file: File): File = suspendCoroutine { continuation ->
        Luban.with(appContext)
            .load(file)
            .ignoreBy(100) // 100KB 以下不压缩
            .setTargetDir(appContext.cacheDir.absolutePath) // 压缩后放哪
            .setCompressListener(object : OnCompressListener {
                override fun onStart() {}

                override fun onSuccess(compressedFile: File) {
                    // 压缩成功，返回新文件
                    continuation.resume(compressedFile)
                }

                override fun onError(e: Throwable) {
                    // 压缩失败，降级返回原文件
                    e.printStackTrace()
                    continuation.resume(file)
                }
            }).launch()
    }
}