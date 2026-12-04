package com.example.khata.domain.model

import java.util.concurrent.TimeUnit
import kotlin.math.ceil
import kotlin.math.max

object TrashPolicy {
    const val RETENTION_DAYS = 30

    fun expiresAt(deletedAt: Long): Long =
        deletedAt + TimeUnit.DAYS.toMillis(RETENTION_DAYS.toLong())

    fun remainingDays(expiresAt: Long, now: Long = System.currentTimeMillis()): Int {
        val remainingMs = expiresAt - now
        if (remainingMs <= 0L) return 0
        return max(1, ceil(remainingMs / TimeUnit.DAYS.toMillis(1).toDouble()).toInt())
    }
}
