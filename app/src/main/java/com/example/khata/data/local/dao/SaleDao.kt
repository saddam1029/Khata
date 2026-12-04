package com.example.khata.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.khata.data.local.entity.SaleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SaleDao {

    @Query("SELECT * FROM sales WHERE isDeleted = 0 ORDER BY createdAt DESC")
    fun observeActive(): Flow<List<SaleEntity>>

    @Query("SELECT * FROM sales WHERE isDeleted = 1 ORDER BY deletedAt DESC")
    fun observeDeleted(): Flow<List<SaleEntity>>

    @Query("SELECT * FROM sales WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): SaleEntity?

    @Query("SELECT * FROM sales WHERE id = :id AND isDeleted = 0 LIMIT 1")
    fun observeActiveById(id: Long): Flow<SaleEntity?>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(sale: SaleEntity): Long

    @Update
    suspend fun update(sale: SaleEntity)

    @Query("DELETE FROM sales WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM sales WHERE isDeleted = 1 AND expiresAt IS NOT NULL AND expiresAt <= :now")
    suspend fun purgeExpired(now: Long): Int

    @Query("SELECT COUNT(*) FROM sales")
    suspend fun count(): Int

    @Query("SELECT COALESCE(SUM(sellingPrice), 0) FROM sales WHERE isDeleted = 0")
    fun observeTotalSales(): Flow<Long>

    @Query("SELECT COALESCE(SUM(receivedAmount), 0) FROM sales WHERE isDeleted = 0")
    fun observeTotalReceived(): Flow<Long>

    @Query("SELECT COALESCE(SUM(remainingAmount), 0) FROM sales WHERE isDeleted = 0")
    fun observeTotalPending(): Flow<Long>

    @Query("SELECT COALESCE(SUM(profit), 0) FROM sales WHERE isDeleted = 0")
    fun observeTotalProfit(): Flow<Long>

    @Query("SELECT COALESCE(SUM(totalCost), 0) FROM sales WHERE isDeleted = 0")
    suspend fun getTotalCost(): Long

    @Query("SELECT * FROM sales WHERE isDeleted = 0 ORDER BY createdAt DESC")
    suspend fun getAllActive(): List<SaleEntity>
}
