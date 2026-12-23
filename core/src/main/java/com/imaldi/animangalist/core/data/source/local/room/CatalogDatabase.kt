package com.imaldi.animangalist.core.data.source.local.room

import androidx.room.Database
import androidx.room.RoomDatabase
import com.imaldi.animangalist.core.data.source.local.entity.CatalogEntity

@Database(entities = [CatalogEntity::class], version = 1, exportSchema = false)
abstract class CatalogDatabase : RoomDatabase() {
    abstract fun catalogDao(): CatalogDao
}
