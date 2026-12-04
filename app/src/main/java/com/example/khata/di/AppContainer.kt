package com.example.khata.di

import android.content.Context
import com.example.khata.data.local.database.KhataDatabase
import com.example.khata.data.repository.PurchaseRepositoryImpl
import com.example.khata.data.repository.SaleRepositoryImpl
import com.example.khata.domain.repository.PurchaseRepository
import com.example.khata.domain.repository.SaleRepository
import com.example.khata.domain.usecase.dashboard.ObserveDashboardUseCase
import com.example.khata.domain.usecase.dashboard.ObserveHistoryUseCase
import com.example.khata.domain.usecase.purchase.DeletePurchaseUseCase
import com.example.khata.domain.usecase.purchase.GetPurchaseUseCase
import com.example.khata.domain.usecase.purchase.ObservePurchasesUseCase
import com.example.khata.domain.usecase.purchase.SavePurchaseUseCase
import com.example.khata.domain.usecase.sale.AddSaleUseCase
import com.example.khata.domain.usecase.sale.DeleteSaleUseCase
import com.example.khata.domain.usecase.sale.GetSaleUseCase
import com.example.khata.domain.usecase.sale.MarkSaleDoneUseCase
import com.example.khata.domain.usecase.sale.ObserveSalesUseCase
import com.example.khata.domain.usecase.sale.UpdateSaleUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

class AppContainer(context: Context) {

    private val applicationScope = CoroutineScope(SupervisorJob())

    val database: KhataDatabase = KhataDatabase.getInstance(context)

    val saleRepository: SaleRepository = SaleRepositoryImpl(database.saleDao())
    val purchaseRepository: PurchaseRepository = PurchaseRepositoryImpl(database.purchaseDao())

    val observeSales = ObserveSalesUseCase(saleRepository)
    val getSale = GetSaleUseCase(saleRepository)
    val addSale = AddSaleUseCase(saleRepository)
    val updateSale = UpdateSaleUseCase(saleRepository)
    val deleteSale = DeleteSaleUseCase(saleRepository)
    val markSaleDone = MarkSaleDoneUseCase(saleRepository)

    val observePurchases = ObservePurchasesUseCase(purchaseRepository)
    val getPurchase = GetPurchaseUseCase(purchaseRepository)
    val savePurchase = SavePurchaseUseCase(purchaseRepository)
    val deletePurchase = DeletePurchaseUseCase(purchaseRepository)

    val observeDashboard = ObserveDashboardUseCase(saleRepository, purchaseRepository)
    val observeHistory = ObserveHistoryUseCase(saleRepository, purchaseRepository)

    init {
        KhataDatabase.seedInBackground(database, applicationScope)
    }
}
