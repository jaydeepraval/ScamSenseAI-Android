
package com.app.scamsenseai.data.di

import com.app.scamsenseai.data.repository.MessageAnalysisRepositoryImpl
import com.app.scamsenseai.domain.repository.MessageAnalysisRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class MessageAnalysisModule {

    @Binds
    @Singleton
    abstract fun bindMessageAnalysisRepository(
        implementation: MessageAnalysisRepositoryImpl
    ): MessageAnalysisRepository
}
