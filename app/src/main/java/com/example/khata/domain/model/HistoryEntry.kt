package com.example.khata.domain.model

enum class HistoryType {
    SALE,
    PURCHASE
}

data class HistoryEntry(
    val id: String,
    val type: HistoryType,
    val title: String,
    val dateMillis: Long,
    val amount: Long,
    val statusLabel: String,
    val sourceId: Long
)
