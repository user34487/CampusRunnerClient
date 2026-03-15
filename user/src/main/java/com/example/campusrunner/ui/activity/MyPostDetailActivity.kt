package com.example.campusrunner.ui.activity

import android.content.Intent
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.bumptech.glide.Glide
import com.drake.brv.utils.bindingAdapter
import com.drake.brv.utils.divider
import com.drake.brv.utils.grid
import com.drake.brv.utils.linear
import com.drake.brv.utils.models
import com.drake.brv.utils.setup
import com.example.campusrunner.R
import com.example.campusrunner.base.BaseActivity
import com.example.campusrunner.data.model.entity.MediaType
import com.example.campusrunner.data.model.entity.NetMediaModel
import com.example.campusrunner.data.model.response.CommentResponse
import com.example.campusrunner.databinding.ActivityMyPostDetailBinding
import com.example.campusrunner.databinding.ItemCommentBinding
import com.example.campusrunner.databinding.ItemPictureViewBinding
import com.example.campusrunner.databinding.LayoutCommentBinding
import com.example.campusrunner.ui.dialog.PostCommentDialog
import com.example.campusrunner.util.singleClick
import com.example.campusrunner.util.toFullUrl
import com.example.campusrunner.util.toast
import com.example.campusrunner.viewmodel.activity.MyPostDetailViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.math.abs

class MyPostDetailActivity : BaseActivity<ActivityMyPostDetailBinding, MyPostDetailViewModel>() {

    private var commentBarHeight = 0

    override fun initData() {
        mViewModel.id = intent.getLongExtra("id", -1)
        mViewModel.getPostById()
    }

    override fun initView() {
        mBinding.clCommentBar.post {
            commentBarHeight = mBinding.clCommentBar.height
            updateHeaderMargin(-commentBarHeight)
        }

        mBinding.appBar.addOnOffsetChangedListener { appBarLayout, verticalOffset ->
            if (commentBarHeight == 0) return@addOnOffsetChangedListener

            val totalRange = appBarLayout.totalScrollRange
            val currentScroll = abs(verticalOffset)

            val remaining = totalRange - currentScroll

            if (remaining <= commentBarHeight * 2) {
                updateHeaderMargin(-remaining / 2)
            } else {
                updateHeaderMargin(-commentBarHeight)
            }
        }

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

                    Glide.with(this@MyPostDetailActivity).load(model.url).into(binding.ivCover)
                }

                R.id.cv_cover.onClick {
                    previewMedia(modelPosition)
                }
            }

        mBinding.rvComments.linear()
            .divider {
                setDrawable(R.drawable.shape_width0_0_corner0_ffeeeeee_size_height1)
            }
            .setup {
                addType<CommentResponse>(R.layout.item_comment)
                addType<Int>(R.layout.layout_comment)

                onBind {
                    val model = getModel<Any>()

                    if (model is CommentResponse) {
                        val binding = getBinding<ItemCommentBinding>()
                        binding.run {
                            if (modelCount == 1) {
                                llRoot.setBackgroundResource(R.drawable.shape_width0_0_corner16_ffffffff)
                            } else {
                                when (modelPosition) {
                                    0 -> {
                                        llRoot.setBackgroundResource(R.drawable.shape_width0_0_top_corner16_ffffffff)
                                    }

                                    modelCount - 1 -> {
                                        llRoot.setBackgroundResource(R.drawable.shape_width0_0_bottom_corner16_ffffffff)
                                    }

                                    else -> {
                                        llRoot.setBackgroundResource(R.drawable.shape_width0_0_corner0_ffffffff)
                                    }
                                }
                            }

                            Glide.with(this@MyPostDetailActivity).load(model.userAvatar.toFullUrl())
                                .circleCrop().into(ivAvatar)

                            tvNickname.text = model.userNickname
                            tvComment.text = model.content
                            tvTime.text = model.createTime
                            if (model.isMe == true) {
                                tvTag.visibility = View.VISIBLE
                            } else {
                                tvTag.visibility = View.GONE
                            }
                        }
                    } else if (model is Int) {
                        val binding = getBinding<LayoutCommentBinding>()
                        when (model) {
                            0 -> {
                                binding.tvComment.text = "审核中，暂时无法评论"
                            }

                            -1 -> {
                                binding.tvComment.text = "审核不通过，无法评论"
                            }

                            1 -> {
                                binding.tvComment.text = "还没有评论，快发布你的评论吧"
                            }

                            -2 -> {
                                binding.tvComment.text = "帖子已下架，点赞、收藏、评论记录均已删除，仅保留下架前相关数据量"
                            }
                        }
                    }
                }

                R.id.btn_delete.onClick {
                    val model = getModel<CommentResponse>()

                    mViewModel.deleteCommentById(model.id)
                }

                onClick(R.id.iv_avatar, R.id.tv_nickname) {
                    val model = getModel<CommentResponse>()

                    if (model.isMe == false) {
                        val intent = Intent(this@MyPostDetailActivity, OtherUserInfoActivity::class.java)
                        val id = model.userId
                        if (id == -1L) {
                            toast("用户编号错误")
                            return@onClick
                        }
                        intent.putExtra("id", id)
                        startActivity(intent)
                    }
                }
            }

        mBinding.prlComments.onLoadMore {
            mViewModel.getComment(mViewModel.current + 1)
        }

        mBinding.srlContent.setOnRefreshListener {
            mViewModel.getPostById()
        }

        mBinding.btnReturn.singleClick {
            finish()
        }

        mBinding.btnComment.singleClick {
            PostCommentDialog(
                this@MyPostDetailActivity,
                {
                    mViewModel.createComment(it)
                }
            ).show()
        }

        mBinding.btnDelete.singleClick {
            mViewModel.deletePostById()
        }

    }

    override fun initObserver() {
        super.initObserver()

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                mViewModel.post.collectLatest {
                    if (it != null) {
                        mBinding.run {
                            if (mViewModel.mediaUrl.isNotEmpty()) {
                                rvMedia.models = mViewModel.mediaUrl
                            } else {
                                rvMedia.visibility = View.GONE
                            }

                            when (it.status) {
                                0 -> {
                                    btnDelete.visibility = View.VISIBLE
                                    btnComment.visibility = View.GONE
                                }

                                1 -> {
                                    btnDelete.visibility = View.VISIBLE
                                    btnComment.visibility = View.VISIBLE
                                }

                                else -> {
                                    btnDelete.visibility = View.GONE
                                    btnComment.visibility = View.GONE
                                }
                            }

                            osvStatus.setSteps(mViewModel.step)

                            tvContent.text = it.content
                            tvComment.text = "全部评论(${it.commentCount})"
                            tvView.text = it.viewCount.toString()
                            tvLike.text = it.likeCount.toString()
                            tvCollect.text = it.collectCount.toString()
                        }
                    }
                }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                mViewModel.records.collectLatest {
                    mBinding.rvComments.models = it
                }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                mViewModel.loadEvent.collectLatest {
                    mBinding.rvComments.bindingAdapter.clearHeader()
                    if (mViewModel.records.value.isEmpty() || mViewModel.total == 0) {
                        mBinding.rvComments.bindingAdapter.addHeader(mViewModel.status)
                    } else if (mViewModel.total == 1) {
                        mBinding.prlComments.showContent(false)
                    } else {
                        if (mViewModel.current < mViewModel.total) {
                            mBinding.prlComments.showContent(true)
                        } else {
                            mBinding.prlComments.showContent(false)
                        }
                    }
                }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                mViewModel.refreshEvent.collectLatest {
                    mBinding.srlContent.finishRefresh(it)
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

    private fun updateHeaderMargin(margin: Int) {
        if (commentBarHeight == 0) return

        val safeMargin = margin.coerceIn(-commentBarHeight, 0)

        val params = mBinding.clCommentBar.layoutParams as? ConstraintLayout.LayoutParams

        if (params != null && params.topMargin != safeMargin) {
            params.topMargin = safeMargin
            mBinding.clCommentBar.layoutParams = params
        }
    }
}