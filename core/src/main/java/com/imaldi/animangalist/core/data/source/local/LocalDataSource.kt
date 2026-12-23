package com.imaldi.animangalist.core.data.source.local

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

    fun getFavoriteCatalog(mediaType: MediaType?): Flow<List<CatalogEntity>> =
        if (mediaType == null) {
            catalogDao.getAllFavorites()
        } else {
            catalogDao.getFavoritesByType(mediaType.name)
        }

    fun isFavorite(id: String): Flow<Boolean> = catalogDao.isFavorite(id)

    suspend fun insertCatalogPreservingFavorites(items: List<CatalogEntity>) {
        val favoriteIds = catalogDao.getFavoriteIds().toSet()
        val merged = items.map { entity ->
            if (entity.id in favoriteIds) {
                entity.copy(isFavorite = true)
            } else {
                entity
            }
        }
        catalogDao.insertCatalog(merged)
    }

    suspend fun setFavorite(item: CatalogEntity, isFavorite: Boolean) {
        val updated = item.copy(isFavorite = isFavorite)
        catalogDao.insertSingleCatalog(updated)
    }
}
