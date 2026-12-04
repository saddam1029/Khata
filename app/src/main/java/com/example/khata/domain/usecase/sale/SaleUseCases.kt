package com.example.khata.domain.usecase.sale

import com.example.khata.domain.model.Sale
import com.example.khata.domain.repository.SaleRepository
import kotlinx.coroutines.flow.Flow

class ObserveSalesUseCase(private val repository: SaleRepository) {
    operator fun invoke(): Flow<List<Sale>> = repository.observeSales()
}

class ObserveDeletedSalesUseCase(private val repository: SaleRepository) {
    operator fun invoke(): Flow<List<Sale>> = repository.observeDeletedSales()
}

class GetSaleUseCase(private val repository: SaleRepository) {
    suspend operator fun invoke(id: Long): Sale? = repository.getSale(id)
}

class AddSaleUseCase(private val repository: SaleRepository) {
    suspend operator fun invoke(sale: Sale): Result<Long> = runCatching {
        validate(sale)
        repository.addSale(sale)
    }

    private fun validate(sale: Sale) {
        require(sale.customerName.isNotBlank()) { "Customer name is required" }
        require(sale.itemsDescription.isNotBlank()) { "Items description is required" }
        require(sale.sellingPrice > 0L) { "Selling price must be greater than zero" }
        require(sale.totalCost >= 0L) { "Cost cannot be negative" }
        require(sale.receivedAmount >= 0L) { "Received amount cannot be negative" }
        require(sale.receivedAmount <= sale.sellingPrice) { "Received cannot exceed selling price" }
    }
}

class UpdateSaleUseCase(private val repository: SaleRepository) {
    suspend operator fun invoke(sale: Sale): Result<Unit> = runCatching {
        require(sale.id > 0L) { "Invalid sale id" }
        require(sale.customerName.isNotBlank()) { "Customer name is required" }
        require(sale.itemsDescription.isNotBlank()) { "Items description is required" }
        require(sale.sellingPrice > 0L) { "Selling price must be greater than zero" }
        require(sale.totalCost >= 0L) { "Cost cannot be negative" }
        require(sale.receivedAmount >= 0L) { "Received amount cannot be negative" }
        require(sale.receivedAmount <= sale.sellingPrice) { "Received cannot exceed selling price" }
        repository.updateSale(sale)
    }
}

class DeleteSaleUseCase(private val repository: SaleRepository) {
    suspend operator fun invoke(id: Long) = repository.softDeleteSale(id)
}

class RecoverSaleUseCase(private val repository: SaleRepository) {
    suspend operator fun invoke(id: Long) = repository.recoverSale(id)
}

class MarkSaleDoneUseCase(private val repository: SaleRepository) {
    suspend operator fun invoke(id: Long) = repository.markSaleDone(id)
}
