package com.fpoly.beeflix.movie.qrcodescanning.screens.main

import android.os.Bundle
import androidx.viewpager2.widget.ViewPager2
import com.fpoly.beeflix.movie.qrcodescanning.R
import com.fpoly.beeflix.movie.qrcodescanning.base.BaseActivity
import com.fpoly.beeflix.movie.qrcodescanning.databinding.ActivityMainBinding
import com.fpoly.beeflix.movie.qrcodescanning.screens.main.adapters.ViewPagerAdapter
import androidx.core.view.get

class MainActivity : BaseActivity<ActivityMainBinding>() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupAdapter()
        initBottomNav()
    }



    private fun setupAdapter() {
        val pagerAdapter = ViewPagerAdapter(this)
        binding.viewPager.apply {
            adapter = pagerAdapter
            offscreenPageLimit = 1
            isUserInputEnabled = true
            binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    binding.bottomNav.menu[position].isChecked = true
                }
            })
        }
    }
    private fun initBottomNav() {
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.scanFragment -> binding.viewPager.currentItem = 0
                R.id.generateFragment -> binding.viewPager.currentItem = 1
                R.id.historyFragment -> binding.viewPager.currentItem = 2
            }
            true
        }
    }

}