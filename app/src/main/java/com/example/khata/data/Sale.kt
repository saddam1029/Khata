package com.example.khata.data

data class Sale(
    val id: Long,
    val customerName: String,
    val itemsDescription: String,
    val totalCost: Double,
    val sellingPrice: Double,
    val receivedAmount: Double,
    val dateMillis: Long,
    val markedAsDone: Boolean = false
) {
    val remainingAmount: Double
        get() = (sellingPrice - receivedAmount).coerceAtLeast(0.0)

    val profit: Double
        get() = sellingPrice - totalCost

    val isPending: Boolean
        get() = remainingAmount > 0.0 && !markedAsDone

    val isClear: Boolean
        get() = !isPending
}
