
package com.app.scamsenseai.data.remote.ai

class GeminiApiException(
    val statusCode: Int,
    message: String
) : Exception(message) {

    // Retry transient server and rate-limit errors.
    fun isRetryable(): Boolean {
        return statusCode == 408 ||
                statusCode == 429 ||
                statusCode in 500..599
    }

    // A missing/unsupported model can use the configured fallback.
    fun allowsFallback(): Boolean {
        return statusCode == 404 || isRetryable()
    }
}
