package com.example.campusrunner.util

import android.Manifest
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.example.campusrunner.data.model.entity.MediaType
import java.io.File
import java.io.IOException

/**
 * 媒体选择工具类 (支持图片/视频/拍摄)
 * 自动清理缓存文件
 */
class MediaHelper(
    private val owner: LifecycleOwner, // Activity 或 Fragment
    private val callback: (Uri?, MediaType) -> Unit
) : DefaultLifecycleObserver {

    private val context = when (owner) {
        is ComponentActivity -> owner
        is Fragment -> owner.requireContext()
        else -> throw IllegalArgumentException("Owner must be Activity or Fragment")
    }

    private val contentResolver = context.contentResolver

    private val activityResultRegistry = when (owner) {
        is ComponentActivity -> owner.activityResultRegistry
        is Fragment -> owner.requireActivity().activityResultRegistry
        else -> throw IllegalArgumentException("Unknown owner")
    }

    // 临时文件 Uri (用于拍照/录像)
    private var tempUri: Uri? = null

    // 记录生成的临时文件路径，用于 onDestroy 清理
    private val tempFiles = mutableListOf<File>()

    // --- 新增：录音相关变量 ---
    private var mediaRecorder: MediaRecorder? = null
    private var currentAudioFile: File? = null
    private var isRecording = false

    // ===========================================
    //              Launchers 定义
    // ===========================================

    // 1. 相册选择 (系统自带)
    private lateinit var pickMediaLauncher: ActivityResultLauncher<PickVisualMediaRequest>

    private lateinit var pickMultipleLauncher: ActivityResultLauncher<PickVisualMediaRequest>

    // 2. 拍照
    private lateinit var takePhotoLauncher: ActivityResultLauncher<Uri>

    // 3. 拍视频
    private lateinit var takeVideoLauncher: ActivityResultLauncher<Uri>

    // 4. 权限申请 (相机)
    private lateinit var permissionLauncher: ActivityResultLauncher<Array<String>>

    // 记录当前要执行的动作 (权限通过后重试)
    private var pendingAction: (() -> Unit)? = null

    private var onMultiMediaSelected: ((List<Uri>, List<MediaType>) -> Unit)? = null

    init {
        // 注册生命周期监听
        owner.lifecycle.addObserver(this)
    }

    // 在 onCreate 中注册 Launcher (必须！)
    override fun onCreate(owner: LifecycleOwner) {
        val registry =
            if (this.owner is Fragment) this.owner.requireActivity().activityResultRegistry
            else (this.owner as ComponentActivity).activityResultRegistry

        // --- 注册选择器 ---
        pickMediaLauncher = registry.register(
            "key_pick_media",
            owner,
            ActivityResultContracts.PickVisualMedia()
        ) { uri ->
            if (uri != null) {
                // 判断类型
                val type = try {
                    val mimeType = contentResolver.getType(uri)
                    when {
                        mimeType?.startsWith("image/") == true -> MediaType.IMAGE
                        mimeType?.startsWith("video/") == true -> MediaType.VIDEO
                        else -> {
                            // 通过文件扩展名再次判断
                            val path = uri.toString().lowercase()
                            when {
                                path.contains(".jpg") || path.contains(".jpeg") ||
                                        path.contains(".png") || path.contains(".gif") -> MediaType.IMAGE

                                path.contains(".mp4") || path.contains(".avi") ||
                                        path.contains(".mov") || path.contains(".mkv") -> MediaType.VIDEO

                                else -> MediaType.OTHER
                            }
                        }
                    }
                } catch (e: Exception) {
                    if (uri.toString().contains("video")) MediaType.VIDEO else MediaType.IMAGE
                }
                callback(uri, type)
            }
        }

        // --- 注册拍照 ---
        takePhotoLauncher = registry.register(
            "key_take_photo",
            owner,
            ActivityResultContracts.TakePicture()
        ) { success ->
            if (success && tempUri != null) callback(tempUri, MediaType.IMAGE)
        }

        // --- 注册录像 ---
        takeVideoLauncher = registry.register(
            "key_take_video",
            owner,
            ActivityResultContracts.CaptureVideo()
        ) { success ->
            if (success && tempUri != null) callback(tempUri, MediaType.VIDEO)
        }

        // --- 注册权限 ---
        // 修改权限注册：支持多权限数组
        permissionLauncher = registry.register(
            "key_permission",
            owner,
            ActivityResultContracts.RequestMultiplePermissions()
        ) { result ->
            // result 是 Map<String, Boolean>
            val allGranted = result.values.all { it }
            if (allGranted) {
                pendingAction?.invoke()
            } else {
                Toast.makeText(context, "缺少必要权限", Toast.LENGTH_SHORT).show()
            }
            pendingAction = null
        }

        // 注册多选 Launcher
        pickMultipleLauncher = registry.register(
            "key_pick_multi", owner,
            ActivityResultContracts.PickMultipleVisualMedia(9)
        ) // 最大数量 9
        { uris ->
            if (uris.isNotEmpty()) {
                val types = mutableListOf<MediaType>()
                uris.forEach { uri ->
                    val type = try {
                        val mimeType = contentResolver.getType(uri)
                        when {
                            mimeType?.startsWith("image/") == true -> MediaType.IMAGE
                            mimeType?.startsWith("video/") == true -> MediaType.VIDEO
                            else -> {
                                // 通过文件扩展名再次判断
                                val path = uri.toString().lowercase()
                                when {
                                    path.contains(".jpg") || path.contains(".jpeg") ||
                                            path.contains(".png") || path.contains(".gif") -> MediaType.IMAGE

                                    path.contains(".mp4") || path.contains(".avi") ||
                                            path.contains(".mov") || path.contains(".mkv") -> MediaType.VIDEO

                                    else -> MediaType.OTHER
                                }
                            }
                        }
                    } catch (e: Exception) {
                        if (uri.toString().contains("video")) MediaType.VIDEO else MediaType.IMAGE
                    }
                    types.add(type)
                }
                onMultiMediaSelected?.invoke(uris, types)
            }
        }
    }

    // 在 onDestroy 中清理临时文件
    override fun onDestroy(owner: LifecycleOwner) {
        // 销毁时停止录音并释放
        stopRecording(cancel = true)
        tempFiles.forEach { file ->
            if (file.exists()) {
                file.delete()
            }
        }
        tempFiles.clear()
        owner.lifecycle.removeObserver(this)
    }

    // ===========================================
    //              公开方法
    // ===========================================

    /**
     * 从相册选择
     */
    fun openGallery(onlyImage: Boolean = false) {
        val request = if (onlyImage) {
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        } else {
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
        }
        pickMediaLauncher.launch(request)
    }

    /**
     * 打开相册多选
     * @param callback 回调结果列表
     */
    fun openGalleryMulti(callback: (List<Uri>, List<MediaType>) -> Unit) {
        this.onMultiMediaSelected = callback

        // 只能选图片和视频混合，或者只选图片
        pickMultipleLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
        )
    }

    /**
     * 拍照
     */
    fun takePhoto() {
        pendingAction = { capture(MediaType.IMAGE) }
        permissionLauncher.launch(arrayOf(Manifest.permission.CAMERA))
    }

    /**
     * 录像
     */
    fun takeVideo() {
        pendingAction = { capture(MediaType.VIDEO) }
        permissionLauncher.launch(arrayOf(Manifest.permission.CAMERA))
    }

    /**
     * 开始录音
     * 通常在 "按住说话" 的 OnTouchListener.ACTION_DOWN 中调用
     */
    fun startRecording() {
        pendingAction = { startRecordingInternal() }
        permissionLauncher.launch(arrayOf(Manifest.permission.RECORD_AUDIO))
    }

    /**
     * 停止录音
     * @param onResult 临时回调，只针对这次录音有效
     */
    fun stopRecording(cancel: Boolean = false, onResult: ((Uri?) -> Unit)? = null) {
        if (!isRecording) return

        try {
            mediaRecorder?.stop()
            mediaRecorder?.release()
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            mediaRecorder = null
            isRecording = false
        }

        if (cancel) {
            currentAudioFile?.delete()
            onResult?.invoke(null)
        } else {
            currentAudioFile?.let { file ->
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

                // 如果传了临时回调，就只调临时的，不调全局的（防止 Activity 重复处理）
                if (onResult != null) {
                    onResult(uri)
                } else {
                    // 否则走全局回调
                    callback(uri, MediaType.AUDIO)
                }
            }
        }
    }

    // 内部执行拍摄
    private fun capture(type: MediaType) {
        val cacheDir = context.externalCacheDir ?: context.cacheDir
        val fileName = if (type == MediaType.IMAGE) "temp_img_${System.currentTimeMillis()}.jpg"
        else "temp_video_${System.currentTimeMillis()}.mp4"

        val file = File(cacheDir, fileName)
        tempFiles.add(file) // 加入清理列表

        // 获取 Uri
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        tempUri = uri

        if (type == MediaType.IMAGE) {
            takePhotoLauncher.launch(uri)
        } else {
            takeVideoLauncher.launch(uri)
        }
    }

    private fun startRecordingInternal() {
        val cacheDir = context.externalCacheDir ?: context.cacheDir
        val file = File(cacheDir, "temp_audio_${System.currentTimeMillis()}.m4a")
        tempFiles.add(file)
        currentAudioFile = file

        mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }.apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4) // 推荐 mp4/m4a 格式
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)    // 高效编码
            setOutputFile(file.absolutePath)

            try {
                prepare()
                start()
                isRecording = true
            } catch (e: IOException) {
                e.printStackTrace()
                isRecording = false
            }
        }
    }
}