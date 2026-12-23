package com.imaldi.animangalist.core.data.source.local

import com.imaldi.animangalist.core.data.source.local.entity.CatalogCategoryEntity
import com.imaldi.animangalist.core.data.source.local.entity.CatalogEntity
import com.imaldi.animangalist.core.data.source.local.room.CatalogDao
import com.imaldi.animangalist.core.domain.model.MediaType
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalDataSource @Inject constructor(
    private val catalogDao: CatalogDao
) {
    fun getTopCatalog(mediaType: MediaType, filterTag: String): Flow<List<CatalogEntity>> =
        catalogDao.getTopCatalog(mediaType.name, filterTag)

    suspend fun getCatalogById(id: String): CatalogEntity? =
        catalogDao.getCatalogById(id)

    fun getFavoriteCatalog(mediaType: MediaType?): Flow<List<CatalogEntity>> =
        if (mediaType == null) {
            catalogDao.getAllFavorites()
        } else {
            catalogDao.getFavoritesByType(mediaType.name)
        }

    fun isFavorite(id: String): Flow<Boolean> = catalogDao.isFavorite(id)

    suspend fun replaceCategoryCatalogPreservingFavorites(
        mediaType: MediaType,
        filterTag: String,
        items: List<CatalogEntity>,
        mappings: List<CatalogCategoryEntity>
    ) {
        val favoriteIds = catalogDao.getFavoriteIds().toSet()
        val merged = items.map { entity ->
            if (entity.id in favoriteIds) {
                entity.copy(isFavorite = true)
            } else {
                entity
            }
        }
        catalogDao.replaceCategoryCatalog(
            mediaType = mediaType.name,
            filterTag = filterTag,
            items = merged,
            mappings = mappings
        )
    }

    suspend fun setFavorite(item: CatalogEntity, isFavorite: Boolean) {
        catalogDao.insertIfAbsent(item.copy(isFavorite = isFavorite))
        catalogDao.updateFavoriteStatus(item.id, isFavorite)
    }
}
