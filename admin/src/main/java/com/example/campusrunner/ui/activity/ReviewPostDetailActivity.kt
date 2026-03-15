package com.example.campusrunner.ui.activity

import android.content.Intent
import android.view.View
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.bumptech.glide.Glide
import com.drake.brv.utils.grid
import com.drake.brv.utils.models
import com.drake.brv.utils.setup
import com.example.campusrunner.R
import com.example.campusrunner.base.BaseActivity
import com.example.campusrunner.data.model.entity.MediaType
import com.example.campusrunner.data.model.entity.NetMediaModel
import com.example.campusrunner.databinding.ActivityReviewPostDetailBinding
import com.example.campusrunner.databinding.ItemPictureBinding
import com.example.campusrunner.ui.dialog.ConfirmDialog
import com.example.campusrunner.util.singleClick
import com.example.campusrunner.util.toast
import com.example.campusrunner.viewmodel.activity.ReviewPostDetailViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ReviewPostDetailActivity : BaseActivity<ActivityReviewPostDetailBinding, ReviewPostDetailViewModel>() {

    override fun initData() {
        mViewModel.id =  intent.getLongExtra("id", -1L)
        mViewModel.getPostById()
    }

    override fun initView() {

        mBinding.rvMedia.grid(3)
            .setup {
                addType<NetMediaModel>(R.layout.item_picture)

                onBind {
                    val binding = getBinding<ItemPictureBinding>()
                    val model = getModel<NetMediaModel>()

                    if (model.type == MediaType.IMAGE) {
                        binding.ivPlay.visibility = View.GONE
                    } else if (model.type == MediaType.VIDEO) {
                        binding.ivPlay.visibility = View.VISIBLE
                    }

                    Glide.with(this@ReviewPostDetailActivity).load(model.url).into(binding.ivCover)
                }

                R.id.cv_cover.onClick {
                    previewMedia(modelPosition)
                }
            }

        mBinding.btnPass.singleClick {
            mViewModel.audit(true)
        }

        mBinding.btnReject.singleClick {
            mViewModel.audit(false)
        }

        mBinding.btnReturn.singleClick {
            finish()
        }
    }

    override fun initObserver() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                mViewModel.post.collectLatest {
                    if (it != null) {
                        mBinding.tvContent.text = it.content
                        if (mViewModel.mediaUrl.isEmpty()) {
                            mBinding.rvMedia.visibility = View.GONE
                        } else {
                            mBinding.rvMedia.models = mViewModel.mediaUrl
                        }
                        mBinding.tvPostId.text = it.id.toString()
                        mBinding.tvPublisherId.text = it.publisherId.toString()
                    }
                }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                mViewModel.auditEvent.collectLatest {
                    val intent = Intent()
                    intent.putExtra("id", mViewModel.id)
                    setResult(RESULT_OK, intent)
                    if(it){
                        ConfirmDialog(
                            context = this@ReviewPostDetailActivity,
                            title = "审核成功",
                            onConfirm = {
                                finish()
                            }
                        ).show()
                    }else{
                        finish()
                    }
                }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                mViewModel.errorMsg.collectLatest {
                    toast(it)
                }
            }
        }
    }

    private fun previewMedia(position: Int) {
        MediaDataHolder.previewList = mViewModel.mediaUrl
        val intent = Intent(this, MediaPreviewActivity::class.java)
        intent.putExtra("position", position)
        startActivity(intent)
    }
}