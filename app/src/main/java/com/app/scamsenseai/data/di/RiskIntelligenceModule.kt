package com.app.scamsenseai.data.di

import com.app.scamsenseai.data.repository.RiskIntelligenceRepositoryImpl
import com.app.scamsenseai.domain.repository.RiskIntelligenceRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RiskIntelligenceModule {

    @Binds
    @Singleton
    abstract fun bindRiskIntelligenceRepository(
        implementation: RiskIntelligenceRepositoryImpl
    ): RiskIntelligenceRepository
}
