package com.imaldi.animangalist.core.data

import com.imaldi.animangalist.core.data.source.local.LocalDataSource
import com.imaldi.animangalist.core.data.source.remote.RemoteDataSource
import com.imaldi.animangalist.core.data.source.remote.network.ApiResponse
import com.imaldi.animangalist.core.data.source.remote.response.CatalogItemResponse
import com.imaldi.animangalist.core.domain.model.CatalogItem
import com.imaldi.animangalist.core.domain.model.MediaType
import com.imaldi.animangalist.core.domain.repository.ICatalogRepository
import com.imaldi.animangalist.core.utils.DataMapper
import com.imaldi.animangalist.core.utils.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CatalogRepository @Inject constructor(
    private val remoteDataSource: RemoteDataSource,
    private val localDataSource: LocalDataSource
) : ICatalogRepository {

    override fun getTopCatalog(
        mediaType: MediaType,
        filter: String
    ): Flow<Resource<List<CatalogItem>>> =
        object : NetworkBoundResource<List<CatalogItem>, List<CatalogItemResponse>>() {
            override fun loadFromDB(): Flow<List<CatalogItem>> =
                localDataSource.getTopCatalog(mediaType, filter).map {
                    DataMapper.mapEntitiesToDomain(it)
                }

            override fun shouldFetch(data: List<CatalogItem>?): Boolean =
                data.isNullOrEmpty()

            override suspend fun createCall(): Flow<ApiResponse<List<CatalogItemResponse>>> =
                remoteDataSource.getTopCatalog(mediaType, filter)

            override suspend fun saveCallResult(data: List<CatalogItemResponse>) {
                val entities = DataMapper.mapResponsesToEntities(data, mediaType, filter)
                localDataSource.insertCatalogPreservingFavorites(entities)
            }
        }.asFlow()

    override fun searchCatalog(
        mediaType: MediaType,
        query: String
    ): Flow<Resource<List<CatalogItem>>> = flow {
        emit(Resource.Loading())
        when (val response = remoteDataSource.searchCatalog(mediaType, query).first()) {
            is ApiResponse.Success -> {
                val items = response.data.map { DataMapper.mapResponseToDomain(it, mediaType) }
                emit(Resource.Success(items))
            }
            is ApiResponse.Empty -> emit(Resource.Success(emptyList()))
            is ApiResponse.Error -> emit(Resource.Error(response.errorMessage))
        }
    }

    override fun getCatalogDetail(
        mediaType: MediaType,
        malId: Int
    ): Flow<Resource<CatalogItem>> = flow {
        emit(Resource.Loading())
        val id = DataMapper.buildId(mediaType, malId)
        val favState = localDataSource.isFavorite(id).first()
        when (val response = remoteDataSource.getCatalogDetail(mediaType, malId).first()) {
            is ApiResponse.Success -> {
                val item = DataMapper.mapResponseToDomain(response.data, mediaType, favState)
                emit(Resource.Success(item))
            }
            is ApiResponse.Empty -> emit(Resource.Error("Detail not found"))
            is ApiResponse.Error -> emit(Resource.Error(response.errorMessage))
        }
    }

    override fun getFavoriteCatalog(mediaType: MediaType?): Flow<List<CatalogItem>> =
        localDataSource.getFavoriteCatalog(mediaType).map {
            DataMapper.mapEntitiesToDomain(it)
        }

    override fun isFavorite(id: String): Flow<Boolean> =
        localDataSource.isFavorite(id)

    override suspend fun setFavorite(item: CatalogItem, isFavorite: Boolean) {
        val entity = DataMapper.mapDomainToEntity(item)
        localDataSource.setFavorite(entity, isFavorite)
    }
}
