package com.imaldi.animangalist.core.domain.usecase

import com.imaldi.animangalist.core.domain.model.CatalogItem
import com.imaldi.animangalist.core.domain.model.MediaType
import com.imaldi.animangalist.core.domain.repository.ICatalogRepository
import com.imaldi.animangalist.core.utils.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogInteractorTest {

    private val sampleAnime = CatalogItem(
        id = CatalogItem.createId(MediaType.ANIME, 16498),
        malId = 16498,
        mediaType = MediaType.ANIME,
        title = "Attack on Titan",
        titleJapanese = "進撃の巨人",
        imageUrl = "https://example.com/aot.jpg",
        type = "TV",
        score = 8.5,
        rank = 1,
        status = "Finished",
        episodesOrChapters = 25,
        volumes = 0,
        synopsis = "Humanity fights titans.",
        genres = listOf("Action", "Drama"),
        creators = listOf("WIT STUDIO"),
        isFavorite = false
    )

    private class FakeCatalogRepository(
        private val initialItems: List<CatalogItem>
    ) : ICatalogRepository {
        var lastFavoriteSet: Pair<String, Boolean>? = null

        override fun getTopCatalog(mediaType: MediaType, filter: String): Flow<Resource<List<CatalogItem>>> =
            flowOf(Resource.Success(initialItems.filter { it.mediaType == mediaType }))

        override fun searchCatalog(mediaType: MediaType, query: String): Flow<Resource<List<CatalogItem>>> =
            flowOf(Resource.Success(initialItems.filter { it.title.contains(query, ignoreCase = true) }))

        override fun getCatalogDetail(mediaType: MediaType, malId: Int): Flow<Resource<CatalogItem>> =
            flowOf(Resource.Success(initialItems.first { it.malId == malId }))

        override fun getFavoriteCatalog(mediaType: MediaType?): Flow<List<CatalogItem>> =
            flowOf(initialItems.filter { it.isFavorite })

        override fun isFavorite(id: String): Flow<Boolean> =
            flowOf(initialItems.any { it.id == id && it.isFavorite })

        override suspend fun setFavorite(item: CatalogItem, isFavorite: Boolean) {
            lastFavoriteSet = item.id to isFavorite
        }
    }

    @Test
    fun `getTopCatalog returns items from repository`() = runTest {
        val interactor = CatalogInteractor(FakeCatalogRepository(listOf(sampleAnime)))
        val result = interactor.getTopCatalog(MediaType.ANIME, "bypopularity").first()

        assertTrue(result is Resource.Success)
        assertEquals(1, result.data?.size)
        assertEquals("Attack on Titan", result.data?.first()?.title)
    }

    @Test
    fun `searchCatalog filters by query`() = runTest {
        val interactor = CatalogInteractor(FakeCatalogRepository(listOf(sampleAnime)))
        val result = interactor.searchCatalog(MediaType.ANIME, "Titan").first()

        assertTrue(result is Resource.Success)
        assertEquals(16498, result.data?.first()?.malId)
    }

    @Test
    fun `setFavorite delegates to repository`() = runTest {
        val repo = FakeCatalogRepository(listOf(sampleAnime))
        val interactor = CatalogInteractor(repo)

        interactor.setFavorite(sampleAnime, true)

        assertEquals(sampleAnime.id to true, repo.lastFavoriteSet)
    }
}
