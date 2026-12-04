package com.example.khata.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "sales",
    indices = [
        Index(value = ["createdAt"]),
        Index(value = ["remainingAmount"]),
        Index(value = ["isManuallyCompleted"]),
        Index(value = ["customerName"]),
        Index(value = ["isDeleted"])
    ]
)
data class SaleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val customerName: String,
    val itemsDescription: String,
    val totalCost: Long,
    val sellingPrice: Long,
    val receivedAmount: Long,
    val remainingAmount: Long,
    val profit: Long,
    val createdAt: Long,
    val updatedAt: Long,
    val isManuallyCompleted: Boolean = false,
    val isDeleted: Boolean = false,
    val deletedAt: Long? = null,
    val expiresAt: Long? = null
)
