package com.example.khata.domain.repository

import com.example.khata.domain.model.Purchase
import kotlinx.coroutines.flow.Flow

interface PurchaseRepository {
    fun observePurchases(): Flow<List<Purchase>>
    suspend fun getPurchase(id: Long): Purchase?
    suspend fun savePurchase(purchase: Purchase): Long
    suspend fun deletePurchase(id: Long)
    fun observeTotalPurchases(): Flow<Long>
}
