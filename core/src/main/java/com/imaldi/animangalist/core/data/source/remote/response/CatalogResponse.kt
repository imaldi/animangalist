package com.imaldi.animangalist.core.data.source.remote.response

import com.google.gson.annotations.SerializedName

data class CatalogListResponse(
    @SerializedName("data")
    val data: List<CatalogItemResponse>? = null
)

data class CatalogDetailResponse(
    @SerializedName("data")
    val data: CatalogItemResponse? = null
)

data class CatalogItemResponse(
    @SerializedName("mal_id")
    val malId: Int? = null,
    @SerializedName("title")
    val title: String? = null,
    @SerializedName("title_japanese")
    val titleJapanese: String? = null,
    @SerializedName("images")
    val images: ImagesResponse? = null,
    @SerializedName("type")
    val type: String? = null,
    @SerializedName("score")
    val score: Double? = null,
    @SerializedName("rank")
    val rank: Int? = null,
    @SerializedName("status")
    val status: String? = null,
    @SerializedName("episodes")
    val episodes: Int? = null,
    @SerializedName("chapters")
    val chapters: Int? = null,
    @SerializedName("volumes")
    val volumes: Int? = null,
    @SerializedName("synopsis")
    val synopsis: String? = null,
    @SerializedName("genres")
    val genres: List<NameResponse>? = null,
    @SerializedName("studios")
    val studios: List<NameResponse>? = null,
    @SerializedName("authors")
    val authors: List<NameResponse>? = null
)

data class ImagesResponse(
    @SerializedName("jpg")
    val jpg: ImageUrlResponse? = null,
    @SerializedName("webp")
    val webp: ImageUrlResponse? = null
)

data class ImageUrlResponse(
    @SerializedName("image_url")
    val imageUrl: String? = null,
    @SerializedName("large_image_url")
    val largeImageUrl: String? = null
)

data class NameResponse(
    @SerializedName("name")
    val name: String? = null
)
