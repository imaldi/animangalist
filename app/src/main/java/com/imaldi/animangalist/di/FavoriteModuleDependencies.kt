package com.imaldi.animangalist.di

import com.imaldi.animangalist.core.domain.usecase.CatalogUseCase
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface FavoriteModuleDependencies {
    fun catalogUseCase(): CatalogUseCase
}
