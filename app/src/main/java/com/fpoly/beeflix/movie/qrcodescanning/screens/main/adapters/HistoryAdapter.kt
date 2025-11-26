package com.fpoly.beeflix.movie.qrcodescanning.screens.main.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.fpoly.beeflix.movie.qrcodescanning.data.local.entity.QrHistoryEntity
import com.fpoly.beeflix.movie.qrcodescanning.databinding.ItemHistoryBinding
import java.text.SimpleDateFormat
import java.util.*

class HistoryAdapter(
    private val onClick: (QrHistoryEntity) -> Unit = {}
) : ListAdapter<QrHistoryEntity, HistoryAdapter.VH>(DIFF) {

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<QrHistoryEntity>() {
            override fun areItemsTheSame(old: QrHistoryEntity, new: QrHistoryEntity): Boolean {
                return old.id == new.id
            }

            override fun areContentsTheSame(old: QrHistoryEntity, new: QrHistoryEntity): Boolean {
                return old == new
            }
        }
    }

    inner class VH(private val binding: ItemHistoryBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: QrHistoryEntity) = with(binding) {
            tvType.text = item.type
            tvContent.text = item.content
            tvTime.text = formatTime(item.createdAt)

            root.setOnClickListener { onClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val inflater = LayoutInflater.from(parent.context)
        return VH(ItemHistoryBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(getItem(position))
    }

    private fun formatTime(value: Long): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        return sdf.format(Date(value))
    }
}
