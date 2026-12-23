package com.imaldi.animangalist.core.utils

import androidx.core.text.HtmlCompat
import com.imaldi.animangalist.core.data.source.local.entity.CatalogCategoryEntity
import com.imaldi.animangalist.core.data.source.local.entity.CatalogEntity
import com.imaldi.animangalist.core.data.source.remote.response.CatalogItemResponse
import com.imaldi.animangalist.core.domain.model.CatalogItem
import com.imaldi.animangalist.core.domain.model.MediaType

object DataMapper {

    private const val LIST_SEPARATOR = "||"

    fun mapResponsesToEntities(
        responses: List<CatalogItemResponse>,
        mediaType: MediaType
    ): List<CatalogEntity> = responses.mapNotNull { response ->
        val mediaId = response.id ?: return@mapNotNull null
        val imageUrl = response.coverImage?.extraLarge
            ?: response.coverImage?.large
            ?: ""
        val creatorsList = extractCreators(response, mediaType)
        val genresList = response.genres.orEmpty().filter { it.isNotBlank() }
        val count = when (mediaType) {
            MediaType.ANIME -> response.episodes ?: 0
            MediaType.MANGA -> response.chapters ?: 0
        }

        CatalogEntity(
            id = CatalogItem.createId(mediaType, mediaId),
            malId = mediaId,
            mediaType = mediaType.name,
            title = response.title?.english ?: response.title?.romaji ?: "Unknown Title",
            titleJapanese = response.title?.native.orEmpty(),
            imageUrl = imageUrl,
            type = formatMediaFormat(response.format, mediaType),
            score = (response.averageScore ?: 0) / 10.0,
            rank = extractBestRank(response),
            status = formatStatus(response.status),
            episodesOrChapters = count,
            volumes = response.volumes ?: 0,
            synopsis = cleanDescription(response.description),
            genres = genresList.joinToString(LIST_SEPARATOR),
            creators = creatorsList.joinToString(LIST_SEPARATOR),
            isFavorite = false
        )
    }

    fun mapResponsesToCategoryMappings(
        responses: List<CatalogItemResponse>,
        mediaType: MediaType,
        filterTag: String
    ): List<CatalogCategoryEntity> = responses.mapIndexedNotNull { index, response ->
        val mediaId = response.id ?: return@mapIndexedNotNull null
        CatalogCategoryEntity(
            catalogId = CatalogItem.createId(mediaType, mediaId),
            mediaType = mediaType.name,
            filterTag = filterTag,
            position = index
        )
    }

    fun mapEntitiesToDomain(entities: List<CatalogEntity>): List<CatalogItem> =
        entities.map(::mapEntityToDomain)

    fun mapEntityToDomain(entity: CatalogEntity): CatalogItem {
        val mediaType = runCatching { MediaType.valueOf(entity.mediaType) }
            .getOrDefault(MediaType.ANIME)
        return CatalogItem(
            id = entity.id,
            malId = entity.malId,
            mediaType = mediaType,
            title = entity.title,
            titleJapanese = entity.titleJapanese,
            imageUrl = entity.imageUrl,
            type = entity.type,
            score = entity.score,
            rank = entity.rank,
            status = entity.status,
            episodesOrChapters = entity.episodesOrChapters,
            volumes = entity.volumes,
            synopsis = entity.synopsis,
            genres = entity.genres.split(LIST_SEPARATOR).filter { it.isNotBlank() },
            creators = entity.creators.split(LIST_SEPARATOR).filter { it.isNotBlank() },
            isFavorite = entity.isFavorite
        )
    }

    fun mapResponseToDomain(
        response: CatalogItemResponse,
        mediaType: MediaType,
        isFavorite: Boolean = false
    ): CatalogItem {
        val mediaId = response.id ?: 0
        val imageUrl = response.coverImage?.extraLarge
            ?: response.coverImage?.large
            ?: ""
        val creatorsList = extractCreators(response, mediaType)
        val genresList = response.genres.orEmpty().filter { it.isNotBlank() }
        val count = when (mediaType) {
            MediaType.ANIME -> response.episodes ?: 0
            MediaType.MANGA -> response.chapters ?: 0
        }

        return CatalogItem(
            id = CatalogItem.createId(mediaType, mediaId),
            malId = mediaId,
            mediaType = mediaType,
            title = response.title?.english ?: response.title?.romaji ?: "Unknown Title",
            titleJapanese = response.title?.native.orEmpty(),
            imageUrl = imageUrl,
            type = formatMediaFormat(response.format, mediaType),
            score = (response.averageScore ?: 0) / 10.0,
            rank = extractBestRank(response),
            status = formatStatus(response.status),
            episodesOrChapters = count,
            volumes = response.volumes ?: 0,
            synopsis = cleanDescription(response.description),
            genres = genresList,
            creators = creatorsList,
            isFavorite = isFavorite
        )
    }

    fun mapDomainToEntity(domain: CatalogItem): CatalogEntity =
        CatalogEntity(
            id = domain.id,
            malId = domain.malId,
            mediaType = domain.mediaType.name,
            title = domain.title,
            titleJapanese = domain.titleJapanese,
            imageUrl = domain.imageUrl,
            type = domain.type,
            score = domain.score,
            rank = domain.rank,
            status = domain.status,
            episodesOrChapters = domain.episodesOrChapters,
            volumes = domain.volumes,
            synopsis = domain.synopsis,
            genres = domain.genres.joinToString(LIST_SEPARATOR),
            creators = domain.creators.joinToString(LIST_SEPARATOR),
            isFavorite = domain.isFavorite
        )

    private fun extractCreators(response: CatalogItemResponse, mediaType: MediaType): List<String> =
        when (mediaType) {
            MediaType.ANIME -> response.studios?.nodes?.mapNotNull { it.name }.orEmpty()
            MediaType.MANGA -> response.staff?.nodes?.mapNotNull { it.name?.full }.orEmpty()
        }.distinct()

    private fun extractBestRank(response: CatalogItemResponse): Int =
        response.rankings
            ?.firstOrNull { it.allTime == true && it.type == "RATED" }
            ?.rank
            ?: response.rankings?.firstOrNull { it.allTime == true }?.rank
            ?: 0

    private fun formatMediaFormat(format: String?, mediaType: MediaType): String =
        format?.replace("_", " ") ?: mediaType.label

    private fun formatStatus(status: String?): String = when (status) {
        "FINISHED" -> "Finished"
        "RELEASING" -> "Releasing"
        "NOT_YET_RELEASED" -> "Upcoming"
        "CANCELLED" -> "Cancelled"
        "HIATUS" -> "Hiatus"
        else -> status ?: "Unknown"
    }

    private fun cleanDescription(raw: String?): String {
        if (raw.isNullOrBlank()) return "No synopsis available."
        return HtmlCompat.fromHtml(raw, HtmlCompat.FROM_HTML_MODE_LEGACY)
            .toString()
            .trim()
            .ifBlank { "No synopsis available." }
    }
}
