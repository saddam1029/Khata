package com.example.khata.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.khata.R
import com.example.khata.data.Purchase
import com.example.khata.data.Sale
import com.example.khata.ui.KhataViewModel
import com.example.khata.util.MoneyFormat
import com.google.android.material.bottomnavigation.BottomNavigationView

class HomeFragment : Fragment() {

    private val viewModel: KhataViewModel by activityViewModels()
    private lateinit var recentAdapter: RecentSaleAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_home, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        ViewCompat.setOnApplyWindowInsetsListener(view.findViewById(R.id.home_scroll)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.updatePadding(top = systemBars.top)
            insets
        }

        recentAdapter = RecentSaleAdapter()
        val recycler = view.findViewById<RecyclerView>(R.id.rv_recent_sales)
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = recentAdapter

        view.findViewById<View>(R.id.btn_profile).setOnClickListener { }
        view.findViewById<View>(R.id.tv_view_all).setOnClickListener {
            requireActivity().findViewById<BottomNavigationView>(R.id.bottom_navigation)
                .selectedItemId = R.id.nav_history
        }

        viewModel.sales.observe(viewLifecycleOwner) { sales ->
            bindDashboard(sales, viewModel.purchases.value.orEmpty())
        }
        viewModel.purchases.observe(viewLifecycleOwner) { purchases ->
            bindDashboard(viewModel.sales.value.orEmpty(), purchases)
        }
    }

    private fun bindDashboard(sales: List<Sale>, purchases: List<Purchase>) {
        val root = view ?: return
        val totalSales = sales.sumOf { it.sellingPrice }
        val received = sales.sumOf { it.receivedAmount }
        val pending = sales.sumOf { it.remainingAmount }
        val totalPurchases = purchases.sumOf { it.totalAmount }
        val totalProfit = sales.sumOf { it.profit }

        root.findViewById<TextView>(R.id.tv_total_profit_amount).text = MoneyFormat.rs(totalProfit)
        root.findViewById<TextView>(R.id.tv_total_sales_value).text = MoneyFormat.rs(totalSales)
        root.findViewById<TextView>(R.id.tv_received_amount_value).text = MoneyFormat.rs(received)
        root.findViewById<TextView>(R.id.tv_pending_payments_value).text = MoneyFormat.rs(pending)
        root.findViewById<TextView>(R.id.tv_total_purchases_value).text = MoneyFormat.rs(totalPurchases)

        val recent = sales.sortedByDescending { it.dateMillis }.take(3)
        recentAdapter.submitList(recent)
        root.findViewById<RecyclerView>(R.id.rv_recent_sales).visibility =
            if (recent.isEmpty()) View.GONE else View.VISIBLE
        root.findViewById<TextView>(R.id.tv_recent_empty).visibility =
            if (recent.isEmpty()) View.VISIBLE else View.GONE
    }
}
