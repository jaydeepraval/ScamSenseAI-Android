package com.app.scamsenseai.data.remote.dto

import com.google.gson.annotations.SerializedName

data class UrlAnalysisDto(
    @SerializedName("riskLevel")
    val riskLevel: String,

    @SerializedName("riskScore")
    val riskScore: Int,

    @SerializedName("category")
    val category: String?,

    @SerializedName("summary")
    val summary: String,

    @SerializedName("detectedIndicators")
    val detectedIndicators: List<String>?,

    @SerializedName("recommendedAction")
    val recommendedAction: String?
)
