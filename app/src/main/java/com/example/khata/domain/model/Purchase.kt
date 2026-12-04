package com.example.khata.domain.model

data class PurchaseItem(
    val id: Long = 0L,
    val purchaseId: Long = 0L,
    val name: String,
    val quantity: Int,
    val totalPrice: Long
)

data class Purchase(
    val id: Long = 0L,
    val title: String,
    val createdAt: Long,
    val updatedAt: Long,
    val items: List<PurchaseItem>,
    val isDeleted: Boolean = false,
    val deletedAt: Long? = null,
    val expiresAt: Long? = null
) {
    val totalAmount: Long
        get() = items.sumOf { it.totalPrice }

    val totalQuantity: Int
        get() = items.sumOf { it.quantity }

    val itemCount: Int
        get() = items.size

    val itemsSummary: String
        get() = items.joinToString(separator = "\n") { item ->
            "${item.name} – ${item.quantity} pieces – Rs. ${"%,d".format(item.totalPrice)}"
        }
}
