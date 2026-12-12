
package com.app.scamsenseai.core.di

import com.app.scamsenseai.core.network.GeminiApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object GeminiNetworkModule {

    @Provides
    @Singleton
    fun provideGeminiRetrofit(): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://generativelanguage.googleapis.com/")
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()
    }

    @Provides
    @Singleton
    fun provideGeminiApiService(
        retrofit: Retrofit
    ): GeminiApiService {
        return retrofit.create(
            GeminiApiService::class.java
        )
    }
}
