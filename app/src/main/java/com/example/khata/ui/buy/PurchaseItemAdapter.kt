package com.example.khata.ui.buy

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.khata.R
import com.example.khata.domain.model.PurchaseItem
import com.example.khata.util.MoneyFormat

class PurchaseItemAdapter(
    private val onEdit: (PurchaseItem) -> Unit,
    private val onRemove: (PurchaseItem) -> Unit
) : ListAdapter<PurchaseItem, PurchaseItemAdapter.LineViewHolder>(DiffCallback) {

    init {
        setHasStableIds(true)
    }

    override fun getItemId(position: Int): Long = getItem(position).id

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LineViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_purchase_line, parent, false)
        return LineViewHolder(view)
    }

    override fun onBindViewHolder(holder: LineViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class LineViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val name: TextView = itemView.findViewById(R.id.tv_line_name)
        private val meta: TextView = itemView.findViewById(R.id.tv_line_meta)
        private val editButton: ImageButton = itemView.findViewById(R.id.btn_edit_line)
        private val removeButton: ImageButton = itemView.findViewById(R.id.btn_remove_line)

        fun bind(item: PurchaseItem) {
            name.text = item.name
            meta.text = "${item.quantity} pieces • ${MoneyFormat.rs(item.totalPrice)}"
            editButton.setOnClickListener { onEdit(item) }
            removeButton.setOnClickListener { onRemove(item) }
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<PurchaseItem>() {
        override fun areItemsTheSame(oldItem: PurchaseItem, newItem: PurchaseItem): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: PurchaseItem, newItem: PurchaseItem): Boolean =
            oldItem == newItem
    }
}
