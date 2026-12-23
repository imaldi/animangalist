package com.imaldi.animangalist.core.di

import android.content.Context
import androidx.room.Room
import com.imaldi.animangalist.core.data.source.local.room.CatalogDao
import com.imaldi.animangalist.core.data.source.local.room.CatalogDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): CatalogDatabase =
        Room.databaseBuilder(
            context,
            CatalogDatabase::class.java,
            "animangalist.db"
        )
            .addMigrations(CatalogDatabase.MIGRATION_1_2)
            .build()

    @Provides
    fun provideCatalogDao(database: CatalogDatabase): CatalogDao = database.catalogDao()
}
