package com.fpoly.beeflix.movie.qrcodescanning.screens.main.fragments

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.fpoly.beeflix.movie.qrcodescanning.R
import com.fpoly.beeflix.movie.qrcodescanning.base.BaseFragment
import com.fpoly.beeflix.movie.qrcodescanning.databinding.FragmentHistoryBinding
import com.fpoly.beeflix.movie.qrcodescanning.screens.main.adapters.HistoryAdapter
import com.fpoly.beeflix.movie.qrcodescanning.screens.main.viewmodel.QrHistoryViewModel

class HistoryFragment : BaseFragment<FragmentHistoryBinding>() {

    private val viewModel: QrHistoryViewModel by viewModels()
    private lateinit var adapter: HistoryAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        initData()
    }

    private fun initView() {
        setupRecyclerView()
        setupSwipeDelete()
        setupClearAll()
    }

    private fun setupRecyclerView() {
        adapter = HistoryAdapter { item ->
            val clipboard = requireContext()
                .getSystemService(android.content.Context.CLIPBOARD_SERVICE)
                    as android.content.ClipboardManager

            val clip = android.content.ClipData.newPlainText("QR Content", item.content)
            clipboard.setPrimaryClip(clip)

            android.widget.Toast.makeText(
                requireContext(),
                "Đã copy nội dung QR",
                android.widget.Toast.LENGTH_SHORT
            ).show()
        }

        binding.rvHistory.layoutManager = LinearLayoutManager(requireContext())
        binding.rvHistory.adapter = adapter
    }

    private fun setupClearAll() {
        binding.btnClearAll.setOnClickListener {
            viewModel.clearAll()
        }
    }

    private fun setupSwipeDelete() {
        val callback = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            override fun onMove(
                rv: RecyclerView,
                vh: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ) = false

            override fun onSwiped(vh: RecyclerView.ViewHolder, dir: Int) {
                val item = adapter.currentList[vh.adapterPosition]
                viewModel.delete(item)
            }
        }

        ItemTouchHelper(callback).attachToRecyclerView(binding.rvHistory)
    }

    private fun initData() {
        viewModel.historyList.observe(viewLifecycleOwner) { list ->
            adapter.submitList(list)
        }
    }

}
