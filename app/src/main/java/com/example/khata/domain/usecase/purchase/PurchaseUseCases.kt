package com.example.khata.domain.usecase.purchase

import com.example.khata.domain.model.Purchase
import com.example.khata.domain.repository.PurchaseRepository
import kotlinx.coroutines.flow.Flow

class ObservePurchasesUseCase(private val repository: PurchaseRepository) {
    operator fun invoke(): Flow<List<Purchase>> = repository.observePurchases()
}

class ObserveDeletedPurchasesUseCase(private val repository: PurchaseRepository) {
    operator fun invoke(): Flow<List<Purchase>> = repository.observeDeletedPurchases()
}

class GetPurchaseUseCase(private val repository: PurchaseRepository) {
    suspend operator fun invoke(id: Long): Purchase? = repository.getPurchase(id)
}

class SavePurchaseUseCase(private val repository: PurchaseRepository) {
    suspend operator fun invoke(purchase: Purchase): Result<Long> = runCatching {
        require(purchase.items.isNotEmpty()) { "At least one item is required" }
        purchase.items.forEach { item ->
            require(item.name.isNotBlank()) { "Item name is required" }
            require(item.quantity > 0) { "Quantity must be greater than zero" }
            require(item.totalPrice > 0L) { "Item price must be greater than zero" }
        }
        repository.savePurchase(purchase)
    }
}

class DeletePurchaseUseCase(private val repository: PurchaseRepository) {
    suspend operator fun invoke(id: Long) = repository.softDeletePurchase(id)
}

class RecoverPurchaseUseCase(private val repository: PurchaseRepository) {
    suspend operator fun invoke(id: Long) = repository.recoverPurchase(id)
}
