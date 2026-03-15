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
import com.example.campusrunner.databinding.ActivityAcceptOrderDetailBinding
import com.example.campusrunner.databinding.ItemPictureViewBinding
import com.example.campusrunner.ui.dialog.ConfirmDialog
import com.example.campusrunner.ui.dialog.GeneralDialog
import com.example.campusrunner.util.singleClick
import com.example.campusrunner.util.toFullUrl
import com.example.campusrunner.util.toast
import com.example.campusrunner.viewmodel.activity.AcceptOrderDetailViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class AcceptOrderDetailActivity :
    BaseActivity<ActivityAcceptOrderDetailBinding, AcceptOrderDetailViewModel>() {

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

                    Glide.with(this@AcceptOrderDetailActivity).load(model.url).into(binding.ivCover)
                }

                R.id.cv_cover.onClick {
                    previewMedia(modelPosition)
                }
            }

        mBinding.btnComplete.singleClick {
            mViewModel.complete()
        }

        mBinding.btnChat.singleClick {
            val name = mViewModel.order.value?.publisherNickname
            val id = mViewModel.order.value?.publisherId
            if (name != null && id != null) {
                val intent = Intent(this@AcceptOrderDetailActivity, ChatActivity::class.java)
                intent.putExtra("id", id)
                intent.putExtra("name", name)
                startActivity(intent)
            }
        }

        mBinding.btnReturn.singleClick {
            finish()
        }

        mBinding.btnPublisher.singleClick {
            val id = mViewModel.order.value?.publisherId ?: -1L
            if (id == -1L) {
                toast("用户编号错误")
                return@singleClick
            }

            val intent = Intent(this@AcceptOrderDetailActivity, OtherUserInfoActivity::class.java)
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
                        mBinding.tvNickname.text = it.publisherNickname
                        Glide.with(this@AcceptOrderDetailActivity)
                            .load(it.publisherAvatar.toFullUrl())
                            .circleCrop()
                            .into(mBinding.ivAvatar)
                        when (it.status) {
                            2 -> {
                                mBinding.btnComplete.visibility = View.VISIBLE
                            }

                            else -> {
                                mBinding.btnComplete.visibility = View.GONE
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
                mViewModel.completeEvent.collectLatest {
                    if (it) {
                        mViewModel.getOrderById()
                        mBinding.btnComplete.visibility = View.GONE
                        val intent = Intent()
                        intent.putExtra("id", mViewModel.id)
                        setResult(RESULT_OK, intent)
                        ConfirmDialog(
                            context = this@AcceptOrderDetailActivity,
                            title = "订单已完成，请联系发布者确认"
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