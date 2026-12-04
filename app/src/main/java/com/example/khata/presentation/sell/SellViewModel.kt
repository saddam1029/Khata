package com.example.khata.presentation.sell

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.khata.domain.model.Sale
import com.example.khata.domain.usecase.sale.DeleteSaleUseCase
import com.example.khata.domain.usecase.sale.MarkSaleDoneUseCase
import com.example.khata.domain.usecase.sale.ObserveSalesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SellUiState(
    val pendingSales: List<Sale> = emptyList(),
    val clearSales: List<Sale> = emptyList(),
    val visibleSales: List<Sale> = emptyList(),
    val pendingCount: Int = 0,
    val clearCount: Int = 0,
    val showPending: Boolean = true,
    val searchQuery: String = "",
    val isEmpty: Boolean = true
)

class SellViewModel(
    observeSales: ObserveSalesUseCase,
    private val deleteSale: DeleteSaleUseCase,
    private val markSaleDone: MarkSaleDoneUseCase
) : ViewModel() {

    private val showPending = MutableStateFlow(true)
    private val searchQuery = MutableStateFlow("")

    val uiState: StateFlow<SellUiState> = combine(
        observeSales(),
        showPending,
        searchQuery
    ) { sales, pendingTab, query ->
        val pending = sales.filter { it.isPending }
        val clear = sales.filter { it.isClear }
        val source = if (pendingTab) pending else clear
        val filtered = source.filter {
            query.isBlank() ||
                it.customerName.contains(query, ignoreCase = true) ||
                it.itemsDescription.contains(query, ignoreCase = true)
        }
        SellUiState(
            pendingSales = pending,
            clearSales = clear,
            visibleSales = filtered,
            pendingCount = pending.size,
            clearCount = clear.size,
            showPending = pendingTab,
            searchQuery = query,
            isEmpty = filtered.isEmpty()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SellUiState()
    )

    fun setShowPending(value: Boolean) {
        showPending.value = value
    }

    fun setSearchQuery(query: String) {
        searchQuery.value = query.trim()
    }

    fun delete(id: Long) {
        viewModelScope.launch { deleteSale(id) }
    }

    fun markDone(id: Long) {
        viewModelScope.launch { markSaleDone(id) }
    }
}
