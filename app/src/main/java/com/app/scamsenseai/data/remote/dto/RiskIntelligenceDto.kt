package com.app.scamsenseai.data.remote.dto

import com.google.gson.annotations.SerializedName

data class RiskIntelligenceDto(
    @SerializedName("topic")
    val topic: String?,

    @SerializedName("threatCategory")
    val threatCategory: String?,

    @SerializedName("riskImpactLevel")
    val riskImpactLevel: String?,

    @SerializedName("summary")
    val summary: String,

    @SerializedName("tacticBreakdown")
    val tacticBreakdown: String?,

    @SerializedName("keyIndicators")
    val keyIndicators: List<String>?,

    @SerializedName("protectionSteps")
    val protectionSteps: List<String>?,

    @SerializedName("emergencyAction")
    val emergencyAction: String?
)
