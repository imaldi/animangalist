package com.imaldi.animangalist.core.data.source.remote

import com.imaldi.animangalist.core.data.source.remote.network.AniListApiService
import com.imaldi.animangalist.core.data.source.remote.network.ApiResponse
import com.imaldi.animangalist.core.data.source.remote.network.GraphQLRequest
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
    private val apiService: AniListApiService
) {
    fun getTopCatalog(
        mediaType: MediaType,
        filter: String?
    ): Flow<ApiResponse<List<CatalogItemResponse>>> = flow {
        try {
            val (sort, status) = when (filter) {
                "airing", "publishing" -> listOf("POPULARITY_DESC") to "RELEASING"
                "upcoming" -> listOf("POPULARITY_DESC") to "NOT_YET_RELEASED"
                "" -> listOf("SCORE_DESC") to null
                else -> listOf("POPULARITY_DESC") to null
            }
            val variables = buildMap<String, Any?> {
                put("type", mediaType.name)
                put("sort", sort)
                put("perPage", 25)
                if (status != null) put("status", status)
            }
            val response = apiService.getCatalogList(
                GraphQLRequest(query = LIST_QUERY, variables = variables)
            )
            val data = response.data?.page?.media.orEmpty()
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
            val variables = mapOf(
                "type" to mediaType.name,
                "search" to query,
                "sort" to listOf("SEARCH_MATCH"),
                "perPage" to 25
            )
            val response = apiService.getCatalogList(
                GraphQLRequest(query = LIST_QUERY, variables = variables)
            )
            val data = response.data?.page?.media.orEmpty()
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
            val variables = mapOf(
                "id" to malId,
                "type" to mediaType.name
            )
            val response = apiService.getCatalogDetail(
                GraphQLRequest(query = DETAIL_QUERY, variables = variables)
            )
            val data = response.data?.media
            if (data != null) {
                emit(ApiResponse.Success(data))
            } else {
                emit(ApiResponse.Empty)
            }
        } catch (e: Exception) {
            emit(ApiResponse.Error(e.localizedMessage ?: "Failed to load detail"))
        }
    }.flowOn(Dispatchers.IO)

    companion object {
        private const val MEDIA_FIELDS = """
            id
            title { romaji english native }
            coverImage { large extraLarge }
            format
            averageScore
            rankings { rank type allTime }
            status
            episodes
            chapters
            volumes
            description(asHtml: false)
            genres
            studios(isMain: true) { nodes { name } }
            staff(perPage: 4) { nodes { name { full } } }
        """

        private const val LIST_QUERY = """
            query (${'$'}type: MediaType, ${'$'}sort: [MediaSort], ${'$'}status: MediaStatus, ${'$'}search: String, ${'$'}perPage: Int) {
                Page(page: 1, perPage: ${'$'}perPage) {
                    media(type: ${'$'}type, sort: ${'$'}sort, status: ${'$'}status, search: ${'$'}search, isAdult: false) {
                        $MEDIA_FIELDS
                    }
                }
            }
        """

        private const val DETAIL_QUERY = """
            query (${'$'}id: Int, ${'$'}type: MediaType) {
                Media(id: ${'$'}id, type: ${'$'}type) {
                    $MEDIA_FIELDS
                }
            }
        """
    }
}
