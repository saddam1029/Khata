package com.example.khata.ui.buy

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.khata.R
import com.example.khata.domain.model.Purchase
import com.example.khata.presentation.buy.BuyViewModel
import com.example.khata.presentation.common.khataFactory
import com.example.khata.util.DateFormatUtils
import com.example.khata.util.MoneyFormat
import com.example.khata.util.PdfExportHelper
import com.example.khata.util.PdfReportGenerator
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class BuyFragment : Fragment(), PurchaseAdapter.Listener {

    private val viewModel: BuyViewModel by viewModels { khataFactory() }
    private lateinit var adapter: PurchaseAdapter
    private lateinit var emptyView: TextView
    private var purchases: List<Purchase> = emptyList()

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

        val purchaseAdapter = PurchaseAdapter(this)
        adapter = purchaseAdapter
        view.findViewById<RecyclerView>(R.id.rv_purchases).apply {
            layoutManager = LinearLayoutManager(requireContext())
            this.adapter = purchaseAdapter
        }
        emptyView = view.findViewById(R.id.tv_purchases_empty)

        view.findViewById<ExtendedFloatingActionButton>(R.id.fab_add_purchase).setOnClickListener {
            startActivity(PurchaseFormActivity.createIntent(requireContext()))
        }

        view.findViewById<ImageButton>(R.id.btn_export_purchases_pdf).setOnClickListener {
            exportPurchasesPdf()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    purchases = state.purchases
                    adapter.submitList(state.purchases)
                    emptyView.visibility = if (state.isEmpty) View.VISIBLE else View.GONE
                }
            }
        }
    }

    private fun exportPurchasesPdf() {
        if (purchases.isEmpty()) {
            Toast.makeText(requireContext(), R.string.pdf_empty_purchases, Toast.LENGTH_SHORT).show()
            return
        }
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val appName = getString(R.string.app_name)
                val data = purchases
                val pdf = withContext(Dispatchers.IO) {
                    PdfReportGenerator.createPurchasesReport(requireContext(), appName, data)
                }
                PdfExportHelper.showSaveOrShareDialog(
                    requireContext(),
                    pdf,
                    "khata_purchases_${System.currentTimeMillis()}.pdf"
                )
            } catch (_: Exception) {
                Toast.makeText(requireContext(), R.string.pdf_failed, Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onEdit(purchase: Purchase) {
        startActivity(PurchaseFormActivity.createIntent(requireContext(), purchase.id))
    }

    override fun onDelete(purchase: Purchase) {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.delete_purchase_title)
            .setMessage(R.string.delete_purchase_message)
            .setPositiveButton(R.string.delete) { _, _ -> viewModel.delete(purchase.id) }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    override fun onViewDetails(purchase: Purchase) = showDetails(purchase)

    override fun onItemClick(purchase: Purchase) = showDetails(purchase)

    private fun showDetails(purchase: Purchase) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_purchase_details, null)
        dialogView.findViewById<TextView>(R.id.tv_detail_purchase_title).text = purchase.title
        dialogView.findViewById<TextView>(R.id.tv_detail_purchase_date).text =
            DateFormatUtils.format(purchase.createdAt)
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
