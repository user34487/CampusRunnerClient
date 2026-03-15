package com.example.campusrunner.ui.fragment

import android.content.Intent
import com.example.campusrunner.base.BaseFragment
import com.example.campusrunner.databinding.FragmentPostBinding
import com.example.campusrunner.ui.activity.PostActivity
import com.example.campusrunner.util.singleClick
import com.example.campusrunner.viewmodel.fragment.PostViewModel

class PostFragment : BaseFragment<FragmentPostBinding, PostViewModel>() {

    override fun initView() {
        mBinding.btnHomePost.singleClick {
            val intent  = Intent(requireContext(), PostActivity::class.java)
            intent.putExtra("type","order")
            startActivity(intent)
        }

        mBinding.btnForumPost.singleClick {
            val intent  = Intent(requireContext(), PostActivity::class.java)
            intent.putExtra("type","post")
            startActivity(intent)
        }
    }
}