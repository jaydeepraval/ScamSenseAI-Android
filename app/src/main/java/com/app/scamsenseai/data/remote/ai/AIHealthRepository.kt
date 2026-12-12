package com.app.scamsenseai.data.remote.ai

import com.app.scamsenseai.data.remote.datasource.GeminiRemoteDataSource
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AIHealthRepository @Inject constructor(
    private val remoteDataSource: GeminiRemoteDataSource
) {

    suspend fun checkHealth(): List<AIHealthCheckResult> {
        return remoteDataSource.checkGeminiHealth()
    }
}