package com.example.khata.presentation.buy

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.khata.domain.model.Purchase
import com.example.khata.domain.model.PurchaseItem
import com.example.khata.domain.usecase.purchase.GetPurchaseUseCase
import com.example.khata.domain.usecase.purchase.SavePurchaseUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicLong

data class PurchaseFormUiState(
    val purchaseId: Long = 0L,
    val title: String = "",
    val createdAt: Long = 0L,
    val items: List<PurchaseItem> = emptyList(),
    val itemName: String = "",
    val itemQuantity: String = "",
    val itemPrice: String = "",
    val editingItemId: Long = -1L,
    val isEdit: Boolean = false,
    val isSaving: Boolean = false,
    val isLoaded: Boolean = false,
    val nameError: String? = null,
    val quantityError: String? = null,
    val priceError: String? = null
) {
    val totalItems: Int get() = items.size
    val totalQuantity: Int get() = items.sumOf { it.quantity }
    val grandTotal: Long get() = items.sumOf { it.totalPrice }
}

sealed class PurchaseFormEvent {
    data object Saved : PurchaseFormEvent()
    data class Error(val message: String) : PurchaseFormEvent()
}

class PurchaseFormViewModel(
    private val getPurchase: GetPurchaseUseCase,
    private val savePurchase: SavePurchaseUseCase
) : ViewModel() {

    private val tempId = AtomicLong(-1L)
    private val _uiState = MutableStateFlow(PurchaseFormUiState())
    val uiState: StateFlow<PurchaseFormUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<PurchaseFormEvent>()
    val events: SharedFlow<PurchaseFormEvent> = _events.asSharedFlow()

    fun load(purchaseId: Long) {
        if (purchaseId <= 0L) {
            _uiState.update { it.copy(isLoaded = true, isEdit = false) }
            return
        }
        viewModelScope.launch {
            val purchase = getPurchase(purchaseId)
            if (purchase == null) {
                _events.emit(PurchaseFormEvent.Error("Purchase not found"))
                return@launch
            }
            _uiState.update {
                it.copy(
                    purchaseId = purchase.id,
                    title = purchase.title,
                    createdAt = purchase.createdAt,
                    items = purchase.items,
                    isEdit = true,
                    isLoaded = true
                )
            }
        }
    }

    fun onItemNameChanged(value: String) = _uiState.update { it.copy(itemName = value, nameError = null) }
    fun onItemQuantityChanged(value: String) = _uiState.update { it.copy(itemQuantity = value, quantityError = null) }
    fun onItemPriceChanged(value: String) = _uiState.update { it.copy(itemPrice = value, priceError = null) }

    fun startEditItem(item: PurchaseItem) {
        _uiState.update {
            it.copy(
                editingItemId = item.id,
                itemName = item.name,
                itemQuantity = item.quantity.toString(),
                itemPrice = item.totalPrice.toString(),
                nameError = null,
                quantityError = null,
                priceError = null
            )
        }
    }

    fun removeItem(itemId: Long) {
        _uiState.update { state ->
            val clearingEdit = state.editingItemId == itemId
            state.copy(
                items = state.items.filterNot { it.id == itemId },
                editingItemId = if (clearingEdit) -1L else state.editingItemId,
                itemName = if (clearingEdit) "" else state.itemName,
                itemQuantity = if (clearingEdit) "" else state.itemQuantity,
                itemPrice = if (clearingEdit) "" else state.itemPrice
            )
        }
    }

    fun addOrUpdateItem() {
        val state = _uiState.value
        val name = state.itemName.trim()
        val quantity = state.itemQuantity.toIntOrNull() ?: 0
        val price = state.itemPrice.toLongOrNull() ?: 0L

        var valid = true
        var nameError: String? = null
        var quantityError: String? = null
        var priceError: String? = null

        if (name.isBlank()) {
            nameError = "Required"
            valid = false
        }
        if (quantity <= 0) {
            quantityError = "Enter a valid quantity"
            valid = false
        }
        if (price <= 0L) {
            priceError = "Enter a valid amount"
            valid = false
        }
        _uiState.update {
            it.copy(nameError = nameError, quantityError = quantityError, priceError = priceError)
        }
        if (!valid) return

        val itemId = if (state.editingItemId != -1L) state.editingItemId else tempId.decrementAndGet()
        val item = PurchaseItem(
            id = itemId,
            purchaseId = state.purchaseId,
            name = name,
            quantity = quantity,
            totalPrice = price
        )
        _uiState.update { current ->
            val list = current.items.toMutableList()
            val index = list.indexOfFirst { it.id == item.id }
            if (index >= 0) list[index] = item else list.add(item)
            current.copy(
                items = list,
                editingItemId = -1L,
                itemName = "",
                itemQuantity = "",
                itemPrice = "",
                nameError = null,
                quantityError = null,
                priceError = null
            )
        }
    }

    fun save(defaultTitleProvider: (Long) -> String) {
        val state = _uiState.value
        if (state.isSaving) return
        if (state.items.isEmpty()) {
            viewModelScope.launch { _events.emit(PurchaseFormEvent.Error("Add at least one item")) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val now = System.currentTimeMillis()
            val draft = Purchase(
                id = state.purchaseId,
                title = if (state.isEdit) state.title else "Purchase",
                createdAt = if (state.isEdit) state.createdAt else now,
                updatedAt = now,
                items = state.items.map { it.copy(id = 0L) }
            )
            val result = savePurchase(draft)
            result
                .onSuccess { savedId ->
                    if (!state.isEdit) {
                        savePurchase(
                            draft.copy(
                                id = savedId,
                                title = defaultTitleProvider(savedId)
                            )
                        )
                    }
                    _uiState.update { it.copy(isSaving = false) }
                    _events.emit(PurchaseFormEvent.Saved)
                }
                .onFailure {
                    _uiState.update { current -> current.copy(isSaving = false) }
                    _events.emit(PurchaseFormEvent.Error(it.message ?: "Unable to save purchase"))
                }
        }
    }
}
