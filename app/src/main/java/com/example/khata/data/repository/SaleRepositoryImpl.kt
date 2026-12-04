package com.example.khata.data.repository

import com.example.khata.data.local.dao.SaleDao
import com.example.khata.data.local.mapper.toDomain
import com.example.khata.data.local.mapper.toEntity
import com.example.khata.domain.model.Sale
import com.example.khata.domain.repository.SaleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SaleRepositoryImpl(
    private val saleDao: SaleDao
) : SaleRepository {

    override fun observeSales(): Flow<List<Sale>> =
        saleDao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeSale(id: Long): Flow<Sale?> =
        saleDao.observeById(id).map { it?.toDomain() }

    override suspend fun getSale(id: Long): Sale? =
        saleDao.getById(id)?.toDomain()

    override suspend fun addSale(sale: Sale): Long {
        val now = System.currentTimeMillis()
        val entity = sale.copy(
            id = 0L,
            remainingAmount = Sale.calculateRemaining(sale.sellingPrice, sale.receivedAmount),
            profit = Sale.calculateProfit(sale.sellingPrice, sale.totalCost),
            createdAt = if (sale.createdAt > 0L) sale.createdAt else now,
            updatedAt = now,
            isManuallyCompleted = false
        ).toEntity()
        return saleDao.insert(entity)
    }

    override suspend fun updateSale(sale: Sale) {
        val existing = saleDao.getById(sale.id) ?: return
        val remaining = Sale.calculateRemaining(sale.sellingPrice, sale.receivedAmount)
        val updated = sale.copy(
            remainingAmount = remaining,
            profit = Sale.calculateProfit(sale.sellingPrice, sale.totalCost),
            createdAt = existing.createdAt,
            updatedAt = System.currentTimeMillis(),
            // Editing amounts with remaining balance moves record back to Pending.
            isManuallyCompleted = false
        ).toEntity()
        saleDao.update(updated)
    }

    override suspend fun deleteSale(id: Long) {
        saleDao.deleteById(id)
    }

    override suspend fun markSaleDone(id: Long) {
        val existing = saleDao.getById(id) ?: return
        // Preserve outstanding balance; only flip completion flag.
        saleDao.update(
            existing.copy(
                isManuallyCompleted = true,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    override fun observeTotalSales(): Flow<Long> = saleDao.observeTotalSales()

    override fun observeTotalReceived(): Flow<Long> = saleDao.observeTotalReceived()

    override fun observeTotalPending(): Flow<Long> = saleDao.observeTotalPending()

    override fun observeTotalProfit(): Flow<Long> = saleDao.observeTotalProfit()
}
