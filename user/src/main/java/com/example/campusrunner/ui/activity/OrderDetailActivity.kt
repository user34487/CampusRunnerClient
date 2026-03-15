package com.example.campusrunner.ui.activity

import android.content.Intent
import android.graphics.Color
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
import com.example.campusrunner.databinding.ActivityOrderDetailBinding
import com.example.campusrunner.databinding.ItemPictureViewBinding
import com.example.campusrunner.ui.dialog.ConfirmDialog
import com.example.campusrunner.ui.dialog.GeneralDialog
import com.example.campusrunner.util.singleClick
import com.example.campusrunner.util.toFullUrl
import com.example.campusrunner.util.toast
import com.example.campusrunner.viewmodel.activity.OrderDetailViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class OrderDetailActivity : BaseActivity<ActivityOrderDetailBinding, OrderDetailViewModel>() {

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

                    Glide.with(this@OrderDetailActivity).load(model.url).into(binding.ivCover)
                }

                R.id.cv_cover.onClick {
                    previewMedia(modelPosition)
                }
            }

        mBinding.btnAccept.singleClick {
            mViewModel.grab()
        }

        mBinding.btnChat.singleClick {
            val name = mViewModel.order.value?.publisherNickname
            val id = mViewModel.order.value?.publisherId
            if (name != null && id != null) {
                val intent = Intent(this@OrderDetailActivity, ChatActivity::class.java)
                intent.putExtra("id", id)
                intent.putExtra("name", name)
                startActivity(intent)
            }
        }

        mBinding.btnCollect.singleClick {
            mViewModel.collect()
        }

        mBinding.btnReturn.singleClick {
            finish()
        }

        mBinding.btnPublisher.singleClick {
            val intent = Intent(this@OrderDetailActivity, OtherUserInfoActivity::class.java)
            val id = mViewModel.order.value?.publisherId ?: -1L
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
                        mBinding.run {
                            tvContent.text = it.content
                            tvPrice.text = it.price.toString()
                            rvMedia.models = mViewModel.mediaUrl
                            Glide.with(this@OrderDetailActivity)
                                .load(it.publisherAvatar.toFullUrl()).circleCrop().into(ivAvatar)
                            tvNickname.text = it.publisherNickname
                            if (it.status == 1) {
                                btnAccept.visibility = View.VISIBLE
                            } else {
                                btnAccept.visibility = View.GONE
                            }
                        }
                    }
                }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                mViewModel.grabEvent.collectLatest {
                    mViewModel.isGrab = true
                    mBinding.btnAccept.visibility = View.GONE
                    if (it) {
                        ConfirmDialog(
                            context = this@OrderDetailActivity,
                            title = "接单成功，请尽快联系发布者"
                        ).show()
                    }
                }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                mViewModel.isCollected.collectLatest {
                    if (it) {
                        mBinding.ivCollect.setImageResource(R.drawable.ic_collected)
                        mBinding.tvCollect.setTextColor(Color.parseColor("#FF228AD6"))
                    } else {
                        mBinding.ivCollect.setImageResource(R.drawable.ic_collect)
                        mBinding.tvCollect.setTextColor(Color.parseColor("#FF8A8A8A"))
                    }
                }
            }
        }
    }

    override fun finish() {
        val intent = Intent()
        intent.putExtra("id", mViewModel.id)
        intent.putExtra("isGrab", mViewModel.isGrab)
        intent.putExtra("collect", mViewModel.isCollected.value)
        setResult(RESULT_OK, intent)
        super.finish()
    }

    private fun previewMedia(position: Int) {
        DataHolder.previewList = mViewModel.mediaUrl
        val intent = Intent(this, MediaPreviewActivity::class.java)
        intent.putExtra("position", position)
        startActivity(intent)
    }
}