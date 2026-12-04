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

    @Query("SELECT * FROM sales ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<SaleEntity>>

    @Query("SELECT * FROM sales WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): SaleEntity?

    @Query("SELECT * FROM sales WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<SaleEntity?>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(sale: SaleEntity): Long

    @Update
    suspend fun update(sale: SaleEntity)

    @Query("DELETE FROM sales WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT COUNT(*) FROM sales")
    suspend fun count(): Int

    @Query(
        """
        SELECT COALESCE(SUM(sellingPrice), 0) FROM sales
        """
    )
    fun observeTotalSales(): Flow<Long>

    @Query(
        """
        SELECT COALESCE(SUM(receivedAmount), 0) FROM sales
        """
    )
    fun observeTotalReceived(): Flow<Long>

    @Query(
        """
        SELECT COALESCE(SUM(remainingAmount), 0) FROM sales
        """
    )
    fun observeTotalPending(): Flow<Long>

    @Query(
        """
        SELECT COALESCE(SUM(profit), 0) FROM sales
        """
    )
    fun observeTotalProfit(): Flow<Long>
}
