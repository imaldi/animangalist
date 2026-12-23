package com.imaldi.animangalist.core.utils

import com.imaldi.animangalist.core.data.source.local.entity.CatalogEntity
import com.imaldi.animangalist.core.data.source.remote.response.CatalogItemResponse
import com.imaldi.animangalist.core.domain.model.CatalogItem
import com.imaldi.animangalist.core.domain.model.MediaType

object DataMapper {

    private const val LIST_SEPARATOR = "||"

    fun buildId(mediaType: MediaType, malId: Int): String = "${mediaType.name}_$malId"

    fun mapResponsesToEntities(
        responses: List<CatalogItemResponse>,
        mediaType: MediaType,
        filterTag: String
    ): List<CatalogEntity> = responses.mapNotNull { response ->
        val malId = response.malId ?: return@mapNotNull null
        val imageUrl = response.images?.jpg?.largeImageUrl
            ?: response.images?.jpg?.imageUrl
            ?: response.images?.webp?.largeImageUrl
            ?: response.images?.webp?.imageUrl
            ?: ""
        val creatorsList = when (mediaType) {
            MediaType.ANIME -> response.studios?.mapNotNull { it.name }.orEmpty()
            MediaType.MANGA -> response.authors?.mapNotNull { it.name }.orEmpty()
        }
        val genresList = response.genres?.mapNotNull { it.name }.orEmpty()
        val count = when (mediaType) {
            MediaType.ANIME -> response.episodes ?: 0
            MediaType.MANGA -> response.chapters ?: 0
        }

        CatalogEntity(
            id = buildId(mediaType, malId),
            malId = malId,
            mediaType = mediaType.name,
            filterTag = filterTag,
            title = response.title ?: "Unknown Title",
            titleJapanese = response.titleJapanese.orEmpty(),
            imageUrl = imageUrl,
            type = response.type ?: mediaType.label,
            score = response.score ?: 0.0,
            rank = response.rank ?: 0,
            status = response.status ?: "Unknown",
            episodesOrChapters = count,
            volumes = response.volumes ?: 0,
            synopsis = response.synopsis ?: "No synopsis available.",
            genres = genresList.joinToString(LIST_SEPARATOR),
            creators = creatorsList.joinToString(LIST_SEPARATOR),
            isFavorite = false
        )
    }

    fun mapEntitiesToDomain(entities: List<CatalogEntity>): List<CatalogItem> =
        entities.map { entity ->
            val mediaType = runCatching { MediaType.valueOf(entity.mediaType) }
                .getOrDefault(MediaType.ANIME)
            CatalogItem(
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
        val malId = response.malId ?: 0
        val imageUrl = response.images?.jpg?.largeImageUrl
            ?: response.images?.jpg?.imageUrl
            ?: response.images?.webp?.largeImageUrl
            ?: response.images?.webp?.imageUrl
            ?: ""
        val creatorsList = when (mediaType) {
            MediaType.ANIME -> response.studios?.mapNotNull { it.name }.orEmpty()
            MediaType.MANGA -> response.authors?.mapNotNull { it.name }.orEmpty()
        }
        val genresList = response.genres?.mapNotNull { it.name }.orEmpty()
        val count = when (mediaType) {
            MediaType.ANIME -> response.episodes ?: 0
            MediaType.MANGA -> response.chapters ?: 0
        }

        return CatalogItem(
            id = buildId(mediaType, malId),
            malId = malId,
            mediaType = mediaType,
            title = response.title ?: "Unknown Title",
            titleJapanese = response.titleJapanese.orEmpty(),
            imageUrl = imageUrl,
            type = response.type ?: mediaType.label,
            score = response.score ?: 0.0,
            rank = response.rank ?: 0,
            status = response.status ?: "Unknown",
            episodesOrChapters = count,
            volumes = response.volumes ?: 0,
            synopsis = response.synopsis ?: "No synopsis available.",
            genres = genresList,
            creators = creatorsList,
            isFavorite = isFavorite
        )
    }

    fun mapDomainToEntity(domain: CatalogItem, filterTag: String = "favorite"): CatalogEntity =
        CatalogEntity(
            id = domain.id,
            malId = domain.malId,
            mediaType = domain.mediaType.name,
            filterTag = filterTag,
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
}
