package com.app.scamsenseai.data.di

import com.app.scamsenseai.data.repository.TrendingRepositoryImpl
import com.app.scamsenseai.domain.repository.TrendingRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class TrendingModule {

    @Binds
    @Singleton
    abstract fun bindTrendingRepository(
        implementation: TrendingRepositoryImpl
    ): TrendingRepository
}
