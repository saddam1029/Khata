package com.example.khata.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.khata.domain.model.HistoryEntry
import com.example.khata.domain.model.HistoryType
import com.example.khata.domain.model.Purchase
import com.example.khata.domain.model.Sale
import com.example.khata.domain.usecase.dashboard.ObserveHistoryUseCase
import com.example.khata.domain.usecase.purchase.DeletePurchaseUseCase
import com.example.khata.domain.usecase.purchase.GetPurchaseUseCase
import com.example.khata.domain.usecase.purchase.ObservePurchasesUseCase
import com.example.khata.domain.usecase.sale.DeleteSaleUseCase
import com.example.khata.domain.usecase.sale.GetSaleUseCase
import com.example.khata.domain.usecase.sale.ObserveSalesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

enum class HistoryTypeFilter { ALL, SALES, PURCHASES }
enum class HistoryDateFilter { ALL, DAILY, WEEKLY, MONTHLY }

data class HistoryUiState(
    val entries: List<HistoryEntry> = emptyList(),
    val isEmpty: Boolean = true,
    val typeFilter: HistoryTypeFilter = HistoryTypeFilter.ALL,
    val dateFilter: HistoryDateFilter = HistoryDateFilter.ALL,
    val searchQuery: String = ""
)

class HistoryViewModel(
    observeSales: ObserveSalesUseCase,
    observePurchases: ObservePurchasesUseCase,
    private val getSale: GetSaleUseCase,
    private val getPurchase: GetPurchaseUseCase,
    private val deleteSale: DeleteSaleUseCase,
    private val deletePurchase: DeletePurchaseUseCase
) : ViewModel() {

    private val typeFilter = MutableStateFlow(HistoryTypeFilter.ALL)
    private val dateFilter = MutableStateFlow(HistoryDateFilter.ALL)
    private val searchQuery = MutableStateFlow("")

    val uiState: StateFlow<HistoryUiState> = combine(
        observeSales(),
        observePurchases(),
        typeFilter,
        dateFilter,
        searchQuery
    ) { sales, purchases, type, date, query ->
        val now = System.currentTimeMillis()
        val entries = ObserveHistoryUseCase.buildHistory(sales, purchases)
        val filtered = entries
            .filter { entry ->
                when (type) {
                    HistoryTypeFilter.ALL -> true
                    HistoryTypeFilter.SALES -> entry.type == HistoryType.SALE
                    HistoryTypeFilter.PURCHASES -> entry.type == HistoryType.PURCHASE
                }
            }
            .filter { matchesDate(it.dateMillis, now, date) }
            .filter { matchesSearch(it, query, sales, purchases) }
        HistoryUiState(
            entries = filtered,
            isEmpty = filtered.isEmpty(),
            typeFilter = type,
            dateFilter = date,
            searchQuery = query
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HistoryUiState()
    )

    fun setTypeFilter(filter: HistoryTypeFilter) {
        typeFilter.value = filter
    }

    fun setDateFilter(filter: HistoryDateFilter) {
        dateFilter.value = filter
    }

    fun setSearchQuery(query: String) {
        searchQuery.value = query.trim()
    }

    suspend fun loadSale(id: Long): Sale? = getSale(id)

    suspend fun loadPurchase(id: Long): Purchase? = getPurchase(id)

    fun deleteSaleRecord(id: Long) {
        viewModelScope.launch { deleteSale(id) }
    }

    fun deletePurchaseRecord(id: Long) {
        viewModelScope.launch { deletePurchase(id) }
    }

    private fun matchesSearch(
        entry: HistoryEntry,
        query: String,
        sales: List<Sale>,
        purchases: List<Purchase>
    ): Boolean {
        if (query.isBlank()) return true
        if (entry.title.contains(query, ignoreCase = true) ||
            entry.statusLabel.contains(query, ignoreCase = true)
        ) {
            return true
        }
        return when (entry.type) {
            HistoryType.SALE -> sales.any {
                it.id == entry.sourceId &&
                    (it.customerName.contains(query, true) || it.itemsDescription.contains(query, true))
            }
            HistoryType.PURCHASE -> purchases.any { purchase ->
                purchase.id == entry.sourceId &&
                    purchase.items.any { it.name.contains(query, true) }
            }
        }
    }

    private fun matchesDate(dateMillis: Long, now: Long, filter: HistoryDateFilter): Boolean {
        if (filter == HistoryDateFilter.ALL) return true
        val calNow = Calendar.getInstance().apply { timeInMillis = now }
        val calItem = Calendar.getInstance().apply { timeInMillis = dateMillis }
        return when (filter) {
            HistoryDateFilter.DAILY ->
                calNow.get(Calendar.YEAR) == calItem.get(Calendar.YEAR) &&
                    calNow.get(Calendar.DAY_OF_YEAR) == calItem.get(Calendar.DAY_OF_YEAR)
            HistoryDateFilter.WEEKLY -> {
                val weekAgo = Calendar.getInstance().apply {
                    timeInMillis = now
                    add(Calendar.DAY_OF_YEAR, -7)
                }.timeInMillis
                dateMillis >= weekAgo
            }
            HistoryDateFilter.MONTHLY ->
                calNow.get(Calendar.YEAR) == calItem.get(Calendar.YEAR) &&
                    calNow.get(Calendar.MONTH) == calItem.get(Calendar.MONTH)
            HistoryDateFilter.ALL -> true
        }
    }
}
