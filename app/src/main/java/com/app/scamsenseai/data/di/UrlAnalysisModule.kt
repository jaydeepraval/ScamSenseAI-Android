package com.app.scamsenseai.data.di

import com.app.scamsenseai.data.repository.UrlAnalysisRepositoryImpl
import com.app.scamsenseai.domain.repository.UrlAnalysisRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class UrlAnalysisModule {

    @Binds
    @Singleton
    abstract fun bindUrlAnalysisRepository(
        implementation: UrlAnalysisRepositoryImpl
    ): UrlAnalysisRepository
}
