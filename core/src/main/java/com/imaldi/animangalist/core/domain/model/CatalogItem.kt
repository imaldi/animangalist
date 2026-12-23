package com.imaldi.animangalist.core.domain.model

/**
 * Pure domain model representing an Anime or Manga item.
 * Decoupled from network DTOs and Room entities.
 */
data class CatalogItem(
    val id: String,
    val malId: Int,
    val mediaType: MediaType,
    val title: String,
    val titleJapanese: String,
    val imageUrl: String,
    val type: String,
    val score: Double,
    val rank: Int,
    val status: String,
    val episodesOrChapters: Int,
    val volumes: Int,
    val synopsis: String,
    val genres: List<String>,
    val creators: List<String>,
    val isFavorite: Boolean = false
) {
    companion object {
        fun createId(mediaType: MediaType, malId: Int): String = "${mediaType.name}_$malId"
    }
}
