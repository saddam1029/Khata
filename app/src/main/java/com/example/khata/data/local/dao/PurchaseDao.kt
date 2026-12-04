package com.example.khata.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.khata.data.local.entity.PurchaseEntity
import com.example.khata.data.local.entity.PurchaseItemEntity
import com.example.khata.data.local.entity.PurchaseWithItems
import kotlinx.coroutines.flow.Flow

@Dao
interface PurchaseDao {

    @Transaction
    @Query("SELECT * FROM purchases WHERE isDeleted = 0 ORDER BY createdAt DESC")
    fun observeActiveWithItems(): Flow<List<PurchaseWithItems>>

    @Transaction
    @Query("SELECT * FROM purchases WHERE isDeleted = 1 ORDER BY deletedAt DESC")
    fun observeDeletedWithItems(): Flow<List<PurchaseWithItems>>

    @Transaction
    @Query("SELECT * FROM purchases WHERE id = :id LIMIT 1")
    suspend fun getByIdWithItems(id: Long): PurchaseWithItems?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertPurchase(purchase: PurchaseEntity): Long

    @Update
    suspend fun updatePurchase(purchase: PurchaseEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertItems(items: List<PurchaseItemEntity>)

    @Query("DELETE FROM purchase_items WHERE purchaseId = :purchaseId")
    suspend fun deleteItemsForPurchase(purchaseId: Long)

    @Query("DELETE FROM purchases WHERE id = :id")
    suspend fun deletePurchaseById(id: Long)

    @Query(
        """
        DELETE FROM purchases
        WHERE isDeleted = 1 AND expiresAt IS NOT NULL AND expiresAt <= :now
        """
    )
    suspend fun purgeExpiredPurchases(now: Long): Int

    @Query(
        """
        DELETE FROM purchase_items
        WHERE purchaseId NOT IN (SELECT id FROM purchases)
        """
    )
    suspend fun purgeOrphanItems()

    @Query("SELECT COUNT(*) FROM purchases")
    suspend fun count(): Int

    @Query(
        """
        SELECT COALESCE(SUM(pi.totalPrice), 0)
        FROM purchase_items pi
        INNER JOIN purchases p ON p.id = pi.purchaseId
        WHERE p.isDeleted = 0
        """
    )
    fun observeTotalPurchases(): Flow<Long>

    @Transaction
    @Query("SELECT * FROM purchases WHERE isDeleted = 0 ORDER BY createdAt DESC")
    suspend fun getAllActiveWithItems(): List<PurchaseWithItems>

    @Transaction
    suspend fun upsertPurchaseWithItems(
        purchase: PurchaseEntity,
        items: List<PurchaseItemEntity>,
        isUpdate: Boolean
    ): Long {
        val purchaseId = if (isUpdate) {
            updatePurchase(purchase)
            purchase.id
        } else {
            insertPurchase(purchase)
        }
        if (isUpdate) {
            deleteItemsForPurchase(purchaseId)
        }
        if (items.isNotEmpty()) {
            insertItems(items.map { it.copy(id = 0L, purchaseId = purchaseId) })
        }
        return purchaseId
    }

    @Transaction
    suspend fun permanentlyDeletePurchase(id: Long) {
        deleteItemsForPurchase(id)
        deletePurchaseById(id)
    }

    @Transaction
    suspend fun purgeExpired(now: Long) {
        // Cascade FK handles items when purchase rows are deleted if CASCADE is set;
        // still delete items explicitly then purchases for safety across SQLite configs.
        val expiredIds = getExpiredDeletedIds(now)
        expiredIds.forEach { permanentlyDeletePurchase(it) }
    }

    @Query(
        """
        SELECT id FROM purchases
        WHERE isDeleted = 1 AND expiresAt IS NOT NULL AND expiresAt <= :now
        """
    )
    suspend fun getExpiredDeletedIds(now: Long): List<Long>
}
