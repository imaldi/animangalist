package com.imaldi.animangalist.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.imaldi.animangalist.core.domain.model.CatalogItem
import com.imaldi.animangalist.core.domain.model.MediaType
import com.imaldi.animangalist.core.domain.usecase.CatalogUseCase
import com.imaldi.animangalist.core.utils.DataMapper
import com.imaldi.animangalist.core.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DetailViewModel @Inject constructor(
    private val catalogUseCase: CatalogUseCase
) : ViewModel() {

    private data class DetailKey(val mediaType: MediaType, val malId: Int, val trigger: Int = 0)

    private val _detailKey = MutableStateFlow<DetailKey?>(null)

    val detailState: StateFlow<Resource<CatalogItem>> = _detailKey
        .filterNotNull()
        .flatMapLatest { key ->
            catalogUseCase.getCatalogDetail(key.mediaType, key.malId)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = Resource.Loading()
        )

    val isFavorite: StateFlow<Boolean> = _detailKey
        .filterNotNull()
        .flatMapLatest { key ->
            val id = DataMapper.buildId(key.mediaType, key.malId)
            catalogUseCase.isFavorite(id)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false
        )

    fun loadDetail(mediaType: MediaType, malId: Int) {
        if (_detailKey.value == null) {
            _detailKey.value = DetailKey(mediaType, malId)
        }
    }

    fun retry() {
        val current = _detailKey.value ?: return
        _detailKey.value = current.copy(trigger = current.trigger + 1)
    }

    fun toggleFavorite(item: CatalogItem, currentFavorite: Boolean) {
        viewModelScope.launch {
            catalogUseCase.setFavorite(item, !currentFavorite)
        }
    }
}
