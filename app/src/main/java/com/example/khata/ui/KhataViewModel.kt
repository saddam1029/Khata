package com.example.khata.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.ViewModel
import com.example.khata.data.HistoryEntry
import com.example.khata.data.KhataRepository
import com.example.khata.data.Purchase
import com.example.khata.data.Sale

class KhataViewModel : ViewModel() {

    val sales: LiveData<List<Sale>> = KhataRepository.sales
    val purchases: LiveData<List<Purchase>> = KhataRepository.purchases

    val history: LiveData<List<HistoryEntry>> = MediatorLiveData<List<HistoryEntry>>().apply {
        fun refresh() {
            value = KhataRepository.buildHistory(
                sales = sales.value.orEmpty(),
                purchases = purchases.value.orEmpty()
            )
        }
        addSource(sales) { refresh() }
        addSource(purchases) { refresh() }
    }

    fun upsertSale(sale: Sale) = KhataRepository.upsertSale(sale)

    fun deleteSale(id: Long) = KhataRepository.deleteSale(id)

    fun markSaleDone(id: Long) = KhataRepository.markSaleDone(id)

    fun getSale(id: Long): Sale? = KhataRepository.getSale(id)

    fun upsertPurchase(purchase: Purchase) = KhataRepository.upsertPurchase(purchase)

    fun deletePurchase(id: Long) = KhataRepository.deletePurchase(id)

    fun getPurchase(id: Long): Purchase? = KhataRepository.getPurchase(id)

    fun nextId(): Long = KhataRepository.nextId()
}
