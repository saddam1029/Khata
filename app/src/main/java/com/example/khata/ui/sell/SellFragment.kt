package com.example.khata.ui.sell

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
import com.example.khata.domain.model.Sale
import com.example.khata.presentation.common.khataFactory
import com.example.khata.presentation.sell.SellViewModel
import com.example.khata.util.DateFormatUtils
import com.example.khata.util.MoneyFormat
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.tabs.TabLayout
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class SellFragment : Fragment(), SaleAdapter.Listener {

    private val viewModel: SellViewModel by viewModels { khataFactory() }
    private lateinit var adapter: SaleAdapter
    private lateinit var tabLayout: TabLayout
    private lateinit var emptyView: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_sell, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        ViewCompat.setOnApplyWindowInsetsListener(view.findViewById(R.id.sell_root)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.updatePadding(top = systemBars.top)
            insets
        }

        val saleAdapter = SaleAdapter(this)
        adapter = saleAdapter
        view.findViewById<RecyclerView>(R.id.rv_sales).apply {
            layoutManager = LinearLayoutManager(requireContext())
            this.adapter = saleAdapter
        }

        emptyView = view.findViewById(R.id.tv_sales_empty)
        tabLayout = view.findViewById(R.id.tab_sell_status)
        tabLayout.addTab(tabLayout.newTab().setText(getString(R.string.tab_pending_count, 0)))
        tabLayout.addTab(tabLayout.newTab().setText(getString(R.string.tab_clear_count, 0)))
        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                viewModel.setShowPending(tab.position == 0)
            }

            override fun onTabUnselected(tab: TabLayout.Tab) = Unit
            override fun onTabReselected(tab: TabLayout.Tab) = Unit
        })

        view.findViewById<TextInputEditText>(R.id.et_search_sales)
            .addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
                override fun afterTextChanged(s: Editable?) {
                    viewModel.setSearchQuery(s?.toString().orEmpty())
                }
            })

        view.findViewById<FloatingActionButton>(R.id.fab_add_sale).setOnClickListener {
            startActivity(SaleFormActivity.createIntent(requireContext()))
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    tabLayout.getTabAt(0)?.text =
                        getString(R.string.tab_pending_count, state.pendingCount)
                    tabLayout.getTabAt(1)?.text =
                        getString(R.string.tab_clear_count, state.clearCount)
                    adapter.submitList(state.visibleSales)
                    emptyView.visibility = if (state.isEmpty) View.VISIBLE else View.GONE
                    emptyView.text = when {
                        state.searchQuery.isNotBlank() -> getString(R.string.empty_sales_search)
                        state.showPending -> getString(R.string.empty_pending_sales)
                        else -> getString(R.string.empty_clear_sales)
                    }
                }
            }
        }
    }

    override fun onEdit(sale: Sale) {
        startActivity(SaleFormActivity.createIntent(requireContext(), sale.id))
    }

    override fun onMarkDone(sale: Sale) {
        viewModel.markDone(sale.id)
    }

    override fun onDelete(sale: Sale) {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.delete_sale_title)
            .setMessage(R.string.delete_sale_message)
            .setPositiveButton(R.string.delete) { _, _ -> viewModel.delete(sale.id) }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    override fun onViewDetails(sale: Sale) = showDetails(sale)

    override fun onItemClick(sale: Sale) = showDetails(sale)

    private fun showDetails(sale: Sale) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_sale_details, null)
        dialogView.findViewById<TextView>(R.id.tv_detail_customer).text = sale.customerName
        dialogView.findViewById<TextView>(R.id.tv_detail_date).text =
            DateFormatUtils.format(sale.createdAt)
        dialogView.findViewById<TextView>(R.id.tv_detail_items).text = sale.itemsDescription
        dialogView.findViewById<TextView>(R.id.tv_detail_amounts).text = buildString {
            appendLine("${getString(R.string.label_total_cost)}: ${MoneyFormat.rs(sale.totalCost)}")
            appendLine("${getString(R.string.label_selling_price)}: ${MoneyFormat.rs(sale.sellingPrice)}")
            appendLine("${getString(R.string.label_received)}: ${MoneyFormat.rs(sale.receivedAmount)}")
            appendLine("${getString(R.string.label_remaining)}: ${MoneyFormat.rs(sale.remainingAmount)}")
            append("${getString(R.string.label_profit)}: ${MoneyFormat.rs(sale.profit)}")
        }
        val status = dialogView.findViewById<TextView>(R.id.tv_detail_status)
        if (sale.isPending) {
            status.text = getString(R.string.status_pending)
            status.setBackgroundResource(R.drawable.bg_status_pending)
            status.setTextColor(requireContext().getColor(R.color.warning))
        } else {
            status.text = getString(R.string.status_clear)
            status.setBackgroundResource(R.drawable.bg_status_clear)
            status.setTextColor(requireContext().getColor(R.color.success))
        }
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.sale_details_title)
            .setView(dialogView)
            .setPositiveButton(R.string.close, null)
            .show()
    }
}
