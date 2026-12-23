package com.imaldi.animangalist.core.data.source.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "catalog")
data class CatalogEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,

    @ColumnInfo(name = "mal_id")
    val malId: Int,

    @ColumnInfo(name = "media_type")
    val mediaType: String,

    @ColumnInfo(name = "filter_tag")
    val filterTag: String,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "title_japanese")
    val titleJapanese: String,

    @ColumnInfo(name = "image_url")
    val imageUrl: String,

    @ColumnInfo(name = "type")
    val type: String,

    @ColumnInfo(name = "score")
    val score: Double,

    @ColumnInfo(name = "rank")
    val rank: Int,

    @ColumnInfo(name = "status")
    val status: String,

    @ColumnInfo(name = "episodes_or_chapters")
    val episodesOrChapters: Int,

    @ColumnInfo(name = "volumes")
    val volumes: Int,

    @ColumnInfo(name = "synopsis")
    val synopsis: String,

    @ColumnInfo(name = "genres")
    val genres: String,

    @ColumnInfo(name = "creators")
    val creators: String,

    @ColumnInfo(name = "is_favorite")
    var isFavorite: Boolean = false
)
