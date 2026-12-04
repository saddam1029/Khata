package com.example.khata.data

data class PurchaseItem(
    val id: Long,
    val name: String,
    val quantity: Int,
    val totalPrice: Double
)

data class Purchase(
    val id: Long,
    val title: String,
    val dateMillis: Long,
    val items: List<PurchaseItem>
) {
    val totalAmount: Double
        get() = items.sumOf { it.totalPrice }

    val totalQuantity: Int
        get() = items.sumOf { it.quantity }

    val itemCount: Int
        get() = items.size

    val itemsSummary: String
        get() = items.joinToString(separator = "\n") { item ->
            "${item.name} – ${item.quantity} pieces – Rs. ${formatWhole(item.totalPrice)}"
        }

    companion object {
        private fun formatWhole(amount: Double): String {
            return "%,d".format(amount.toLong())
        }
    }
}
