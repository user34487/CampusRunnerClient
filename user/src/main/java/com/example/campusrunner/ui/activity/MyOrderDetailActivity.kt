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
import com.example.campusrunner.data.model.entity.RequestStatus
import com.example.campusrunner.databinding.ActivityMyOrderDetailBinding
import com.example.campusrunner.databinding.ItemPictureViewBinding
import com.example.campusrunner.ui.dialog.ConfirmDialog
import com.example.campusrunner.ui.dialog.GeneralDialog
import com.example.campusrunner.util.singleClick
import com.example.campusrunner.util.toFullUrl
import com.example.campusrunner.util.toast
import com.example.campusrunner.viewmodel.activity.MyOrderDetailViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MyOrderDetailActivity : BaseActivity<ActivityMyOrderDetailBinding, MyOrderDetailViewModel>() {
    override fun initData() {
        mViewModel.id = intent.getLongExtra("id", -1L)
        mViewModel.getOrderById()
    }

    override fun initView() {
        mBinding.rvMedia.grid(3)
            .setup {
                addType<NetMediaModel>(R.layout.item_picture_view)

                onBind {
                    val binding = getBinding<ItemPictureViewBinding>()
                    val model = getModel<NetMediaModel>()

                    if (model.type == MediaType.IMAGE) {
                        binding.ivPlay.visibility = View.GONE
                    } else if (model.type == MediaType.VIDEO) {
                        binding.ivPlay.visibility = View.VISIBLE
                    }

                    Glide.with(this@MyOrderDetailActivity).load(model.url).into(binding.ivCover)
                }

                R.id.cv_cover.onClick {
                    previewMedia(modelPosition)
                }
            }

        mBinding.btnCancel.singleClick {
            mViewModel.cancel()
        }

        mBinding.btnConfirm.singleClick {
            mViewModel.confirm()
        }

        mBinding.btnChat.singleClick {
            val name = mViewModel.order.value?.executorNickname
            val id = mViewModel.order.value?.executorId
            if (name != null && id != null) {
                val intent = Intent(this@MyOrderDetailActivity, ChatActivity::class.java)
                intent.putExtra("id", id)
                intent.putExtra("name", name)
                startActivity(intent)
            }
        }

        mBinding.btnReturn.singleClick {
            finish()
        }

        mBinding.ivAvatar.singleClick {
            val intent = Intent(this@MyOrderDetailActivity, OtherUserInfoActivity::class.java)
            val id = mViewModel.order.value?.executorId ?: -1L
            if (id == -1L) {
                toast("用户编号错误")
                return@singleClick
            }
            intent.putExtra("id", id)
            startActivity(intent)
        }

        mBinding.tvNickname.singleClick {
            val intent = Intent(this@MyOrderDetailActivity, OtherUserInfoActivity::class.java)
            val id = mViewModel.order.value?.executorId ?: -1L
            if (id == -1L) {
                toast("用户编号错误")
                return@singleClick
            }
            intent.putExtra("id", id)
            startActivity(intent)
        }
    }

    override fun initObserver() {
        super.initObserver()

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                mViewModel.order.collectLatest {
                    if (it != null) {
                        mBinding.tvContent.text = it.content
                        mBinding.tvPrice.text = it.price.toString()
                        if (it.executorId != null) {
                            mBinding.btnChat.visibility = View.VISIBLE
                            mBinding.ivAvatar.visibility = View.VISIBLE
                            mBinding.tvNickname.visibility = View.VISIBLE
                            mBinding.tvNickname.text = it.executorNickname + "  接单"
                            Glide.with(this@MyOrderDetailActivity)
                                .load(it.executorAvatar.toFullUrl())
                                .circleCrop()
                                .into(mBinding.ivAvatar)
                        } else {
                            mBinding.btnChat.visibility = View.GONE
                            mBinding.ivAvatar.visibility = View.GONE
                            mBinding.tvNickname.visibility = View.GONE
                        }
                        when (it.status) {
                            0, 1 -> {
                                mBinding.btnCancel.visibility = View.VISIBLE
                                mBinding.btnConfirm.visibility = View.GONE
                            }

                            3 -> {
                                mBinding.btnCancel.visibility = View.GONE
                                mBinding.btnConfirm.visibility = View.VISIBLE
                            }

                            else -> {
                                mBinding.btnCancel.visibility = View.GONE
                                mBinding.btnConfirm.visibility = View.GONE
                            }
                        }
                        mBinding.rvMedia.models = mViewModel.mediaUrl
                        mBinding.osvStatus.setSteps(mViewModel.step)
                    }
                }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                mViewModel.cancelEvent.collectLatest {
                    if (it) {
                        mViewModel.getOrderById()
                        val intent = Intent()
                        intent.putExtra("id", mViewModel.id)
                        setResult(RESULT_OK, intent)
                        mBinding.btnCancel.visibility = View.GONE
                        ConfirmDialog(
                            context = this@MyOrderDetailActivity,
                            title = "订单取消成功"
                        ).show()
                    }
                }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                mViewModel.confirmEvent.collectLatest {
                    if (it) {
                        mViewModel.getOrderById()
                        val intent = Intent()
                        intent.putExtra("id", mViewModel.id)
                        setResult(RESULT_OK, intent)
                        mBinding.btnConfirm.visibility = View.GONE
                        ConfirmDialog(
                            context = this@MyOrderDetailActivity,
                            title = "订单确认成功"
                        ).show()
                    }
                }
            }
        }
    }

    private fun previewMedia(position: Int) {
        DataHolder.previewList = mViewModel.mediaUrl
        val intent = Intent(this, MediaPreviewActivity::class.java)
        intent.putExtra("position", position)
        startActivity(intent)
    }
}