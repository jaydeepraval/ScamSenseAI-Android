
package com.app.scamsenseai.data.local.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {

    override fun migrate(db: SupportSQLiteDatabase) {

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS ai_health_errors (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                code TEXT NOT NULL,
                message TEXT NOT NULL,
                timestamp INTEGER NOT NULL,
                model TEXT NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS ai_model_health (
                modelName TEXT NOT NULL PRIMARY KEY,
                totalRequests INTEGER NOT NULL,
                successfulRequests INTEGER NOT NULL,
                failedRequests INTEGER NOT NULL,
                consecutiveFailures INTEGER NOT NULL,
                lastLatencyMs INTEGER,
                averageLatencyMs INTEGER NOT NULL,
                lastSuccessAt INTEGER,
                lastFailureAt INTEGER,
                lastErrorCode TEXT,
                lastCheckedAt INTEGER,
                isAvailable INTEGER
            )
            """.trimIndent()
        )
    }
}
