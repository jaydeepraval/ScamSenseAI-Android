
package com.app.scamsenseai.data.di

import android.content.Context
import androidx.room.Room
import com.app.scamsenseai.data.local.dao.ScanHistoryDao
import com.app.scamsenseai.data.local.database.ScamSenseDatabase
import com.app.scamsenseai.data.local.database.MIGRATION_1_2
import com.app.scamsenseai.data.local.ai.dao.AIHealthDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideScamSenseDatabase(
        @ApplicationContext context: Context
    ): ScamSenseDatabase {

        return Room.databaseBuilder(
            context,
            ScamSenseDatabase::class.java,
            ScamSenseDatabase.DATABASE_NAME
        )
            .addMigrations(MIGRATION_1_2)
            .build()
    }

    @Provides
    @Singleton
    fun provideScanHistoryDao(
        database: ScamSenseDatabase
    ): ScanHistoryDao {
        return database.scanHistoryDao()
    }

    @Provides
    @Singleton
    fun provideAIHealthDao(
        database: ScamSenseDatabase
    ): AIHealthDao {
        return database.aiHealthDao()
    }
}
