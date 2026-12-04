package com.example.khata.domain.model

enum class DeletedRecordType {
    SALE,
    PURCHASE
}

data class DeletedItem(
    val id: String,
    val type: DeletedRecordType,
    val sourceId: Long,
    val title: String,
    val amount: Long,
    val deletedAt: Long,
    val expiresAt: Long
) {
    fun remainingDays(now: Long = System.currentTimeMillis()): Int =
        TrashPolicy.remainingDays(expiresAt, now)
}
