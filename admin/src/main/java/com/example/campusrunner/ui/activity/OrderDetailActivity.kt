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
import com.example.campusrunner.data.model.entity.AuditStatus
import com.example.campusrunner.data.model.entity.MediaType
import com.example.campusrunner.data.model.entity.NetMediaModel
import com.example.campusrunner.databinding.ActivityOrderDetailBinding
import com.example.campusrunner.databinding.ItemPictureBinding
import com.example.campusrunner.ui.dialog.ConfirmDialog
import com.example.campusrunner.ui.dialog.GeneralDialog
import com.example.campusrunner.util.singleClick
import com.example.campusrunner.viewmodel.activity.OrderDetailViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class OrderDetailActivity : BaseActivity<ActivityOrderDetailBinding, OrderDetailViewModel>() {

    override fun initData() {
        mViewModel.isReviewBtnVisible = intent.getBooleanExtra("review", false)
        val id = intent.getLongExtra("id", -1L)
        mViewModel.getOrderById(id)
    }

    override fun initView() {
        if (mViewModel.isReviewBtnVisible) {
            mBinding.btnPass.visibility = View.VISIBLE
            mBinding.btnReject.visibility = View.VISIBLE
            mBinding.osvStatus.visibility = View.GONE
            mBinding.llExecutorId.visibility = View.GONE
        } else {
            mBinding.btnPass.visibility = View.GONE
            mBinding.btnReject.visibility = View.GONE
        }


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

                    Glide.with(this@OrderDetailActivity).load(model.url).into(binding.ivCover)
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

        mBinding.btnCancel.singleClick {
            mViewModel.cancel()
        }

        mBinding.btnReturn.singleClick {
            finish()
        }
    }

    override fun initObserver() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                mViewModel.order.collectLatest {
                    if (it != null) {
                        mBinding.tvContent.text = it.content
                        mBinding.tvPrice.text = it.price.toString()
                        mBinding.rvMedia.models = mViewModel.mediaUrl
                        mBinding.tvOrderId.text = it.id.toString()
                        mBinding.tvPublisherId.text = it.publisherId.toString()
                        if (!mViewModel.isReviewBtnVisible) {
                            if (it.executorId != null) {
                                mBinding.tvExecutorId.visibility = View.VISIBLE
                                mBinding.tvExecutorId.text = it.executorId.toString()
                            }
                            mBinding.osvStatus.visibility = View.VISIBLE
                            mBinding.osvStatus.setSteps(mViewModel.step)
                            when (it.status) {
                                0, 1, 2, 3, 4 -> {
                                    mBinding.btnCancel.visibility = View.VISIBLE
                                }
                                else -> {
                                    mBinding.clBottomBar.visibility = View.GONE
                                }
                            }
                        }
                    }
                }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                mViewModel.auditEvent.collectLatest {
                    when (it.isAuditSuccess) {
                        AuditStatus.TRUE, AuditStatus.FALSE -> {
                            ConfirmDialog(
                                context = this@OrderDetailActivity,
                                title = it.message,
                                onConfirm = {
                                    val intent = Intent()
                                    intent.putExtra("id", mViewModel.order.value?.id ?: -1L)
                                    setResult(RESULT_OK, intent)
                                    finish()
                                }
                            ).show()
                        }

                        AuditStatus.ERROR -> {
                            GeneralDialog(
                                context = this@OrderDetailActivity,
                                title = "${it.message}，是否重试",
                                onConfirm = {
                                    mViewModel.onRetry()
                                }
                            )
                        }
                    }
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