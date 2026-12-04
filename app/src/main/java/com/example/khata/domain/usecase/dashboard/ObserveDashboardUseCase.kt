package com.example.khata.domain.usecase.dashboard

import com.example.khata.domain.model.DashboardSummary
import com.example.khata.domain.model.HistoryEntry
import com.example.khata.domain.model.HistoryType
import com.example.khata.domain.model.Purchase
import com.example.khata.domain.model.Sale
import com.example.khata.domain.repository.PurchaseRepository
import com.example.khata.domain.repository.SaleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class ObserveDashboardUseCase(
    private val saleRepository: SaleRepository,
    private val purchaseRepository: PurchaseRepository
) {
    operator fun invoke(): Flow<DashboardSummary> = combine(
        saleRepository.observeSales(),
        purchaseRepository.observePurchases()
    ) { sales, purchases ->
        DashboardSummary(
            totalProfit = sales.sumOf { it.profit },
            totalSales = sales.sumOf { it.sellingPrice },
            receivedAmount = sales.sumOf { it.receivedAmount },
            pendingPayments = sales.sumOf { it.remainingAmount },
            totalPurchases = purchases.sumOf { it.totalAmount },
            recentSales = sales.sortedByDescending { it.createdAt }.take(3)
        )
    }
}

class ObserveHistoryUseCase(
    private val saleRepository: SaleRepository,
    private val purchaseRepository: PurchaseRepository
) {
    operator fun invoke(): Flow<List<HistoryEntry>> = combine(
        saleRepository.observeSales(),
        purchaseRepository.observePurchases()
    ) { sales, purchases ->
        buildHistory(sales, purchases)
    }

    companion object {
        fun buildHistory(sales: List<Sale>, purchases: List<Purchase>): List<HistoryEntry> {
            val saleEntries = sales.map { sale ->
                HistoryEntry(
                    id = "sale-${sale.id}",
                    type = HistoryType.SALE,
                    title = sale.customerName,
                    dateMillis = sale.createdAt,
                    amount = sale.sellingPrice,
                    statusLabel = if (sale.isPending) "Pending" else "Clear",
                    sourceId = sale.id
                )
            }
            val purchaseEntries = purchases.map { purchase ->
                HistoryEntry(
                    id = "purchase-${purchase.id}",
                    type = HistoryType.PURCHASE,
                    title = purchase.title,
                    dateMillis = purchase.createdAt,
                    amount = purchase.totalAmount,
                    statusLabel = "${purchase.itemCount} items",
                    sourceId = purchase.id
                )
            }
            return (saleEntries + purchaseEntries).sortedByDescending { it.dateMillis }
        }
    }
}
