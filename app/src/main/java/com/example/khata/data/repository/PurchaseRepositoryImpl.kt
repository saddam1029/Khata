package com.example.khata.data.repository

import com.example.khata.data.local.dao.PurchaseDao
import com.example.khata.data.local.mapper.toDomain
import com.example.khata.data.local.mapper.toEntity
import com.example.khata.domain.model.Purchase
import com.example.khata.domain.model.TrashPolicy
import com.example.khata.domain.repository.PurchaseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PurchaseRepositoryImpl(
    private val purchaseDao: PurchaseDao
) : PurchaseRepository {

    override fun observePurchases(): Flow<List<Purchase>> =
        purchaseDao.observeActiveWithItems().map { list -> list.map { it.toDomain() } }

    override fun observeDeletedPurchases(): Flow<List<Purchase>> =
        purchaseDao.observeDeletedWithItems().map { list -> list.map { it.toDomain() } }

    override suspend fun getPurchase(id: Long): Purchase? =
        purchaseDao.getByIdWithItems(id)?.toDomain()

    override suspend fun getActivePurchases(): List<Purchase> =
        purchaseDao.getAllActiveWithItems().map { it.toDomain() }

    override suspend fun savePurchase(purchase: Purchase): Long {
        val now = System.currentTimeMillis()
        val isUpdate = purchase.id > 0L
        val existing = if (isUpdate) purchaseDao.getByIdWithItems(purchase.id) else null
        if (existing?.purchase?.isDeleted == true) return purchase.id

        val entity = purchase.copy(
            createdAt = existing?.purchase?.createdAt
                ?: if (purchase.createdAt > 0L) purchase.createdAt else now,
            updatedAt = now,
            isDeleted = false,
            deletedAt = null,
            expiresAt = null
        ).toEntity().let {
            if (isUpdate) it.copy(id = purchase.id) else it.copy(id = 0L)
        }
        val items = purchase.items.map { it.toEntity(purchaseId = entity.id) }
        return purchaseDao.upsertPurchaseWithItems(entity, items, isUpdate = isUpdate)
    }

    override suspend fun softDeletePurchase(id: Long) {
        val existing = purchaseDao.getByIdWithItems(id)?.purchase ?: return
        if (existing.isDeleted) return
        val now = System.currentTimeMillis()
        purchaseDao.updatePurchase(
            existing.copy(
                isDeleted = true,
                deletedAt = now,
                expiresAt = TrashPolicy.expiresAt(now),
                updatedAt = now
            )
        )
    }

    override suspend fun recoverPurchase(id: Long) {
        val existing = purchaseDao.getByIdWithItems(id)?.purchase ?: return
        if (!existing.isDeleted) return
        val now = System.currentTimeMillis()
        val expiresAt = existing.expiresAt
        if (expiresAt != null && expiresAt <= now) {
            purchaseDao.permanentlyDeletePurchase(id)
            return
        }
        purchaseDao.updatePurchase(
            existing.copy(
                isDeleted = false,
                deletedAt = null,
                expiresAt = null,
                updatedAt = now
            )
        )
    }

    override suspend fun permanentlyDeletePurchase(id: Long) {
        purchaseDao.permanentlyDeletePurchase(id)
    }

    override suspend fun purgeExpired(now: Long) {
        purchaseDao.purgeExpired(now)
    }

    override fun observeTotalPurchases(): Flow<Long> = purchaseDao.observeTotalPurchases()
}
