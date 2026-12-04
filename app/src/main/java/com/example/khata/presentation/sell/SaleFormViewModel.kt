package com.example.khata.presentation.sell

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.khata.domain.model.Sale
import com.example.khata.domain.usecase.sale.AddSaleUseCase
import com.example.khata.domain.usecase.sale.GetSaleUseCase
import com.example.khata.domain.usecase.sale.UpdateSaleUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SaleFormUiState(
    val saleId: Long = 0L,
    val customerName: String = "",
    val itemsDescription: String = "",
    val totalCost: String = "",
    val sellingPrice: String = "",
    val receivedAmount: String = "",
    val remaining: Long = 0L,
    val profit: Long = 0L,
    val createdAt: Long = 0L,
    val isEdit: Boolean = false,
    val isSaving: Boolean = false,
    val isLoaded: Boolean = false,
    val customerError: String? = null,
    val itemsError: String? = null,
    val costError: String? = null,
    val sellingError: String? = null,
    val receivedError: String? = null
)

sealed class SaleFormEvent {
    data object Saved : SaleFormEvent()
    data class Error(val message: String) : SaleFormEvent()
}

class SaleFormViewModel(
    private val getSale: GetSaleUseCase,
    private val addSale: AddSaleUseCase,
    private val updateSale: UpdateSaleUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SaleFormUiState())
    val uiState: StateFlow<SaleFormUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<SaleFormEvent>()
    val events: SharedFlow<SaleFormEvent> = _events.asSharedFlow()

    fun load(saleId: Long) {
        if (saleId <= 0L) {
            _uiState.update { it.copy(isLoaded = true, isEdit = false) }
            return
        }
        viewModelScope.launch {
            val sale = getSale(saleId)
            if (sale == null || sale.isDeleted) {
                _events.emit(SaleFormEvent.Error("Sale not found"))
                return@launch
            }
            _uiState.update {
                it.copy(
                    saleId = sale.id,
                    customerName = sale.customerName,
                    itemsDescription = sale.itemsDescription,
                    totalCost = sale.totalCost.toString(),
                    sellingPrice = sale.sellingPrice.toString(),
                    receivedAmount = sale.receivedAmount.toString(),
                    remaining = sale.remainingAmount,
                    profit = sale.profit,
                    createdAt = sale.createdAt,
                    isEdit = true,
                    isLoaded = true
                )
            }
        }
    }

    fun onCustomerChanged(value: String) = _uiState.update { it.copy(customerName = value, customerError = null) }
    fun onItemsChanged(value: String) = _uiState.update { it.copy(itemsDescription = value, itemsError = null) }

    fun onCostChanged(value: String) {
        _uiState.update { it.copy(totalCost = value, costError = null) }
        recalculate()
    }

    fun onSellingChanged(value: String) {
        _uiState.update { it.copy(sellingPrice = value, sellingError = null) }
        recalculate()
    }

    fun onReceivedChanged(value: String) {
        _uiState.update { it.copy(receivedAmount = value, receivedError = null) }
        recalculate()
    }

    private fun recalculate() {
        val state = _uiState.value
        val cost = state.totalCost.toLongOrNull() ?: 0L
        val selling = state.sellingPrice.toLongOrNull() ?: 0L
        val received = state.receivedAmount.toLongOrNull() ?: 0L
        _uiState.update {
            it.copy(
                remaining = Sale.calculateRemaining(selling, received),
                profit = Sale.calculateProfit(selling, cost)
            )
        }
    }

    fun save() {
        val state = _uiState.value
        if (state.isSaving) return

        var valid = true
        var customerError: String? = null
        var itemsError: String? = null
        var costError: String? = null
        var sellingError: String? = null
        var receivedError: String? = null

        if (state.customerName.isBlank()) {
            customerError = "Required"
            valid = false
        }
        if (state.itemsDescription.isBlank()) {
            itemsError = "Required"
            valid = false
        }
        val cost = state.totalCost.toLongOrNull()
        if (cost == null || cost < 0L) {
            costError = "Enter a valid amount"
            valid = false
        }
        val selling = state.sellingPrice.toLongOrNull()
        if (selling == null || selling <= 0L) {
            sellingError = "Enter a valid amount"
            valid = false
        }
        val received = state.receivedAmount.toLongOrNull()
        if (received == null || received < 0L) {
            receivedError = "Enter a valid amount"
            valid = false
        } else if (selling != null && received > selling) {
            receivedError = "Received cannot exceed selling price"
            valid = false
        }

        _uiState.update {
            it.copy(
                customerError = customerError,
                itemsError = itemsError,
                costError = costError,
                sellingError = sellingError,
                receivedError = receivedError
            )
        }
        if (!valid || cost == null || selling == null || received == null) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val now = System.currentTimeMillis()
            val sale = Sale(
                id = state.saleId,
                customerName = state.customerName.trim(),
                itemsDescription = state.itemsDescription.trim(),
                totalCost = cost,
                sellingPrice = selling,
                receivedAmount = received,
                remainingAmount = Sale.calculateRemaining(selling, received),
                profit = Sale.calculateProfit(selling, cost),
                createdAt = if (state.isEdit) state.createdAt else now,
                updatedAt = now,
                isManuallyCompleted = false
            )
            val result = if (state.isEdit) {
                updateSale(sale).map { state.saleId }
            } else {
                addSale(sale)
            }
            _uiState.update { it.copy(isSaving = false) }
            result
                .onSuccess { _events.emit(SaleFormEvent.Saved) }
                .onFailure { _events.emit(SaleFormEvent.Error(it.message ?: "Unable to save sale")) }
        }
    }
}
