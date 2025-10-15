package com.example.smsapp

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

class ViewPagerAdapter(
    fragmentActivity: FragmentActivity,
    private val simInfoList: List<SimInfo>
) : FragmentStateAdapter(fragmentActivity) {

    override fun getItemCount(): Int = simInfoList.size

    override fun createFragment(position: Int): Fragment {
        val simInfo = simInfoList[position]
        return SmsFragment.newInstance(simInfo.name, simInfo.subscriptionId)
    }
}