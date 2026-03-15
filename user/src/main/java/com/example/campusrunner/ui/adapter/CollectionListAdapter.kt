package com.example.campusrunner.ui.adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.campusrunner.ui.fragment.OrderCollectionListFragment
import com.example.campusrunner.ui.fragment.PostCollectionListFragment

class CollectionListAdapter(
    activity: FragmentActivity
) : FragmentStateAdapter(activity) {

    val fragments = listOf(
        OrderCollectionListFragment(),
        PostCollectionListFragment()
    )

    override fun getItemCount(): Int = fragments.size

    override fun createFragment(position: Int): Fragment = fragments[position]

}