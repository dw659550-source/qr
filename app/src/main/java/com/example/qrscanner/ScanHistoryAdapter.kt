package com.example.qrscanner

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.qrscanner.database.ScanRecord
import com.example.qrscanner.databinding.ItemScanRecordBinding
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ScanHistoryAdapter(private val onClick: (ScanRecord) -> Unit) :
    ListAdapter<ScanRecord, ScanHistoryAdapter.ViewHolder>(DIFF_CALLBACK) {

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<ScanRecord>() {
            override fun areItemsTheSame(oldItem: ScanRecord, newItem: ScanRecord) =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: ScanRecord, newItem: ScanRecord) =
                oldItem == newItem
        }
    }

    class ViewHolder(val binding: ItemScanRecordBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemScanRecordBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val record = getItem(position)

        holder.binding.tvText.text = record.text
        holder.binding.tvDate.text = formatDate(record.timestamp)

        val file = File(record.imagePath)
        if (file.exists()) {
            Glide.with(holder.itemView.context)
                .load(file)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(holder.binding.imgQrCode)
        }

        holder.itemView.setOnClickListener { onClick(record) }
    }

    private fun formatDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
}
