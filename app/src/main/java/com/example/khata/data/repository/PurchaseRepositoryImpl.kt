package com.example.khata.data.repository

import com.example.khata.data.local.dao.PurchaseDao
import com.example.khata.data.local.mapper.toDomain
import com.example.khata.data.local.mapper.toEntity
import com.example.khata.domain.model.Purchase
import com.example.khata.domain.repository.PurchaseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PurchaseRepositoryImpl(
    private val purchaseDao: PurchaseDao
) : PurchaseRepository {

    override fun observePurchases(): Flow<List<Purchase>> =
        purchaseDao.observeAllWithItems().map { list -> list.map { it.toDomain() } }

    override suspend fun getPurchase(id: Long): Purchase? =
        purchaseDao.getByIdWithItems(id)?.toDomain()

    override suspend fun savePurchase(purchase: Purchase): Long {
        val now = System.currentTimeMillis()
        val isUpdate = purchase.id > 0L
        val existing = if (isUpdate) purchaseDao.getByIdWithItems(purchase.id) else null
        val entity = purchase.copy(
            createdAt = existing?.purchase?.createdAt ?: if (purchase.createdAt > 0L) purchase.createdAt else now,
            updatedAt = now
        ).toEntity().let {
            if (isUpdate) it.copy(id = purchase.id) else it.copy(id = 0L)
        }
        val items = purchase.items.map { it.toEntity(purchaseId = entity.id) }
        return purchaseDao.upsertPurchaseWithItems(entity, items, isUpdate = isUpdate)
    }

    override suspend fun deletePurchase(id: Long) {
        purchaseDao.deletePurchaseCascade(id)
    }

    override fun observeTotalPurchases(): Flow<Long> = purchaseDao.observeTotalPurchases()
}
