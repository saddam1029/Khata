package com.example.khata.ui.history

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.khata.R
import com.example.khata.domain.model.HistoryEntry
import com.example.khata.domain.model.HistoryType
import com.example.khata.util.DateFormatUtils
import com.example.khata.util.MoneyFormat

class HistoryAdapter(
    private val onClick: (HistoryEntry) -> Unit
) : ListAdapter<HistoryEntry, HistoryAdapter.HistoryViewHolder>(DiffCallback) {

    init {
        setHasStableIds(true)
    }

    override fun getItemId(position: Int): Long = getItem(position).id.hashCode().toLong()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_history, parent, false)
        return HistoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class HistoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val iconContainer: FrameLayout = itemView.findViewById(R.id.type_icon_container)
        private val icon: ImageView = itemView.findViewById(R.id.iv_history_type)
        private val type: TextView = itemView.findViewById(R.id.tv_history_type)
        private val title: TextView = itemView.findViewById(R.id.tv_history_title)
        private val amount: TextView = itemView.findViewById(R.id.tv_history_amount)
        private val date: TextView = itemView.findViewById(R.id.tv_history_date)
        private val status: TextView = itemView.findViewById(R.id.tv_history_status)

        fun bind(entry: HistoryEntry) {
            val context = itemView.context
            title.text = entry.title
            amount.text = MoneyFormat.rs(entry.amount)
            date.text = DateFormatUtils.format(entry.dateMillis)
            status.text = entry.statusLabel

            if (entry.type == HistoryType.SALE) {
                type.text = context.getString(R.string.type_sale)
                icon.setImageResource(R.drawable.ic_sell)
                iconContainer.setBackgroundResource(R.drawable.bg_chip_sales)
                if (entry.statusLabel.equals("Pending", ignoreCase = true)) {
                    status.setBackgroundResource(R.drawable.bg_status_pending)
                    status.setTextColor(ContextCompat.getColor(context, R.color.warning))
                } else {
                    status.setBackgroundResource(R.drawable.bg_status_clear)
                    status.setTextColor(ContextCompat.getColor(context, R.color.success))
                }
            } else {
                type.text = context.getString(R.string.type_purchase)
                icon.setImageResource(R.drawable.ic_buy)
                iconContainer.setBackgroundResource(R.drawable.bg_chip_purchases)
                status.setBackgroundResource(R.drawable.bg_status_neutral)
                status.setTextColor(ContextCompat.getColor(context, R.color.primary))
            }

            itemView.setOnClickListener { onClick(entry) }
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<HistoryEntry>() {
        override fun areItemsTheSame(oldItem: HistoryEntry, newItem: HistoryEntry): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: HistoryEntry, newItem: HistoryEntry): Boolean =
            oldItem == newItem
    }
}
