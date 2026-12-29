package com.example.movierecommendationsystem

import com.google.gson.annotations.SerializedName

data class WatchProviderResponse(
    @SerializedName("id")
    val id: Int = 0,

    @SerializedName("results")
    val results: Map<String, WatchProviderRegion> = emptyMap()
)

data class WatchProviderRegion(
    @SerializedName("link")
    val link: String? = null,

    @SerializedName("flatrate")
    val flatrate: List<WatchProvider>? = null,

    @SerializedName("rent")
    val rent: List<WatchProvider>? = null,

    @SerializedName("buy")
    val buy: List<WatchProvider>? = null,

    @SerializedName("free")
    val free: List<WatchProvider>? = null,

    @SerializedName("ads")
    val ads: List<WatchProvider>? = null
)

data class WatchProvider(
    @SerializedName("provider_id")
    val providerId: Int = 0,

    @SerializedName("provider_name")
    val providerName: String = "",

    @SerializedName("logo_path")
    val logoPath: String? = null,

    @SerializedName("display_priority")
    val displayPriority: Int = 999
)