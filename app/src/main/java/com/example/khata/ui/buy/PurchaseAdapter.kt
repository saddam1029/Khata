package com.example.khata.ui.buy

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.PopupMenu
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.khata.R
import com.example.khata.domain.model.Purchase
import com.example.khata.util.DateFormatUtils
import com.example.khata.util.MoneyFormat

class PurchaseAdapter(
    private val listener: Listener
) : ListAdapter<Purchase, PurchaseAdapter.PurchaseViewHolder>(DiffCallback) {

    interface Listener {
        fun onEdit(purchase: Purchase)
        fun onDelete(purchase: Purchase)
        fun onViewDetails(purchase: Purchase)
        fun onItemClick(purchase: Purchase)
    }

    init {
        setHasStableIds(true)
    }

    override fun getItemId(position: Int): Long = getItem(position).id

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PurchaseViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_purchase, parent, false)
        return PurchaseViewHolder(view)
    }

    override fun onBindViewHolder(holder: PurchaseViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class PurchaseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val title: TextView = itemView.findViewById(R.id.tv_purchase_title)
        private val date: TextView = itemView.findViewById(R.id.tv_purchase_date)
        private val itemsCount: TextView = itemView.findViewById(R.id.tv_purchase_items_count)
        private val summary: TextView = itemView.findViewById(R.id.tv_purchase_summary)
        private val total: TextView = itemView.findViewById(R.id.tv_purchase_total)
        private val menuButton: ImageButton = itemView.findViewById(R.id.btn_purchase_menu)

        fun bind(purchase: Purchase) {
            val context = itemView.context
            title.text = purchase.title
            date.text = DateFormatUtils.format(purchase.createdAt)
            itemsCount.text = context.getString(R.string.label_items_count, purchase.itemCount)
            summary.text = purchase.itemsSummary
            total.text = "Total: ${MoneyFormat.rs(purchase.totalAmount)}"

            itemView.setOnClickListener { listener.onItemClick(purchase) }
            menuButton.setOnClickListener { showMenu(purchase) }
        }

        private fun showMenu(purchase: Purchase) {
            val popup = PopupMenu(itemView.context, menuButton)
            popup.menuInflater.inflate(R.menu.menu_purchase_item, popup.menu)
            popup.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.action_edit -> listener.onEdit(purchase)
                    R.id.action_delete -> listener.onDelete(purchase)
                    R.id.action_view_details -> listener.onViewDetails(purchase)
                    else -> return@setOnMenuItemClickListener false
                }
                true
            }
            popup.show()
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<Purchase>() {
        override fun areItemsTheSame(oldItem: Purchase, newItem: Purchase): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Purchase, newItem: Purchase): Boolean =
            oldItem == newItem
    }
}
