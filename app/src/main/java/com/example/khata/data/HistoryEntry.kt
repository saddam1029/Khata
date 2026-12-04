package com.example.khata.data

enum class HistoryType {
    SALE,
    PURCHASE
}

data class HistoryEntry(
    val id: String,
    val type: HistoryType,
    val title: String,
    val dateMillis: Long,
    val amount: Double,
    val statusLabel: String,
    val sourceId: Long
)
