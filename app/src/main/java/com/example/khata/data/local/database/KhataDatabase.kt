package com.example.khata.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.khata.data.local.dao.PurchaseDao
import com.example.khata.data.local.dao.SaleDao
import com.example.khata.data.local.entity.PurchaseEntity
import com.example.khata.data.local.entity.PurchaseItemEntity
import com.example.khata.data.local.entity.SaleEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar
@Database(
    entities = [
        SaleEntity::class,
        PurchaseEntity::class,
        PurchaseItemEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class KhataDatabase : RoomDatabase() {

    abstract fun saleDao(): SaleDao
    abstract fun purchaseDao(): PurchaseDao

    companion object {
        private const val DB_NAME = "khata.db"
        @Volatile
        private var instance: KhataDatabase? = null

        fun getInstance(context: Context): KhataDatabase {
            return instance ?: synchronized(this) {
                instance ?: build(context.applicationContext).also { instance = it }
            }
        }

        private fun build(context: Context): KhataDatabase {
            return Room.databaseBuilder(context, KhataDatabase::class.java, DB_NAME)
                // Future schema changes must add Migration objects here — no destructive fallback.
                .build()
        }

        suspend fun seedIfEmpty(database: KhataDatabase) {
            if (database.saleDao().count() > 0 || database.purchaseDao().count() > 0) return

            fun daysAgo(days: Int): Long {
                val c = Calendar.getInstance()
                c.add(Calendar.DAY_OF_YEAR, -days)
                return c.timeInMillis
            }

            val now = System.currentTimeMillis()
            database.saleDao().insert(
                SaleEntity(
                    customerName = "Ayesha",
                    itemsDescription = "Embroidered lawn suit",
                    totalCost = 5_000L,
                    sellingPrice = 8_000L,
                    receivedAmount = 5_000L,
                    remainingAmount = 3_000L,
                    profit = 3_000L,
                    createdAt = daysAgo(1),
                    updatedAt = now,
                    isManuallyCompleted = false
                )
            )
            database.saleDao().insert(
                SaleEntity(
                    customerName = "Fatima",
                    itemsDescription = "Khaddar 3-piece suit",
                    totalCost = 8_000L,
                    sellingPrice = 12_000L,
                    receivedAmount = 12_000L,
                    remainingAmount = 0L,
                    profit = 4_000L,
                    createdAt = daysAgo(2),
                    updatedAt = now,
                    isManuallyCompleted = false
                )
            )
            database.saleDao().insert(
                SaleEntity(
                    customerName = "Sana",
                    itemsDescription = "Cotton printed dress",
                    totalCost = 4_500L,
                    sellingPrice = 6_500L,
                    receivedAmount = 2_500L,
                    remainingAmount = 4_000L,
                    profit = 2_000L,
                    createdAt = daysAgo(3),
                    updatedAt = now,
                    isManuallyCompleted = false
                )
            )

            val purchase1Id = database.purchaseDao().insertPurchase(
                PurchaseEntity(
                    title = "Purchase #001",
                    createdAt = daysAgo(4),
                    updatedAt = now
                )
            )
            database.purchaseDao().insertItems(
                listOf(
                    PurchaseItemEntity(
                        purchaseId = purchase1Id,
                        name = "Khaddad Suit",
                        quantity = 10,
                        totalPrice = 23_000L
                    ),
                    PurchaseItemEntity(
                        purchaseId = purchase1Id,
                        name = "Lawn",
                        quantity = 5,
                        totalPrice = 9_000L
                    )
                )
            )

            val purchase2Id = database.purchaseDao().insertPurchase(
                PurchaseEntity(
                    title = "Purchase #002",
                    createdAt = daysAgo(6),
                    updatedAt = now
                )
            )
            database.purchaseDao().insertItems(
                listOf(
                    PurchaseItemEntity(
                        purchaseId = purchase2Id,
                        name = "Cotton",
                        quantity = 8,
                        totalPrice = 16_000L
                    )
                )
            )
        }

        fun seedInBackground(database: KhataDatabase, scope: CoroutineScope) {
            scope.launch(Dispatchers.IO) {
                seedIfEmpty(database)
            }
        }
    }
}
