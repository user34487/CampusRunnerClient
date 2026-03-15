package com.example.campusrunner.ui.adapter

import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.campusrunner.ui.fragment.OtherOrderGrabListFragment
import com.example.campusrunner.ui.fragment.OtherOrderPostListFragment
import com.example.campusrunner.ui.fragment.OtherPostListFragment

class OtherPostListAdapter(
    activity: FragmentActivity,
    private var id: Long
) : FragmentStateAdapter(activity) {

    private val fragments = lazy {
        listOf(
            OtherOrderPostListFragment.newInstance(id),
            OtherOrderGrabListFragment.newInstance(id),
            OtherPostListFragment.newInstance(id)
        )
    }

    override fun createFragment(position: Int) = fragments.value[position]

    override fun getItemCount() = fragments.value.size

}