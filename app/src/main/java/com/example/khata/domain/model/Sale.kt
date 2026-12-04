package com.example.khata.domain.model

data class Sale(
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
    val isManuallyCompleted: Boolean = false
) {
    /** Pending = unpaid and not manually completed. */
    val isPending: Boolean
        get() = remainingAmount > 0L && !isManuallyCompleted

    /** Clear = fully paid or manually marked done. */
    val isClear: Boolean
        get() = !isPending

    companion object {
        fun calculateRemaining(sellingPrice: Long, receivedAmount: Long): Long =
            (sellingPrice - receivedAmount).coerceAtLeast(0L)

        fun calculateProfit(sellingPrice: Long, totalCost: Long): Long =
            sellingPrice - totalCost
    }
}
