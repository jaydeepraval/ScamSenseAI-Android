
package com.app.scamsenseai.data.remote.dto

import com.google.gson.annotations.SerializedName

data class GeminiGenerateRequest(
    @SerializedName("contents")
    val contents: List<GeminiContent>,

    @SerializedName("generationConfig")
    val generationConfig: GeminiGenerationConfig
)

data class GeminiContent(
    @SerializedName("role")
    val role: String = "user",

    @SerializedName("parts")
    val parts: List<GeminiPart>
)

data class GeminiPart(
    @SerializedName("text")
    val text: String
)

data class GeminiGenerationConfig(
    @SerializedName("temperature")
    val temperature: Double = 0.1,

    @SerializedName("responseMimeType")
    val responseMimeType: String = "application/json",

    @SerializedName("maxOutputTokens")
    val maxOutputTokens: Int = 2048
)
