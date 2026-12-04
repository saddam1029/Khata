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
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.khata.R
import com.example.khata.presentation.common.khataFactory
import com.example.khata.presentation.home.HomeViewModel
import com.example.khata.ui.account.AccountActivity
import com.example.khata.util.MoneyFormat
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private val viewModel: HomeViewModel by viewModels { khataFactory() }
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

        view.findViewById<View>(R.id.btn_profile).setOnClickListener {
            startActivity(AccountActivity.createIntent(requireContext()))
        }
        view.findViewById<View>(R.id.tv_view_all).setOnClickListener {
            requireActivity().findViewById<BottomNavigationView>(R.id.bottom_navigation)
                .selectedItemId = R.id.nav_history
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.dashboard.collect { summary ->
                    view.findViewById<TextView>(R.id.tv_total_profit_amount).text =
                        MoneyFormat.rs(summary.totalProfit)
                    view.findViewById<TextView>(R.id.tv_total_sales_value).text =
                        MoneyFormat.rs(summary.totalSales)
                    view.findViewById<TextView>(R.id.tv_received_amount_value).text =
                        MoneyFormat.rs(summary.receivedAmount)
                    view.findViewById<TextView>(R.id.tv_pending_payments_value).text =
                        MoneyFormat.rs(summary.pendingPayments)
                    view.findViewById<TextView>(R.id.tv_total_purchases_value).text =
                        MoneyFormat.rs(summary.totalPurchases)

                    recentAdapter.submitList(summary.recentSales)
                    view.findViewById<RecyclerView>(R.id.rv_recent_sales).visibility =
                        if (summary.recentSales.isEmpty()) View.GONE else View.VISIBLE
                    view.findViewById<TextView>(R.id.tv_recent_empty).visibility =
                        if (summary.recentSales.isEmpty()) View.VISIBLE else View.GONE
                }
            }
        }
    }
}
