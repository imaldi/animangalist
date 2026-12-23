package com.imaldi.animangalist.core.data.source.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "catalog_category",
    primaryKeys = ["catalog_id", "media_type", "filter_tag"],
    foreignKeys = [
        ForeignKey(
            entity = CatalogEntity::class,
            parentColumns = ["id"],
            childColumns = ["catalog_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["media_type", "filter_tag", "position"])]
)
data class CatalogCategoryEntity(
    @ColumnInfo(name = "catalog_id")
    val catalogId: String,

    @ColumnInfo(name = "media_type")
    val mediaType: String,

    @ColumnInfo(name = "filter_tag")
    val filterTag: String,

    @ColumnInfo(name = "position")
    val position: Int
)
