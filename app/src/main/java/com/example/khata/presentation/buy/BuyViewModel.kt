package com.example.khata.presentation.buy

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.khata.domain.model.Purchase
import com.example.khata.domain.usecase.purchase.DeletePurchaseUseCase
import com.example.khata.domain.usecase.purchase.ObservePurchasesUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BuyUiState(
    val purchases: List<Purchase> = emptyList(),
    val isEmpty: Boolean = true
)

class BuyViewModel(
    observePurchases: ObservePurchasesUseCase,
    private val deletePurchase: DeletePurchaseUseCase
) : ViewModel() {

    val uiState: StateFlow<BuyUiState> = observePurchases()
        .map { BuyUiState(purchases = it, isEmpty = it.isEmpty()) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = BuyUiState()
        )

    fun delete(id: Long) {
        viewModelScope.launch { deletePurchase(id) }
    }
}
