package com.example.khata.ui.history

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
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
import com.example.khata.domain.model.HistoryEntry
import com.example.khata.domain.model.HistoryType
import com.example.khata.presentation.common.khataFactory
import com.example.khata.presentation.history.HistoryDateFilter
import com.example.khata.presentation.history.HistoryTypeFilter
import com.example.khata.presentation.history.HistoryViewModel
import com.example.khata.util.DateFormatUtils
import com.example.khata.util.MoneyFormat
import com.google.android.material.chip.ChipGroup
import com.google.android.material.tabs.TabLayout
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class HistoryFragment : Fragment() {

    private val viewModel: HistoryViewModel by viewModels { khataFactory() }
    private lateinit var adapter: HistoryAdapter
    private lateinit var emptyView: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_history, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        ViewCompat.setOnApplyWindowInsetsListener(view.findViewById(R.id.history_root)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.updatePadding(top = systemBars.top)
            insets
        }

        val historyAdapter = HistoryAdapter { entry -> showEntryDetails(entry) }
        adapter = historyAdapter
        view.findViewById<RecyclerView>(R.id.rv_history).apply {
            layoutManager = LinearLayoutManager(requireContext())
            this.adapter = historyAdapter
        }
        emptyView = view.findViewById(R.id.tv_history_empty)

        val tabs = view.findViewById<TabLayout>(R.id.tab_history_filter)
        tabs.addTab(tabs.newTab().setText(R.string.tab_all))
        tabs.addTab(tabs.newTab().setText(R.string.tab_sales))
        tabs.addTab(tabs.newTab().setText(R.string.tab_purchases))
        tabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                viewModel.setTypeFilter(
                    when (tab.position) {
                        1 -> HistoryTypeFilter.SALES
                        2 -> HistoryTypeFilter.PURCHASES
                        else -> HistoryTypeFilter.ALL
                    }
                )
            }

            override fun onTabUnselected(tab: TabLayout.Tab) = Unit
            override fun onTabReselected(tab: TabLayout.Tab) = Unit
        })

        view.findViewById<ChipGroup>(R.id.chip_group_date_filter)
            .setOnCheckedStateChangeListener { _, checkedIds ->
                viewModel.setDateFilter(
                    when (checkedIds.firstOrNull()) {
                        R.id.chip_date_daily -> HistoryDateFilter.DAILY
                        R.id.chip_date_weekly -> HistoryDateFilter.WEEKLY
                        R.id.chip_date_monthly -> HistoryDateFilter.MONTHLY
                        else -> HistoryDateFilter.ALL
                    }
                )
            }

        view.findViewById<TextInputEditText>(R.id.et_search_history)
            .addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
                override fun afterTextChanged(s: Editable?) {
                    viewModel.setSearchQuery(s?.toString().orEmpty())
                }
            })

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    adapter.submitList(state.entries)
                    emptyView.visibility = if (state.isEmpty) View.VISIBLE else View.GONE
                    emptyView.text = if (
                        state.searchQuery.isNotBlank() ||
                        state.typeFilter != HistoryTypeFilter.ALL ||
                        state.dateFilter != HistoryDateFilter.ALL
                    ) {
                        getString(R.string.empty_history_search)
                    } else {
                        getString(R.string.empty_history)
                    }
                }
            }
        }
    }

    private fun showEntryDetails(entry: HistoryEntry) {
        viewLifecycleOwner.lifecycleScope.launch {
            if (entry.type == HistoryType.SALE) {
                val sale = viewModel.loadSale(entry.sourceId) ?: return@launch
                val dialogView = layoutInflater.inflate(R.layout.dialog_sale_details, null)
                dialogView.findViewById<TextView>(R.id.tv_detail_customer).text = sale.customerName
                dialogView.findViewById<TextView>(R.id.tv_detail_date).text =
                    DateFormatUtils.format(sale.createdAt)
                dialogView.findViewById<TextView>(R.id.tv_detail_items).text = sale.itemsDescription
                dialogView.findViewById<TextView>(R.id.tv_detail_amounts).text = buildString {
                    appendLine("${getString(R.string.label_selling_price)}: ${MoneyFormat.rs(sale.sellingPrice)}")
                    appendLine("${getString(R.string.label_received)}: ${MoneyFormat.rs(sale.receivedAmount)}")
                    appendLine("${getString(R.string.label_remaining)}: ${MoneyFormat.rs(sale.remainingAmount)}")
                    append("${getString(R.string.label_profit)}: ${MoneyFormat.rs(sale.profit)}")
                }
                val status = dialogView.findViewById<TextView>(R.id.tv_detail_status)
                status.text = if (sale.isPending) {
                    getString(R.string.status_pending)
                } else {
                    getString(R.string.status_clear)
                }
                AlertDialog.Builder(requireContext())
                    .setTitle(R.string.sale_details_title)
                    .setView(dialogView)
                    .setPositiveButton(R.string.close, null)
                    .show()
            } else {
                val purchase = viewModel.loadPurchase(entry.sourceId) ?: return@launch
                val dialogView = layoutInflater.inflate(R.layout.dialog_purchase_details, null)
                dialogView.findViewById<TextView>(R.id.tv_detail_purchase_title).text = purchase.title
                dialogView.findViewById<TextView>(R.id.tv_detail_purchase_date).text =
                    DateFormatUtils.format(purchase.createdAt)
                dialogView.findViewById<TextView>(R.id.tv_detail_purchase_items).text =
                    purchase.itemsSummary
                dialogView.findViewById<TextView>(R.id.tv_detail_purchase_total).text =
                    "Total: ${MoneyFormat.rs(purchase.totalAmount)}"
                AlertDialog.Builder(requireContext())
                    .setTitle(R.string.purchase_details_title)
                    .setView(dialogView)
                    .setPositiveButton(R.string.close, null)
                    .show()
            }
        }
    }
}
