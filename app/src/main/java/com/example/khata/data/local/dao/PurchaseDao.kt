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
    @Query("SELECT * FROM purchases ORDER BY createdAt DESC")
    fun observeAllWithItems(): Flow<List<PurchaseWithItems>>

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

    @Query("SELECT COUNT(*) FROM purchases")
    suspend fun count(): Int

    @Query(
        """
        SELECT COALESCE(SUM(totalPrice), 0) FROM purchase_items
        """
    )
    fun observeTotalPurchases(): Flow<Long>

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
    suspend fun deletePurchaseCascade(id: Long) {
        deleteItemsForPurchase(id)
        deletePurchaseById(id)
    }
}
