package com.example.khata.domain.repository

import com.example.khata.domain.model.Purchase
import kotlinx.coroutines.flow.Flow

interface PurchaseRepository {
    fun observePurchases(): Flow<List<Purchase>>
    fun observeDeletedPurchases(): Flow<List<Purchase>>
    suspend fun getPurchase(id: Long): Purchase?
    suspend fun getActivePurchases(): List<Purchase>
    suspend fun savePurchase(purchase: Purchase): Long
    suspend fun softDeletePurchase(id: Long)
    suspend fun recoverPurchase(id: Long)
    suspend fun permanentlyDeletePurchase(id: Long)
    suspend fun purgeExpired(now: Long = System.currentTimeMillis())
    fun observeTotalPurchases(): Flow<Long>
}
