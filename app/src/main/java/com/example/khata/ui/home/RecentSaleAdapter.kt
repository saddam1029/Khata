package com.example.khata.ui.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.khata.R
import com.example.khata.domain.model.Sale
import com.example.khata.util.DateFormatUtils
import com.example.khata.util.MoneyFormat

class RecentSaleAdapter : ListAdapter<Sale, RecentSaleAdapter.ViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_recent_sale, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val customer: TextView = itemView.findViewById(R.id.tv_customer_name)
        private val date: TextView = itemView.findViewById(R.id.tv_sale_date)
        private val amount: TextView = itemView.findViewById(R.id.tv_sale_amount)
        private val status: TextView = itemView.findViewById(R.id.tv_payment_status)

        fun bind(sale: Sale) {
            val context = itemView.context
            customer.text = sale.customerName
            date.text = DateFormatUtils.format(sale.createdAt)
            amount.text = MoneyFormat.rs(sale.sellingPrice)
            if (sale.isPending) {
                status.text = context.getString(R.string.status_pending)
                status.setBackgroundResource(R.drawable.bg_status_pending)
                status.setTextColor(ContextCompat.getColor(context, R.color.warning))
            } else {
                status.text = context.getString(R.string.status_clear)
                status.setBackgroundResource(R.drawable.bg_status_clear)
                status.setTextColor(ContextCompat.getColor(context, R.color.success))
            }
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<Sale>() {
        override fun areItemsTheSame(oldItem: Sale, newItem: Sale): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Sale, newItem: Sale): Boolean = oldItem == newItem
    }
}
