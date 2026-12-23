package com.imaldi.animangalist.core.domain.usecase

import com.imaldi.animangalist.core.domain.model.CatalogItem
import com.imaldi.animangalist.core.domain.model.MediaType
import com.imaldi.animangalist.core.domain.repository.ICatalogRepository
import com.imaldi.animangalist.core.utils.Resource
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class CatalogInteractor @Inject constructor(
    private val catalogRepository: ICatalogRepository
) : CatalogUseCase {
    override fun getTopCatalog(mediaType: MediaType, filter: String): Flow<Resource<List<CatalogItem>>> =
        catalogRepository.getTopCatalog(mediaType, filter)

    override fun searchCatalog(mediaType: MediaType, query: String): Flow<Resource<List<CatalogItem>>> =
        catalogRepository.searchCatalog(mediaType, query)

    override fun getCatalogDetail(mediaType: MediaType, malId: Int): Flow<Resource<CatalogItem>> =
        catalogRepository.getCatalogDetail(mediaType, malId)

    override fun getFavoriteCatalog(mediaType: MediaType?): Flow<List<CatalogItem>> =
        catalogRepository.getFavoriteCatalog(mediaType)

    override fun isFavorite(id: String): Flow<Boolean> =
        catalogRepository.isFavorite(id)

    override suspend fun setFavorite(item: CatalogItem, isFavorite: Boolean) =
        catalogRepository.setFavorite(item, isFavorite)
}
