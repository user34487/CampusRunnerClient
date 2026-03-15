package com.example.campusrunner.ui.adapter

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.campusrunner.ui.fragment.ReviewOrderFragment
import com.example.campusrunner.ui.fragment.ReviewPostFragment

class ReviewAdapter(
    fragment: Fragment
) : FragmentStateAdapter(fragment) {
    private val fragments = listOf(
        ReviewOrderFragment(),
        ReviewPostFragment()
    )

    override fun getItemCount(): Int = fragments.size

    override fun createFragment(position: Int): Fragment = fragments[position]
}