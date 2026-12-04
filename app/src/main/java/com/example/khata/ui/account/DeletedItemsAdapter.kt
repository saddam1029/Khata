package com.example.khata.ui.account

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.khata.R
import com.example.khata.domain.model.DeletedItem
import com.example.khata.domain.model.DeletedRecordType
import com.example.khata.util.DateFormatUtils
import com.example.khata.util.MoneyFormat

class DeletedItemsAdapter(
    private val onClick: (DeletedItem) -> Unit
) : ListAdapter<DeletedItem, DeletedItemsAdapter.VH>(Diff) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_deleted, parent, false)
        return VH(view, onClick)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(getItem(position))
    }

    class VH(
        itemView: View,
        private val onClick: (DeletedItem) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {
        private val tvType: TextView = itemView.findViewById(R.id.tv_deleted_type)
        private val tvTitle: TextView = itemView.findViewById(R.id.tv_deleted_title)
        private val tvAmount: TextView = itemView.findViewById(R.id.tv_deleted_amount)
        private val tvDate: TextView = itemView.findViewById(R.id.tv_deleted_date)
        private val tvDays: TextView = itemView.findViewById(R.id.tv_deleted_days)

        fun bind(item: DeletedItem) {
            val ctx = itemView.context
            tvType.text = when (item.type) {
                DeletedRecordType.SALE -> ctx.getString(R.string.type_sale)
                DeletedRecordType.PURCHASE -> ctx.getString(R.string.type_purchase)
            }
            tvTitle.text = item.title
            tvAmount.text = MoneyFormat.rs(item.amount)
            tvDate.text = ctx.getString(R.string.deleted_on, DateFormatUtils.format(item.deletedAt))
            tvDays.text = ctx.getString(R.string.days_remaining, item.remainingDays())
            itemView.setOnClickListener { onClick(item) }
        }
    }

    private object Diff : DiffUtil.ItemCallback<DeletedItem>() {
        override fun areItemsTheSame(oldItem: DeletedItem, newItem: DeletedItem): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: DeletedItem, newItem: DeletedItem): Boolean =
            oldItem == newItem
    }
}
