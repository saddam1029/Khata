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
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.khata.R
import com.example.khata.data.HistoryEntry
import com.example.khata.data.HistoryType
import com.example.khata.ui.KhataViewModel
import com.example.khata.util.DateFormatUtils
import com.example.khata.util.MoneyFormat
import com.google.android.material.chip.ChipGroup
import com.google.android.material.tabs.TabLayout
import com.google.android.material.textfield.TextInputEditText
import java.util.Calendar

class HistoryFragment : Fragment() {

    private enum class TypeFilter { ALL, SALES, PURCHASES }
    private enum class DateFilter { ALL, DAILY, WEEKLY, MONTHLY }

    private val viewModel: KhataViewModel by activityViewModels()
    private lateinit var adapter: HistoryAdapter
    private lateinit var emptyView: TextView

    private var typeFilter = TypeFilter.ALL
    private var dateFilter = DateFilter.ALL
    private var searchQuery = ""
    private var allEntries: List<HistoryEntry> = emptyList()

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

        adapter = HistoryAdapter { entry -> showEntryDetails(entry) }
        val recycler = view.findViewById<RecyclerView>(R.id.rv_history)
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter
        emptyView = view.findViewById(R.id.tv_history_empty)

        val tabs = view.findViewById<TabLayout>(R.id.tab_history_filter)
        tabs.addTab(tabs.newTab().setText(R.string.tab_all))
        tabs.addTab(tabs.newTab().setText(R.string.tab_sales))
        tabs.addTab(tabs.newTab().setText(R.string.tab_purchases))
        tabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                typeFilter = when (tab.position) {
                    1 -> TypeFilter.SALES
                    2 -> TypeFilter.PURCHASES
                    else -> TypeFilter.ALL
                }
                renderList()
            }

            override fun onTabUnselected(tab: TabLayout.Tab) = Unit
            override fun onTabReselected(tab: TabLayout.Tab) = Unit
        })

        view.findViewById<ChipGroup>(R.id.chip_group_date_filter)
            .setOnCheckedStateChangeListener { _, checkedIds ->
                dateFilter = when (checkedIds.firstOrNull()) {
                    R.id.chip_date_daily -> DateFilter.DAILY
                    R.id.chip_date_weekly -> DateFilter.WEEKLY
                    R.id.chip_date_monthly -> DateFilter.MONTHLY
                    else -> DateFilter.ALL
                }
                renderList()
            }

        view.findViewById<TextInputEditText>(R.id.et_search_history)
            .addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
                override fun afterTextChanged(s: Editable?) {
                    searchQuery = s?.toString().orEmpty().trim()
                    renderList()
                }
            })

        viewModel.history.observe(viewLifecycleOwner) { entries ->
            allEntries = entries
            renderList()
        }
    }

    private fun renderList() {
        val now = System.currentTimeMillis()
        val filtered = allEntries
            .filter { entry ->
                when (typeFilter) {
                    TypeFilter.ALL -> true
                    TypeFilter.SALES -> entry.type == HistoryType.SALE
                    TypeFilter.PURCHASES -> entry.type == HistoryType.PURCHASE
                }
            }
            .filter { entry -> matchesDateFilter(entry.dateMillis, now) }
            .filter { entry -> matchesSearch(entry) }

        adapter.submitList(filtered)
        emptyView.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
        emptyView.text = if (searchQuery.isNotBlank() || typeFilter != TypeFilter.ALL || dateFilter != DateFilter.ALL) {
            getString(R.string.empty_history_search)
        } else {
            getString(R.string.empty_history)
        }
    }

    private fun matchesSearch(entry: HistoryEntry): Boolean {
        if (searchQuery.isBlank()) return true
        if (entry.title.contains(searchQuery, ignoreCase = true) ||
            entry.statusLabel.contains(searchQuery, ignoreCase = true)
        ) {
            return true
        }
        return when (entry.type) {
            HistoryType.SALE ->
                viewModel.getSale(entry.sourceId)
                    ?.itemsDescription
                    ?.contains(searchQuery, ignoreCase = true) == true
            HistoryType.PURCHASE ->
                viewModel.getPurchase(entry.sourceId)
                    ?.items
                    ?.any { it.name.contains(searchQuery, ignoreCase = true) } == true
        }
    }

    private fun matchesDateFilter(dateMillis: Long, now: Long): Boolean {
        if (dateFilter == DateFilter.ALL) return true
        val calNow = Calendar.getInstance().apply { timeInMillis = now }
        val calItem = Calendar.getInstance().apply { timeInMillis = dateMillis }
        return when (dateFilter) {
            DateFilter.DAILY ->
                calNow.get(Calendar.YEAR) == calItem.get(Calendar.YEAR) &&
                    calNow.get(Calendar.DAY_OF_YEAR) == calItem.get(Calendar.DAY_OF_YEAR)
            DateFilter.WEEKLY -> {
                val weekAgo = Calendar.getInstance().apply {
                    timeInMillis = now
                    add(Calendar.DAY_OF_YEAR, -7)
                }.timeInMillis
                dateMillis >= weekAgo
            }
            DateFilter.MONTHLY ->
                calNow.get(Calendar.YEAR) == calItem.get(Calendar.YEAR) &&
                    calNow.get(Calendar.MONTH) == calItem.get(Calendar.MONTH)
            DateFilter.ALL -> true
        }
    }

    private fun showEntryDetails(entry: HistoryEntry) {
        if (entry.type == HistoryType.SALE) {
            val sale = viewModel.getSale(entry.sourceId) ?: return
            val dialogView = layoutInflater.inflate(R.layout.dialog_sale_details, null)
            dialogView.findViewById<TextView>(R.id.tv_detail_customer).text = sale.customerName
            dialogView.findViewById<TextView>(R.id.tv_detail_date).text =
                DateFormatUtils.format(sale.dateMillis)
            dialogView.findViewById<TextView>(R.id.tv_detail_items).text = sale.itemsDescription
            dialogView.findViewById<TextView>(R.id.tv_detail_amounts).text = buildString {
                appendLine("${getString(R.string.label_selling_price)}: ${MoneyFormat.rs(sale.sellingPrice)}")
                appendLine("${getString(R.string.label_received)}: ${MoneyFormat.rs(sale.receivedAmount)}")
                appendLine("${getString(R.string.label_remaining)}: ${MoneyFormat.rs(sale.remainingAmount)}")
                append("${getString(R.string.label_profit)}: ${MoneyFormat.rs(sale.profit)}")
            }
            val status = dialogView.findViewById<TextView>(R.id.tv_detail_status)
            status.text = if (sale.isPending) getString(R.string.status_pending) else getString(R.string.status_clear)
            AlertDialog.Builder(requireContext())
                .setTitle(R.string.sale_details_title)
                .setView(dialogView)
                .setPositiveButton(R.string.close, null)
                .show()
        } else {
            val purchase = viewModel.getPurchase(entry.sourceId) ?: return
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
}
