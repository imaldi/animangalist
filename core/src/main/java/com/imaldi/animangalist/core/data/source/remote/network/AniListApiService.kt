package com.imaldi.animangalist.core.data.source.remote.network

import com.imaldi.animangalist.core.data.source.remote.response.AniListDetailResponse
import com.imaldi.animangalist.core.data.source.remote.response.AniListPageResponse
import retrofit2.http.Body
import retrofit2.http.POST

data class GraphQLRequest(
    val query: String,
    val variables: Map<String, Any?>
)

interface AniListApiService {

    @POST("/")
    suspend fun getCatalogList(
        @Body request: GraphQLRequest
    ): AniListPageResponse

    @POST("/")
    suspend fun getCatalogDetail(
        @Body request: GraphQLRequest
    ): AniListDetailResponse
}
