package vn.edu.vlsc.kiemtra_dinhky

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import vn.edu.vlsc.kiemtra_dinhky.databinding.ItemTextLineBinding

class TextLineAdapter : ListAdapter<String, TextLineAdapter.LineViewHolder>(DiffCallback) {

    class LineViewHolder(private val binding: ItemTextLineBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(line: String) {
            binding.tvLine.text = line
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LineViewHolder {
        val binding = ItemTextLineBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return LineViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LineViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object DiffCallback : DiffUtil.ItemCallback<String>() {
        override fun areItemsTheSame(oldItem: String, newItem: String): Boolean = oldItem == newItem
        override fun areContentsTheSame(oldItem: String, newItem: String): Boolean = oldItem == newItem
    }
}
