package com.example.khata.presentation.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.khata.domain.model.DeletedItem
import com.example.khata.domain.model.DeletedRecordType
import com.example.khata.domain.usecase.purchase.RecoverPurchaseUseCase
import com.example.khata.domain.usecase.sale.RecoverSaleUseCase
import com.example.khata.domain.usecase.trash.ObserveDeletedItemsUseCase
import com.example.khata.domain.usecase.trash.PurgeExpiredTrashUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DeletedItemsViewModel(
    observeDeletedItems: ObserveDeletedItemsUseCase,
    private val recoverSale: RecoverSaleUseCase,
    private val recoverPurchase: RecoverPurchaseUseCase,
    private val purgeExpiredTrash: PurgeExpiredTrashUseCase
) : ViewModel() {

    val items: StateFlow<List<DeletedItem>> = observeDeletedItems()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch { purgeExpiredTrash() }
    }

    fun recover(item: DeletedItem) {
        viewModelScope.launch {
            when (item.type) {
                DeletedRecordType.SALE -> recoverSale(item.sourceId)
                DeletedRecordType.PURCHASE -> recoverPurchase(item.sourceId)
            }
        }
    }
}
