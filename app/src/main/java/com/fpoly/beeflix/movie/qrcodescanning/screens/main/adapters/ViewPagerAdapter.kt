package com.fpoly.beeflix.movie.qrcodescanning.screens.main.adapters

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.fpoly.beeflix.movie.qrcodescanning.screens.main.fragments.GenerateFragment
import com.fpoly.beeflix.movie.qrcodescanning.screens.main.fragments.HistoryFragment
import com.fpoly.beeflix.movie.qrcodescanning.screens.main.fragments.ScanFragment

class ViewPagerAdapter (fa: FragmentActivity) : FragmentStateAdapter(fa) {
    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> ScanFragment()
            1 -> GenerateFragment()
            2 -> HistoryFragment()
            else ->ScanFragment()
        }
    }

    override fun getItemCount(): Int {
        return 3
    }

}