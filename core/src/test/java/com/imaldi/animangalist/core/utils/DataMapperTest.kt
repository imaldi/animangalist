package com.imaldi.animangalist.core.utils

import com.imaldi.animangalist.core.data.source.remote.response.CatalogItemResponse
import com.imaldi.animangalist.core.data.source.remote.response.CoverImageResponse
import com.imaldi.animangalist.core.data.source.remote.response.RankingResponse
import com.imaldi.animangalist.core.data.source.remote.response.StudioConnectionResponse
import com.imaldi.animangalist.core.data.source.remote.response.StudioNodeResponse
import com.imaldi.animangalist.core.data.source.remote.response.TitleResponse
import com.imaldi.animangalist.core.domain.model.CatalogItem
import com.imaldi.animangalist.core.domain.model.MediaType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class DataMapperTest {

    @Test
    fun `createId combines mediaType and malId`() {
        assertEquals("ANIME_16498", CatalogItem.createId(MediaType.ANIME, 16498))
        assertEquals("MANGA_1", CatalogItem.createId(MediaType.MANGA, 1))
    }

    @Test
    fun `mapResponsesToEntities maps fields and scales score`() {
        val response = CatalogItemResponse(
            id = 101922,
            title = TitleResponse(romaji = "Kimetsu no Yaiba", english = "Demon Slayer", native = "鬼滅の刃"),
            coverImage = CoverImageResponse(large = "https://img/med.jpg", extraLarge = "https://img/lg.jpg"),
            format = "TV",
            averageScore = 82,
            rankings = listOf(RankingResponse(rank = 186, type = "RATED", allTime = true)),
            status = "FINISHED",
            episodes = 26,
            description = null,
            genres = listOf("Action", "Fantasy"),
            studios = StudioConnectionResponse(nodes = listOf(StudioNodeResponse(name = "ufotable")))
        )

        val entities = DataMapper.mapResponsesToEntities(listOf(response), MediaType.ANIME)
        assertEquals(1, entities.size)

        val entity = entities.first()
        assertEquals("ANIME_101922", entity.id)
        assertEquals("Demon Slayer", entity.title)
        assertEquals(8.2, entity.score, 0.001)
        assertEquals(186, entity.rank)
        assertEquals("Finished", entity.status)
        assertEquals(26, entity.episodesOrChapters)
        assertEquals("No synopsis available.", entity.synopsis)
        assertFalse(entity.isFavorite)
    }

    @Test
    fun `mapResponsesToCategoryMappings preserves server order`() {
        val responses = listOf(
            CatalogItemResponse(id = 10),
            CatalogItemResponse(id = 20),
            CatalogItemResponse(id = 30)
        )

        val mappings = DataMapper.mapResponsesToCategoryMappings(responses, MediaType.ANIME, "bypopularity")
        assertEquals(listOf(0, 1, 2), mappings.map { it.position })
        assertEquals(listOf("ANIME_10", "ANIME_20", "ANIME_30"), mappings.map { it.catalogId })
    }

    @Test
    fun `mapEntityToDomain and mapDomainToEntity roundtrip preserves fields`() {
        val domain = CatalogItem(
            id = "MANGA_1",
            malId = 1,
            mediaType = MediaType.MANGA,
            title = "Monster",
            titleJapanese = "MONSTER",
            imageUrl = "https://img/monster.jpg",
            type = "MANGA",
            score = 9.1,
            rank = 1,
            status = "Finished",
            episodesOrChapters = 162,
            volumes = 18,
            synopsis = "Dr. Tenma story.",
            genres = listOf("Drama", "Mystery"),
            creators = listOf("Naoki Urasawa"),
            isFavorite = true
        )

        val mappedBack = DataMapper.mapEntityToDomain(DataMapper.mapDomainToEntity(domain))
        assertEquals(domain, mappedBack)
    }
}
