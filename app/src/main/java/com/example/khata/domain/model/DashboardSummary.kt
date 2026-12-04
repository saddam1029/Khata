package com.example.khata.domain.model

data class DashboardSummary(
    val totalProfit: Long = 0L,
    val totalSales: Long = 0L,
    val receivedAmount: Long = 0L,
    val pendingPayments: Long = 0L,
    val totalPurchases: Long = 0L,
    val recentSales: List<Sale> = emptyList()
)
