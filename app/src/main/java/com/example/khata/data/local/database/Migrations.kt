package com.example.khata.data.local.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Room migrations — never use destructive fallback.
 * v1 → v2: soft-delete / trash fields for sales and purchases.
 */
object Migrations {

    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "ALTER TABLE sales ADD COLUMN isDeleted INTEGER NOT NULL DEFAULT 0"
            )
            db.execSQL("ALTER TABLE sales ADD COLUMN deletedAt INTEGER")
            db.execSQL("ALTER TABLE sales ADD COLUMN expiresAt INTEGER")
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_sales_isDeleted` ON `sales` (`isDeleted`)"
            )

            db.execSQL(
                "ALTER TABLE purchases ADD COLUMN isDeleted INTEGER NOT NULL DEFAULT 0"
            )
            db.execSQL("ALTER TABLE purchases ADD COLUMN deletedAt INTEGER")
            db.execSQL("ALTER TABLE purchases ADD COLUMN expiresAt INTEGER")
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_purchases_isDeleted` ON `purchases` (`isDeleted`)"
            )
        }
    }
}
