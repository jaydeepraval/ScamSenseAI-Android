package com.app.scamsenseai.data.remote.dto

import com.google.gson.annotations.SerializedName

data class TrendingBriefingDto(
    @SerializedName("headline")
    val headline: String,

    @SerializedName("keyTakeaway")
    val keyTakeaway: String,

    @SerializedName("emergingPatterns")
    val emergingPatterns: List<String>?
)
