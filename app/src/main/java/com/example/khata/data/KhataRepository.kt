package com.example.khata.data

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import java.util.Calendar
import java.util.concurrent.atomic.AtomicLong

/**
 * Session-scoped in-memory source of truth for sales and purchases.
 * Shared across Sell, Buy, History, and Home so edits stay consistent.
 */
object KhataRepository {

    private val idGenerator = AtomicLong(100)

    private val salesInternal = MutableLiveData<List<Sale>>()
    private val purchasesInternal = MutableLiveData<List<Purchase>>()

    val sales: LiveData<List<Sale>> = salesInternal
    val purchases: LiveData<List<Purchase>> = purchasesInternal

    init {
        seedDummyData()
    }

    fun nextId(): Long = idGenerator.incrementAndGet()

    fun getSale(id: Long): Sale? = salesInternal.value.orEmpty().find { it.id == id }

    fun getPurchase(id: Long): Purchase? = purchasesInternal.value.orEmpty().find { it.id == id }

    fun upsertSale(sale: Sale) {
        val current = salesInternal.value.orEmpty().toMutableList()
        val index = current.indexOfFirst { it.id == sale.id }
        if (index >= 0) {
            current[index] = sale
        } else {
            current.add(0, sale)
        }
        salesInternal.value = current.sortedByDescending { it.dateMillis }
    }

    fun deleteSale(id: Long) {
        salesInternal.value = salesInternal.value.orEmpty().filterNot { it.id == id }
    }

    fun markSaleDone(id: Long) {
        val sale = getSale(id) ?: return
        upsertSale(
            sale.copy(
                receivedAmount = sale.sellingPrice,
                markedAsDone = true
            )
        )
    }

    fun upsertPurchase(purchase: Purchase) {
        val current = purchasesInternal.value.orEmpty().toMutableList()
        val index = current.indexOfFirst { it.id == purchase.id }
        if (index >= 0) {
            current[index] = purchase
        } else {
            current.add(0, purchase)
        }
        purchasesInternal.value = current.sortedByDescending { it.dateMillis }
    }

    fun deletePurchase(id: Long) {
        purchasesInternal.value = purchasesInternal.value.orEmpty().filterNot { it.id == id }
    }

    fun buildHistory(
        sales: List<Sale> = salesInternal.value.orEmpty(),
        purchases: List<Purchase> = purchasesInternal.value.orEmpty()
    ): List<HistoryEntry> {
        val saleEntries = sales.map { sale ->
            HistoryEntry(
                id = "sale-${sale.id}",
                type = HistoryType.SALE,
                title = sale.customerName,
                dateMillis = sale.dateMillis,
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
                dateMillis = purchase.dateMillis,
                amount = purchase.totalAmount,
                statusLabel = "${purchase.itemCount} items",
                sourceId = purchase.id
            )
        }
        return (saleEntries + purchaseEntries).sortedByDescending { it.dateMillis }
    }

    private fun seedDummyData() {
        fun daysAgo(days: Int): Long {
            val c = Calendar.getInstance()
            c.add(Calendar.DAY_OF_YEAR, -days)
            return c.timeInMillis
        }

        salesInternal.value = listOf(
            Sale(
                id = 1L,
                customerName = "Ayesha",
                itemsDescription = "Embroidered lawn suit",
                totalCost = 5_000.0,
                sellingPrice = 8_000.0,
                receivedAmount = 5_000.0,
                dateMillis = daysAgo(1)
            ),
            Sale(
                id = 2L,
                customerName = "Fatima",
                itemsDescription = "Khaddar 3-piece suit",
                totalCost = 8_000.0,
                sellingPrice = 12_000.0,
                receivedAmount = 12_000.0,
                dateMillis = daysAgo(2)
            ),
            Sale(
                id = 3L,
                customerName = "Sana",
                itemsDescription = "Cotton printed dress",
                totalCost = 4_500.0,
                sellingPrice = 6_500.0,
                receivedAmount = 2_500.0,
                dateMillis = daysAgo(3)
            )
        )

        purchasesInternal.value = listOf(
            Purchase(
                id = 1L,
                title = "Purchase #001",
                dateMillis = daysAgo(4),
                items = listOf(
                    PurchaseItem(id = 11L, name = "Khaddad Suit", quantity = 10, totalPrice = 23_000.0),
                    PurchaseItem(id = 12L, name = "Lawn", quantity = 5, totalPrice = 9_000.0)
                )
            ),
            Purchase(
                id = 2L,
                title = "Purchase #002",
                dateMillis = daysAgo(6),
                items = listOf(
                    PurchaseItem(id = 21L, name = "Cotton", quantity = 8, totalPrice = 16_000.0)
                )
            )
        )

        idGenerator.set(200)
    }
}
