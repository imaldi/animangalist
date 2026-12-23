package com.imaldi.animangalist.core.domain.repository

import com.imaldi.animangalist.core.domain.model.CatalogItem
import com.imaldi.animangalist.core.domain.model.MediaType
import com.imaldi.animangalist.core.utils.Resource
import kotlinx.coroutines.flow.Flow

interface ICatalogRepository {
    fun getTopCatalog(mediaType: MediaType, filter: String): Flow<Resource<List<CatalogItem>>>
    fun searchCatalog(mediaType: MediaType, query: String): Flow<Resource<List<CatalogItem>>>
    fun getCatalogDetail(mediaType: MediaType, malId: Int): Flow<Resource<CatalogItem>>
    fun getFavoriteCatalog(mediaType: MediaType? = null): Flow<List<CatalogItem>>
    fun isFavorite(id: String): Flow<Boolean>
    suspend fun setFavorite(item: CatalogItem, isFavorite: Boolean)
}
