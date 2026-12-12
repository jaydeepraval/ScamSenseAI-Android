
package com.app.scamsenseai.data.remote.ai

object GeminiModelConfig {

    const val PRIMARY_MODEL = "gemini-3.8-flash"

    // Existing model from your current implementation.
    const val FALLBACK_MODEL = "gemini-3.5-flash-lite"

    const val MAX_RETRIES = 2
    const val INITIAL_DELAY_MS = 1_000L
    const val MAX_DELAY_MS = 4_000L

    fun getModels(): List<String> {
        return listOf(
            PRIMARY_MODEL,
            FALLBACK_MODEL
        ).distinct()
    }
}
