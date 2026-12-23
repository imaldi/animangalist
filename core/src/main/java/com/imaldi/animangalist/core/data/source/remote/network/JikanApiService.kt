package com.imaldi.animangalist.core.data.source.remote.network

import com.imaldi.animangalist.core.data.source.remote.response.CatalogDetailResponse
import com.imaldi.animangalist.core.data.source.remote.response.CatalogListResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface JikanApiService {

    @GET("top/{mediaType}")
    suspend fun getTopCatalog(
        @Path("mediaType") mediaType: String,
        @Query("filter") filter: String? = null,
        @Query("limit") limit: Int = 25
    ): CatalogListResponse

    @GET("{mediaType}")
    suspend fun searchCatalog(
        @Path("mediaType") mediaType: String,
        @Query("q") query: String,
        @Query("limit") limit: Int = 25
    ): CatalogListResponse

    @GET("{mediaType}/{id}")
    suspend fun getCatalogDetail(
        @Path("mediaType") mediaType: String,
        @Path("id") id: Int
    ): CatalogDetailResponse
}
