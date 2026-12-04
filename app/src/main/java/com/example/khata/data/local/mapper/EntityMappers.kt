package com.example.khata.data.local.mapper

import com.example.khata.data.local.entity.PurchaseEntity
import com.example.khata.data.local.entity.PurchaseItemEntity
import com.example.khata.data.local.entity.PurchaseWithItems
import com.example.khata.data.local.entity.SaleEntity
import com.example.khata.domain.model.Purchase
import com.example.khata.domain.model.PurchaseItem
import com.example.khata.domain.model.Sale

fun SaleEntity.toDomain(): Sale = Sale(
    id = id,
    customerName = customerName,
    itemsDescription = itemsDescription,
    totalCost = totalCost,
    sellingPrice = sellingPrice,
    receivedAmount = receivedAmount,
    remainingAmount = remainingAmount,
    profit = profit,
    createdAt = createdAt,
    updatedAt = updatedAt,
    isManuallyCompleted = isManuallyCompleted,
    isDeleted = isDeleted,
    deletedAt = deletedAt,
    expiresAt = expiresAt
)

fun Sale.toEntity(): SaleEntity = SaleEntity(
    id = id,
    customerName = customerName,
    itemsDescription = itemsDescription,
    totalCost = totalCost,
    sellingPrice = sellingPrice,
    receivedAmount = receivedAmount,
    remainingAmount = remainingAmount,
    profit = profit,
    createdAt = createdAt,
    updatedAt = updatedAt,
    isManuallyCompleted = isManuallyCompleted,
    isDeleted = isDeleted,
    deletedAt = deletedAt,
    expiresAt = expiresAt
)

fun PurchaseItemEntity.toDomain(): PurchaseItem = PurchaseItem(
    id = id,
    purchaseId = purchaseId,
    name = name,
    quantity = quantity,
    totalPrice = totalPrice
)

fun PurchaseItem.toEntity(purchaseId: Long): PurchaseItemEntity = PurchaseItemEntity(
    id = if (id > 0L) id else 0L,
    purchaseId = purchaseId,
    name = name,
    quantity = quantity,
    totalPrice = totalPrice
)

fun PurchaseWithItems.toDomain(): Purchase = Purchase(
    id = purchase.id,
    title = purchase.title,
    createdAt = purchase.createdAt,
    updatedAt = purchase.updatedAt,
    items = items.map { it.toDomain() },
    isDeleted = purchase.isDeleted,
    deletedAt = purchase.deletedAt,
    expiresAt = purchase.expiresAt
)

fun Purchase.toEntity(): PurchaseEntity = PurchaseEntity(
    id = id,
    title = title,
    createdAt = createdAt,
    updatedAt = updatedAt,
    isDeleted = isDeleted,
    deletedAt = deletedAt,
    expiresAt = expiresAt
)
