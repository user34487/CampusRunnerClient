package com.example.campusrunner.ui.activity

import android.app.ComponentCaller
import android.content.Intent
import android.util.Log
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.bumptech.glide.Glide
import com.example.campusrunner.base.BaseActivity
import com.example.campusrunner.databinding.ActivityOtherUserInfoBinding
import com.example.campusrunner.ui.adapter.OtherPostListAdapter
import com.example.campusrunner.util.singleClick
import com.example.campusrunner.util.toFullUrl
import com.example.campusrunner.util.toast
import com.example.campusrunner.viewmodel.activity.OtherUserInfoViewModel
import com.google.android.material.tabs.TabLayoutMediator
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class OtherUserInfoActivity : BaseActivity<ActivityOtherUserInfoBinding, OtherUserInfoViewModel>() {

    private val titles = listOf("发单", "接单", "帖子")

    override fun initData() {
        val id = intent.getLongExtra("id", -1L)
        if (id == -1L) {
            toast("用户编号错误")
            finish()
        }

        mViewModel.id = id
        mViewModel.getOtherUserInfo()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)

        val newId = intent.getLongExtra("id", -1L)
        if (newId != -1L && newId != mViewModel.id) {

            mViewModel.id = newId
            mViewModel.getOtherUserInfo()

            mBinding.vpContent.adapter = OtherPostListAdapter(this, newId)
        }
    }

    override fun initView() {
        mBinding.vpContent.adapter = OtherPostListAdapter(this, mViewModel.id)
        mBinding.vpContent.offscreenPageLimit = 2

        TabLayoutMediator(mBinding.tabLayout, mBinding.vpContent) { tab, position ->
            tab.text = titles[position]
        }.attach()

        mBinding.btnChat.singleClick {
            val name = mViewModel.userInfo.value?.nickname
            if (name != null && mViewModel.id != -1L) {
                val intent = Intent(this@OtherUserInfoActivity, ChatActivity::class.java)
                intent.putExtra("id", mViewModel.id)
                intent.putExtra("name", name)
                startActivity(intent)
            }
        }

        mBinding.btnReturn.singleClick {
            finish()
        }
    }

    override fun initObserver() {
        super.initObserver()

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                mViewModel.userInfo.collectLatest {
                    if (it != null) {
                        Glide.with(this@OtherUserInfoActivity).load(it.avatar.toFullUrl())
                            .circleCrop().into(mBinding.ivAvatar)
                        mBinding.tvNickname.text = it.nickname
                    }
                }
            }
        }
    }
}