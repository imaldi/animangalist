package com.imaldi.animangalist.core.data.source.remote.response

import com.google.gson.annotations.SerializedName

data class AniListPageResponse(
    @SerializedName("data")
    val data: PageDataResponse? = null
)

data class PageDataResponse(
    @SerializedName("Page")
    val page: MediaPageResponse? = null
)

data class MediaPageResponse(
    @SerializedName("media")
    val media: List<CatalogItemResponse>? = null
)

data class AniListDetailResponse(
    @SerializedName("data")
    val data: MediaDetailDataResponse? = null
)

data class MediaDetailDataResponse(
    @SerializedName("Media")
    val media: CatalogItemResponse? = null
)

data class CatalogItemResponse(
    @SerializedName("id")
    val id: Int? = null,
    @SerializedName("title")
    val title: TitleResponse? = null,
    @SerializedName("coverImage")
    val coverImage: CoverImageResponse? = null,
    @SerializedName("format")
    val format: String? = null,
    @SerializedName("averageScore")
    val averageScore: Int? = null,
    @SerializedName("rankings")
    val rankings: List<RankingResponse>? = null,
    @SerializedName("status")
    val status: String? = null,
    @SerializedName("episodes")
    val episodes: Int? = null,
    @SerializedName("chapters")
    val chapters: Int? = null,
    @SerializedName("volumes")
    val volumes: Int? = null,
    @SerializedName("description")
    val description: String? = null,
    @SerializedName("genres")
    val genres: List<String>? = null,
    @SerializedName("studios")
    val studios: StudioConnectionResponse? = null,
    @SerializedName("staff")
    val staff: StaffConnectionResponse? = null
)

data class TitleResponse(
    @SerializedName("romaji")
    val romaji: String? = null,
    @SerializedName("english")
    val english: String? = null,
    @SerializedName("native")
    val native: String? = null
)

data class CoverImageResponse(
    @SerializedName("large")
    val large: String? = null,
    @SerializedName("extraLarge")
    val extraLarge: String? = null
)

data class RankingResponse(
    @SerializedName("rank")
    val rank: Int? = null,
    @SerializedName("type")
    val type: String? = null,
    @SerializedName("allTime")
    val allTime: Boolean? = null
)

data class StudioConnectionResponse(
    @SerializedName("nodes")
    val nodes: List<StudioNodeResponse>? = null
)

data class StudioNodeResponse(
    @SerializedName("name")
    val name: String? = null
)

data class StaffConnectionResponse(
    @SerializedName("nodes")
    val nodes: List<StaffNodeResponse>? = null
)

data class StaffNodeResponse(
    @SerializedName("name")
    val name: StaffNameResponse? = null
)

data class StaffNameResponse(
    @SerializedName("full")
    val full: String? = null
)
