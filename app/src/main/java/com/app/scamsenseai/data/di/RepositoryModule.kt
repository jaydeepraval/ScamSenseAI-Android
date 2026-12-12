package com.app.scamsenseai.data.di

import com.app.scamsenseai.data.repository.ScanHistoryRepositoryImpl
import com.app.scamsenseai.domain.repository.ScanHistoryRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindScanHistoryRepository(
        implementation: ScanHistoryRepositoryImpl
    ): ScanHistoryRepository
}