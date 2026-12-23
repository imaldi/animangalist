package com.imaldi.animangalist.core.di

import com.imaldi.animangalist.core.data.CatalogRepository
import com.imaldi.animangalist.core.domain.repository.ICatalogRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindCatalogRepository(catalogRepository: CatalogRepository): ICatalogRepository
}
