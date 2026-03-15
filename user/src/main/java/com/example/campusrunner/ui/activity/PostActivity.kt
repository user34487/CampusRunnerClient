package com.example.campusrunner.ui.activity

import android.content.Intent
import android.view.View
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.drake.brv.utils.divider
import com.drake.brv.utils.grid
import com.drake.brv.utils.models
import com.drake.brv.utils.setup
import com.example.campusrunner.R
import com.example.campusrunner.base.BaseActivity
import com.example.campusrunner.data.model.entity.LocalMediaModel
import com.example.campusrunner.data.model.entity.MediaType
import com.example.campusrunner.data.model.entity.UploadStatus
import com.example.campusrunner.databinding.ActivityPostBinding
import com.example.campusrunner.databinding.ItemPictureBinding
import com.example.campusrunner.ui.dialog.GeneralDialog
import com.example.campusrunner.ui.dialog.MediaSelectDialog
import com.example.campusrunner.ui.dialog.UploadProgressDialog
import com.example.campusrunner.util.MediaHelper
import com.example.campusrunner.util.singleClick
import com.example.campusrunner.util.toast
import com.example.campusrunner.viewmodel.activity.PostViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class PostActivity : BaseActivity<ActivityPostBinding, PostViewModel>() {

    private lateinit var mediaHelper: MediaHelper

    private var uploadDialog: UploadProgressDialog? = null

    override fun initData() {
        val type = intent.getStringExtra("type")
        if (type == "order") {
            mViewModel.isPriceLayoutVisible = true
            mViewModel.getLoginUserInfo()
        } else if (type == "post") {
            mViewModel.isPriceLayoutVisible = false
        }

        mediaHelper = MediaHelper(this) { uri, type ->
            if (uri != null) {
                mViewModel.addMedia(LocalMediaModel(uri, type))
            }
        }
    }

    override fun initView() {
        mBinding.run {
            rvMedia.grid(spanCount = 3, scrollEnabled = false)
                .setup {
                    addType<LocalMediaModel>(R.layout.item_picture)
                    addType<Int>(R.layout.item_add_media)

                    itemTouchHelper = ItemTouchHelper(object : ItemTouchHelper.Callback() {

                        override fun getMovementFlags(
                            rv: RecyclerView,
                            vh: RecyclerView.ViewHolder
                        ): Int {
                            val item = getModel<Any>(vh.layoutPosition)

                            when (item) {
                                is LocalMediaModel -> {
                                    val dragFlags = ItemTouchHelper.UP or ItemTouchHelper.DOWN or
                                            ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
                                    return makeMovementFlags(dragFlags, 0)
                                }

                                else -> {
                                    return 0
                                }
                            }
                        }

                        override fun onMove(
                            rv: RecyclerView,
                            vh: RecyclerView.ViewHolder,
                            target: RecyclerView.ViewHolder
                        ): Boolean {
                            val fromPos = vh.layoutPosition
                            val toPos = target.layoutPosition
                            val targetItem = getModel<Any>(toPos)

                            when (targetItem) {
                                is LocalMediaModel -> {
                                    notifyItemMoved(fromPos, toPos)
                                    mViewModel.onMediaMoved(fromPos, toPos)
                                    return true
                                }

                                else -> {
                                    return false
                                }
                            }
                        }

                        override fun onSwiped(
                            viewHolder: RecyclerView.ViewHolder,
                            direction: Int
                        ) {

                        }

                        override fun isLongPressDragEnabled(): Boolean = true
                    })

                    onBind {
                        val model = getModel<Any>()
                        if (model is LocalMediaModel) {
                            val binding = getBinding<ItemPictureBinding>()
                            when (model.type) {
                                MediaType.IMAGE -> {
                                    binding.ivPlay.visibility = View.GONE
                                }

                                MediaType.VIDEO -> {
                                    binding.ivPlay.visibility = View.VISIBLE
                                }

                                else -> {
                                    return@onBind
                                }
                            }
                            Glide.with(this@PostActivity).load(model.uri).into(binding.ivCover)
                        }
                    }

                    R.id.iv_delete.onClick {
                        mViewModel.deleteMedia(modelPosition)
                    }

                    R.id.cv_cover.onClick {
                        previewMedia(modelPosition)
                    }

                    R.id.cl_root.onClick {
                        val model = getModel<Any>()
                        if (model is Int) {
                            selectMedia()
                        }
                    }
                }.models = mViewModel.mediaList.value

            if (mViewModel.isPriceLayoutVisible) {
                clPrice.visibility = View.VISIBLE
            } else {
                clPrice.visibility = View.GONE
            }

            btnReturn.singleClick {
                finish()
            }

            btnPost.singleClick {
                mViewModel.post(etContent.text.toString(), etPrice.text.toString())
            }
        }
    }

    override fun initObserver() {
        super.initObserver()

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                mViewModel.mediaList.collectLatest {
                    mBinding.rvMedia.models = it
                }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                mViewModel.isPostSuccess.collectLatest {
                    if(it){
                        GeneralDialog(
                            context = this@PostActivity,
                            title = "发布成功，等待管理员审核",
                            onConfirm = {
                                finish()
                            },
                            onCancel = {
                                finish()
                            }
                        ).show()
                    }
                }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                mViewModel.uploadState.collectLatest {
                    when(it.status){
                        UploadStatus.UPLOADING ->{
                            if (uploadDialog == null) {
                                uploadDialog = UploadProgressDialog(this@PostActivity, it.size)
                                uploadDialog?.show()
                            }
                            uploadDialog?.updateProgress(it.finished)
                        }

                        UploadStatus.FAILED->{
                            GeneralDialog(
                                context = this@PostActivity,
                                title = "上传出错，是否重试",
                                onConfirm = {
                                    mViewModel.onConfirm()
                                },
                                onCancel = {
                                    mViewModel.onCancel()
                                }
                            ).show()
                        }

                        UploadStatus.SUCCESS->{
                            uploadDialog?.dismiss()
                            uploadDialog = null
                        }

                        else -> {}
                    }
                }
            }
        }
    }

    private fun selectMedia() {
        MediaSelectDialog(
            context = this,
            onTakePhoto = {
                mediaHelper.takePhoto()
            },
            onRecordVideo = {
                mediaHelper.takeVideo()
            },
            onOpenGallery = {
                mediaHelper.openGalleryMulti { uris, types ->
                    for (i in uris.indices) {
                        val uri = uris[i]
                        val type = types[i]
                        mViewModel.addMedia(LocalMediaModel(uri, type))
                    }
                }
            }
        ).show()
    }

    private fun previewMedia(position: Int) {
        DataHolder.previewList = mViewModel.getMediaList()
        val intent = Intent(this, MediaPreviewActivity::class.java)
        intent.putExtra("position", position)
        startActivity(intent)
    }
}