package com.imaldi.animangalist.favorite

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.imaldi.animangalist.core.domain.model.CatalogItem
import com.imaldi.animangalist.core.domain.model.MediaType
import com.imaldi.animangalist.core.domain.usecase.CatalogUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

@OptIn(ExperimentalCoroutinesApi::class)
class FavoriteViewModel(
    private val catalogUseCase: CatalogUseCase
) : ViewModel() {

    private val _selectedType = MutableStateFlow<MediaType?>(null)

    val favoriteList: StateFlow<List<CatalogItem>> = _selectedType
        .flatMapLatest { type ->
            catalogUseCase.getFavoriteCatalog(type)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun setMediaTypeFilter(mediaType: MediaType?) {
        _selectedType.value = mediaType
    }
}
