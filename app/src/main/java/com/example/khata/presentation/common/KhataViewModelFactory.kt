package com.example.khata.presentation.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.khata.di.AppContainer
import com.example.khata.presentation.account.DeletedItemsViewModel
import com.example.khata.presentation.buy.BuyViewModel
import com.example.khata.presentation.buy.PurchaseFormViewModel
import com.example.khata.presentation.history.HistoryViewModel
import com.example.khata.presentation.home.HomeViewModel
import com.example.khata.presentation.sell.SaleDetailsViewModel
import com.example.khata.presentation.sell.SaleFormViewModel
import com.example.khata.presentation.sell.SellViewModel

class KhataViewModelFactory(
    private val container: AppContainer
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(HomeViewModel::class.java) ->
                HomeViewModel(container.observeDashboard) as T
            modelClass.isAssignableFrom(SellViewModel::class.java) ->
                SellViewModel(
                    container.observeSales,
                    container.deleteSale,
                    container.markSaleDone
                ) as T
            modelClass.isAssignableFrom(SaleDetailsViewModel::class.java) ->
                SaleDetailsViewModel(container.saleRepository) as T
            modelClass.isAssignableFrom(BuyViewModel::class.java) ->
                BuyViewModel(
                    container.observePurchases,
                    container.deletePurchase
                ) as T
            modelClass.isAssignableFrom(HistoryViewModel::class.java) ->
                HistoryViewModel(
                    container.observeSales,
                    container.observePurchases,
                    container.getSale,
                    container.getPurchase,
                    container.deleteSale,
                    container.deletePurchase
                ) as T
            modelClass.isAssignableFrom(SaleFormViewModel::class.java) ->
                SaleFormViewModel(
                    container.getSale,
                    container.addSale,
                    container.updateSale
                ) as T
            modelClass.isAssignableFrom(PurchaseFormViewModel::class.java) ->
                PurchaseFormViewModel(
                    container.getPurchase,
                    container.savePurchase
                ) as T
            modelClass.isAssignableFrom(DeletedItemsViewModel::class.java) ->
                DeletedItemsViewModel(
                    container.observeDeletedItems,
                    container.recoverSale,
                    container.recoverPurchase,
                    container.purgeExpiredTrash
                ) as T
            else -> throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
        }
    }
}
