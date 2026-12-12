
package com.app.scamsenseai.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.app.scamsenseai.data.local.dao.ScanHistoryDao
import com.app.scamsenseai.data.local.entity.ScanHistoryEntity
import com.app.scamsenseai.data.local.ai.dao.AIHealthDao
import com.app.scamsenseai.data.local.ai.entity.AIHealthErrorEntity
import com.app.scamsenseai.data.local.ai.entity.AIModelHealthEntity

@Database(
    entities = [
        ScanHistoryEntity::class,
        AIHealthErrorEntity::class,
        AIModelHealthEntity::class
    ],
    version = 2,
    exportSchema = true
)
abstract class ScamSenseDatabase : RoomDatabase() {

    abstract fun scanHistoryDao(): ScanHistoryDao

    abstract fun aiHealthDao(): AIHealthDao

    companion object {
        const val DATABASE_NAME = "scamsense_database"
    }
}
