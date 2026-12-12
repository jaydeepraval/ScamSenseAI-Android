package com.app.scamsenseai.data.di

import com.app.scamsenseai.data.repository.JobAnalysisRepositoryImpl
import com.app.scamsenseai.domain.repository.JobAnalysisRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class JobAnalysisModule {

    @Binds
    @Singleton
    abstract fun bindJobAnalysisRepository(
        implementation: JobAnalysisRepositoryImpl
    ): JobAnalysisRepository
}
