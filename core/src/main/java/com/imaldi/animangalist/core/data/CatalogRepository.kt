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
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CatalogRepository @Inject constructor(
    private val remoteDataSource: RemoteDataSource,
    private val localDataSource: LocalDataSource
) : ICatalogRepository {

    private val lastFetchedAt = ConcurrentHashMap<String, Long>()

    override fun getTopCatalog(
        mediaType: MediaType,
        filter: String
    ): Flow<Resource<List<CatalogItem>>> {
        val cacheKey = "${mediaType.name}_$filter"
        return object : NetworkBoundResource<List<CatalogItem>, List<CatalogItemResponse>>() {
            override fun loadFromDB(): Flow<List<CatalogItem>> =
                localDataSource.getTopCatalog(mediaType, filter).map {
                    DataMapper.mapEntitiesToDomain(it)
                }

            override fun shouldFetch(data: List<CatalogItem>?): Boolean {
                if (data.isNullOrEmpty()) return true
                val lastTime = lastFetchedAt[cacheKey] ?: 0L
                return System.currentTimeMillis() - lastTime > CACHE_TTL_MS
            }

            override suspend fun createCall(): Flow<ApiResponse<List<CatalogItemResponse>>> =
                remoteDataSource.getTopCatalog(mediaType, filter)

            override suspend fun saveCallResult(data: List<CatalogItemResponse>) {
                val entities = DataMapper.mapResponsesToEntities(data, mediaType)
                val mappings = DataMapper.mapResponsesToCategoryMappings(data, mediaType, filter)
                localDataSource.replaceCategoryCatalogPreservingFavorites(
                    mediaType = mediaType,
                    filterTag = filter,
                    items = entities,
                    mappings = mappings
                )
                lastFetchedAt[cacheKey] = System.currentTimeMillis()
            }
        }.asFlow()
    }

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
        val id = CatalogItem.createId(mediaType, malId)
        val cachedEntity = localDataSource.getCatalogById(id)
        val cachedItem = cachedEntity?.let { DataMapper.mapEntityToDomain(it) }

        emit(Resource.Loading(cachedItem))

        val favState = localDataSource.isFavorite(id).first()
        when (val response = remoteDataSource.getCatalogDetail(mediaType, malId).first()) {
            is ApiResponse.Success -> {
                val item = DataMapper.mapResponseToDomain(response.data, mediaType, favState)
                emit(Resource.Success(item))
            }
            is ApiResponse.Empty -> {
                if (cachedItem != null) {
                    emit(Resource.Success(cachedItem))
                } else {
                    emit(Resource.Error("Detail not found"))
                }
            }
            is ApiResponse.Error -> {
                if (cachedItem != null) {
                    emit(Resource.Error(response.errorMessage, cachedItem))
                } else {
                    emit(Resource.Error(response.errorMessage))
                }
            }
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

    companion object {
        private val CACHE_TTL_MS = TimeUnit.MINUTES.toMillis(10)
    }
}
