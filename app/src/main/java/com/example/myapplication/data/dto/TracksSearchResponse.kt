package com.example.myapplication.data.dto

import com.google.gson.annotations.SerializedName

data class TracksSearchResponse(
    @SerializedName("resultCount") val resultCount: Int,
    @SerializedName("results") val results: List<TrackDto>
) : BaseResponse()