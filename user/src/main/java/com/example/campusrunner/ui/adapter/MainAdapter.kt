package com.example.campusrunner.ui.adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.campusrunner.ui.fragment.HomeFragment
import com.example.campusrunner.ui.fragment.MessageFragment
import com.example.campusrunner.ui.fragment.MineFragment
import com.example.campusrunner.ui.fragment.ForumFragment
import com.example.campusrunner.ui.fragment.PostFragment

class MainAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {

    private val fragments = listOf(
        HomeFragment(),
        ForumFragment(),
        PostFragment(),
        MessageFragment(),
        MineFragment()
    )

    override fun getItemCount(): Int = fragments.size

    override fun createFragment(position: Int): Fragment = fragments[position]
}