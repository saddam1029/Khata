package com.example.khata.domain.usecase.trash

import com.example.khata.domain.model.DeletedItem
import com.example.khata.domain.model.DeletedRecordType
import com.example.khata.domain.repository.PurchaseRepository
import com.example.khata.domain.repository.SaleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class ObserveDeletedItemsUseCase(
    private val saleRepository: SaleRepository,
    private val purchaseRepository: PurchaseRepository
) {
    operator fun invoke(): Flow<List<DeletedItem>> = combine(
        saleRepository.observeDeletedSales(),
        purchaseRepository.observeDeletedPurchases()
    ) { sales, purchases ->
        val saleItems = sales.mapNotNull { sale ->
            val deletedAt = sale.deletedAt ?: return@mapNotNull null
            val expiresAt = sale.expiresAt ?: return@mapNotNull null
            DeletedItem(
                id = "sale-${sale.id}",
                type = DeletedRecordType.SALE,
                sourceId = sale.id,
                title = sale.customerName,
                amount = sale.sellingPrice,
                deletedAt = deletedAt,
                expiresAt = expiresAt
            )
        }
        val purchaseItems = purchases.mapNotNull { purchase ->
            val deletedAt = purchase.deletedAt ?: return@mapNotNull null
            val expiresAt = purchase.expiresAt ?: return@mapNotNull null
            DeletedItem(
                id = "purchase-${purchase.id}",
                type = DeletedRecordType.PURCHASE,
                sourceId = purchase.id,
                title = purchase.title,
                amount = purchase.totalAmount,
                deletedAt = deletedAt,
                expiresAt = expiresAt
            )
        }
        (saleItems + purchaseItems).sortedByDescending { it.deletedAt }
    }
}

class PurgeExpiredTrashUseCase(
    private val saleRepository: SaleRepository,
    private val purchaseRepository: PurchaseRepository
) {
    suspend operator fun invoke(now: Long = System.currentTimeMillis()) {
        saleRepository.purgeExpired(now)
        purchaseRepository.purgeExpired(now)
    }
}
