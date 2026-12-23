package com.imaldi.animangalist.core.data.source.local.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.imaldi.animangalist.core.data.source.local.entity.CatalogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CatalogDao {

    @Query("SELECT * FROM catalog WHERE media_type = :mediaType AND filter_tag = :filterTag ORDER BY CASE WHEN rank = 0 THEN 999999 ELSE rank END ASC")
    fun getTopCatalog(mediaType: String, filterTag: String): Flow<List<CatalogEntity>>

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

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSingleCatalog(item: CatalogEntity)

    @Update
    suspend fun updateFavorite(item: CatalogEntity)
}
