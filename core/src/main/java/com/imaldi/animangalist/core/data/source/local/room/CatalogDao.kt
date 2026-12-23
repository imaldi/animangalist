package com.imaldi.animangalist.core.data.source.local.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.imaldi.animangalist.core.data.source.local.entity.CatalogCategoryEntity
import com.imaldi.animangalist.core.data.source.local.entity.CatalogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CatalogDao {

    @Query(
        """
        SELECT c.* FROM catalog c
        INNER JOIN catalog_category cc ON c.id = cc.catalog_id
        WHERE cc.media_type = :mediaType AND cc.filter_tag = :filterTag
        ORDER BY cc.position ASC
        """
    )
    fun getTopCatalog(mediaType: String, filterTag: String): Flow<List<CatalogEntity>>

    @Query("SELECT * FROM catalog WHERE id = :id LIMIT 1")
    suspend fun getCatalogById(id: String): CatalogEntity?

    @Query("SELECT * FROM catalog WHERE is_favorite = 1 ORDER BY title ASC")
    fun getAllFavorites(): Flow<List<CatalogEntity>>

    @Query("SELECT * FROM catalog WHERE is_favorite = 1 AND media_type = :mediaType ORDER BY title ASC")
    fun getFavoritesByType(mediaType: String): Flow<List<CatalogEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM catalog WHERE id = :id AND is_favorite = 1)")
    fun isFavorite(id: String): Flow<Boolean>

    @Query("SELECT id FROM catalog WHERE is_favorite = 1")
    suspend fun getFavoriteIds(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCatalog(items: List<CatalogEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfAbsent(item: CatalogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategoryMappings(mappings: List<CatalogCategoryEntity>)

    @Query("DELETE FROM catalog_category WHERE media_type = :mediaType AND filter_tag = :filterTag")
    suspend fun clearCategoryMappings(mediaType: String, filterTag: String)

    @Query("UPDATE catalog SET is_favorite = :isFavorite WHERE id = :id")
    suspend fun updateFavoriteStatus(id: String, isFavorite: Boolean)

    @Transaction
    suspend fun replaceCategoryCatalog(
        mediaType: String,
        filterTag: String,
        items: List<CatalogEntity>,
        mappings: List<CatalogCategoryEntity>
    ) {
        insertCatalog(items)
        clearCategoryMappings(mediaType, filterTag)
        insertCategoryMappings(mappings)
    }
}
