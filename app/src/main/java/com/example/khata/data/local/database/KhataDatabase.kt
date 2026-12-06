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

@Database(
    entities = [
        SaleEntity::class,
        PurchaseEntity::class,
        PurchaseItemEntity::class
    ],
    version = 2,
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
                .addMigrations(Migrations.MIGRATION_1_2)
                .build()
        }
    }
}
