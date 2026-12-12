
package com.app.scamsenseai.data.remote.ai

import kotlinx.coroutines.delay
import kotlinx.coroutines.CancellationException
import kotlin.random.Random
import kotlin.time.Duration.Companion.milliseconds

object RetryPolicy {

    fun isRetryable(statusCode: Int): Boolean {
        return statusCode == 408 ||
                statusCode == 429 ||
                statusCode in 500..599
    }

  /*  suspend fun waitBeforeRetry(attempt: Int) {
        val exponentialDelay =
            GeminiModelConfig.INITIAL_DELAY_MS *
                    (1L shl attempt)

        val delayMs = minOf(
            exponentialDelay,
            GeminiModelConfig.MAX_RETRIES
        )

        val jitter = Random.nextLong(0, 500)

        delay((delayMs + jitter).milliseconds)
    }*/
}
