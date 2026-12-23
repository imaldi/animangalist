package com.imaldi.animangalist.core.data.source.remote

import com.imaldi.animangalist.core.data.source.remote.network.ApiResponse
import com.imaldi.animangalist.core.data.source.remote.network.JikanApiService
import com.imaldi.animangalist.core.data.source.remote.response.CatalogItemResponse
import com.imaldi.animangalist.core.domain.model.MediaType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RemoteDataSource @Inject constructor(
    private val apiService: JikanApiService
) {
    fun getTopCatalog(
        mediaType: MediaType,
        filter: String?
    ): Flow<ApiResponse<List<CatalogItemResponse>>> = flow {
        try {
            val response = apiService.getTopCatalog(
                mediaType = mediaType.apiPath,
                filter = filter?.takeIf { it.isNotBlank() }
            )
            val data = response.data.orEmpty()
            if (data.isNotEmpty()) {
                emit(ApiResponse.Success(data))
            } else {
                emit(ApiResponse.Empty)
            }
        } catch (e: Exception) {
            emit(ApiResponse.Error(e.localizedMessage ?: "Failed to load catalog"))
        }
    }.flowOn(Dispatchers.IO)

    fun searchCatalog(
        mediaType: MediaType,
        query: String
    ): Flow<ApiResponse<List<CatalogItemResponse>>> = flow {
        try {
            val response = apiService.searchCatalog(
                mediaType = mediaType.apiPath,
                query = query
            )
            val data = response.data.orEmpty()
            if (data.isNotEmpty()) {
                emit(ApiResponse.Success(data))
            } else {
                emit(ApiResponse.Empty)
            }
        } catch (e: Exception) {
            emit(ApiResponse.Error(e.localizedMessage ?: "Failed to search catalog"))
        }
    }.flowOn(Dispatchers.IO)

    fun getCatalogDetail(
        mediaType: MediaType,
        malId: Int
    ): Flow<ApiResponse<CatalogItemResponse>> = flow {
        try {
            val response = apiService.getCatalogDetail(
                mediaType = mediaType.apiPath,
                id = malId
            )
            val data = response.data
            if (data != null) {
                emit(ApiResponse.Success(data))
            } else {
                emit(ApiResponse.Empty)
            }
        } catch (e: Exception) {
            emit(ApiResponse.Error(e.localizedMessage ?: "Failed to load detail"))
        }
    }.flowOn(Dispatchers.IO)
}
