package com.example.khata.ui.sell

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.PopupMenu
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.khata.R
import com.example.khata.domain.model.Sale
import com.example.khata.util.DateFormatUtils
import com.example.khata.util.MoneyFormat
import com.google.android.material.card.MaterialCardView

class SaleAdapter(
    private val listener: Listener
) : ListAdapter<Sale, SaleAdapter.SaleViewHolder>(DiffCallback) {

    interface Listener {
        fun onEdit(sale: Sale)
        fun onMarkDone(sale: Sale)
        fun onDelete(sale: Sale)
        fun onViewDetails(sale: Sale)
        fun onItemClick(sale: Sale)
    }

    init {
        setHasStableIds(true)
    }

    override fun getItemId(position: Int): Long = getItem(position).id

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SaleViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_sale, parent, false)
        return SaleViewHolder(view)
    }

    override fun onBindViewHolder(holder: SaleViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class SaleViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val card: MaterialCardView = itemView.findViewById(R.id.card_sale)
        private val accent: View = itemView.findViewById(R.id.status_accent)
        private val customerName: TextView = itemView.findViewById(R.id.tv_customer_name)
        private val saleDate: TextView = itemView.findViewById(R.id.tv_sale_date)
        private val paymentStatus: TextView = itemView.findViewById(R.id.tv_payment_status)
        private val sellingPrice: TextView = itemView.findViewById(R.id.tv_selling_price)
        private val receivedAmount: TextView = itemView.findViewById(R.id.tv_received_amount)
        private val remainingAmount: TextView = itemView.findViewById(R.id.tv_remaining_amount)
        private val profitAmount: TextView = itemView.findViewById(R.id.tv_profit_amount)
        private val menuButton: ImageButton = itemView.findViewById(R.id.btn_sale_menu)

        fun bind(sale: Sale) {
            val context = itemView.context
            customerName.text = sale.customerName
            saleDate.text = DateFormatUtils.format(sale.createdAt)
            sellingPrice.text = MoneyFormat.rs(sale.sellingPrice)
            receivedAmount.text = MoneyFormat.rs(sale.receivedAmount)
            remainingAmount.text = MoneyFormat.rs(sale.remainingAmount)
            profitAmount.text = MoneyFormat.rs(sale.profit)

            if (sale.isClear) {
                customerName.paintFlags = customerName.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            } else {
                customerName.paintFlags = customerName.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            }

            if (sale.isPending) {
                accent.setBackgroundColor(ContextCompat.getColor(context, R.color.warning))
                paymentStatus.text = context.getString(R.string.status_pending)
                paymentStatus.setBackgroundResource(R.drawable.bg_status_pending)
                paymentStatus.setTextColor(ContextCompat.getColor(context, R.color.warning))
                remainingAmount.setTextColor(ContextCompat.getColor(context, R.color.warning))
                card.strokeColor = ContextCompat.getColor(context, R.color.warning_container)
            } else {
                accent.setBackgroundColor(ContextCompat.getColor(context, R.color.success))
                paymentStatus.text = context.getString(R.string.status_clear)
                paymentStatus.setBackgroundResource(R.drawable.bg_status_clear)
                paymentStatus.setTextColor(ContextCompat.getColor(context, R.color.success))
                remainingAmount.setTextColor(ContextCompat.getColor(context, R.color.success))
                card.strokeColor = ContextCompat.getColor(context, R.color.success_container)
            }

            itemView.setOnClickListener { listener.onItemClick(sale) }
            menuButton.setOnClickListener { showMenu(sale) }
        }

        private fun showMenu(sale: Sale) {
            val popup = PopupMenu(itemView.context, menuButton)
            popup.menuInflater.inflate(R.menu.menu_sale_item, popup.menu)
            popup.menu.findItem(R.id.action_mark_done).isVisible = sale.isPending
            popup.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.action_edit -> listener.onEdit(sale)
                    R.id.action_mark_done -> listener.onMarkDone(sale)
                    R.id.action_delete -> listener.onDelete(sale)
                    R.id.action_view_details -> listener.onViewDetails(sale)
                    else -> return@setOnMenuItemClickListener false
                }
                true
            }
            popup.show()
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<Sale>() {
        override fun areItemsTheSame(oldItem: Sale, newItem: Sale): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Sale, newItem: Sale): Boolean = oldItem == newItem
    }
}
