package com.example.khata.domain.repository

import com.example.khata.domain.model.Sale
import kotlinx.coroutines.flow.Flow

interface SaleRepository {
    fun observeSales(): Flow<List<Sale>>
    fun observeSale(id: Long): Flow<Sale?>
    suspend fun getSale(id: Long): Sale?
    suspend fun addSale(sale: Sale): Long
    suspend fun updateSale(sale: Sale)
    suspend fun deleteSale(id: Long)
    suspend fun markSaleDone(id: Long)
    fun observeTotalSales(): Flow<Long>
    fun observeTotalReceived(): Flow<Long>
    fun observeTotalPending(): Flow<Long>
    fun observeTotalProfit(): Flow<Long>
}
