package com.app.scamsenseai.data.remote.dto

import com.google.gson.annotations.SerializedName

data class JobAnalysisDto(
    @SerializedName("riskLevel")
    val riskLevel: String,

    @SerializedName("riskScore")
    val riskScore: Int,

    @SerializedName("scamType")
    val scamType: String?,

    @SerializedName("summary")
    val summary: String,

    @SerializedName("detectedIndicators")
    val detectedIndicators: List<String>?,

    @SerializedName("verificationSteps")
    val verificationSteps: List<String>?,

    @SerializedName("recommendedAction")
    val recommendedAction: String?
)
