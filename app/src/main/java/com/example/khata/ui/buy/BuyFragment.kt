package com.example.khata.ui.buy

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.khata.R
import com.example.khata.data.Purchase
import com.example.khata.ui.KhataViewModel
import com.example.khata.util.DateFormatUtils
import com.example.khata.util.MoneyFormat
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton

class BuyFragment : Fragment(), PurchaseAdapter.Listener {

    private val viewModel: KhataViewModel by activityViewModels()
    private lateinit var adapter: PurchaseAdapter
    private lateinit var emptyView: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_buy, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        ViewCompat.setOnApplyWindowInsetsListener(view.findViewById(R.id.buy_root)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.updatePadding(top = systemBars.top)
            insets
        }

        adapter = PurchaseAdapter(this)
        val recycler = view.findViewById<RecyclerView>(R.id.rv_purchases)
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter
        emptyView = view.findViewById(R.id.tv_purchases_empty)

        view.findViewById<ExtendedFloatingActionButton>(R.id.fab_add_purchase).setOnClickListener {
            startActivity(PurchaseFormActivity.createIntent(requireContext()))
        }

        viewModel.purchases.observe(viewLifecycleOwner) { purchases ->
            adapter.submitList(purchases)
            emptyView.visibility = if (purchases.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    override fun onEdit(purchase: Purchase) {
        startActivity(PurchaseFormActivity.createIntent(requireContext(), purchase.id))
    }

    override fun onDelete(purchase: Purchase) {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.delete_purchase_title)
            .setMessage(R.string.delete_purchase_message)
            .setPositiveButton(R.string.delete) { _, _ -> viewModel.deletePurchase(purchase.id) }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    override fun onViewDetails(purchase: Purchase) {
        showDetails(purchase)
    }

    override fun onItemClick(purchase: Purchase) {
        showDetails(purchase)
    }

    private fun showDetails(purchase: Purchase) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_purchase_details, null)
        dialogView.findViewById<TextView>(R.id.tv_detail_purchase_title).text = purchase.title
        dialogView.findViewById<TextView>(R.id.tv_detail_purchase_date).text =
            DateFormatUtils.format(purchase.dateMillis)
        dialogView.findViewById<TextView>(R.id.tv_detail_purchase_items).text = purchase.itemsSummary
        dialogView.findViewById<TextView>(R.id.tv_detail_purchase_total).text =
            "Total: ${MoneyFormat.rs(purchase.totalAmount)}"

        AlertDialog.Builder(requireContext())
            .setTitle(R.string.purchase_details_title)
            .setView(dialogView)
            .setPositiveButton(R.string.close, null)
            .show()
    }
}
