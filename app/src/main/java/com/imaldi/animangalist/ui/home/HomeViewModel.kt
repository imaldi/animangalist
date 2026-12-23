package com.imaldi.animangalist.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.imaldi.animangalist.core.domain.model.CatalogItem
import com.imaldi.animangalist.core.domain.model.MediaType
import com.imaldi.animangalist.core.domain.usecase.CatalogUseCase
import com.imaldi.animangalist.core.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val catalogUseCase: CatalogUseCase
) : ViewModel() {

    private val _mediaType = MutableStateFlow(MediaType.ANIME)
    val selectedMediaType: StateFlow<MediaType> = _mediaType.asStateFlow()

    private val _filter = MutableStateFlow(FILTER_POPULAR)
    val selectedFilter: StateFlow<String> = _filter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    private val _retryTrigger = MutableStateFlow(0)

    private val debouncedQuery = _searchQuery
        .debounce(350L)
        .distinctUntilChanged()

    val uiState: StateFlow<Resource<List<CatalogItem>>> = combine(
        _mediaType,
        _filter,
        debouncedQuery,
        _retryTrigger
    ) { mediaType, filter, query, _ ->
        Triple(mediaType, filter, query.trim())
    }.flatMapLatest { (mediaType, filter, query) ->
        if (query.isEmpty()) {
            val resolvedFilter = resolveFilterForMediaType(mediaType, filter)
            catalogUseCase.getTopCatalog(mediaType, resolvedFilter)
        } else {
            catalogUseCase.searchCatalog(mediaType, query)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = Resource.Loading()
    )

    fun setMediaType(mediaType: MediaType) {
        if (_mediaType.value != mediaType) {
            _mediaType.value = mediaType
        }
    }

    fun setFilter(filter: String) {
        if (_filter.value != filter) {
            _filter.value = filter
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun retry() {
        _retryTrigger.value += 1
    }

    private fun resolveFilterForMediaType(mediaType: MediaType, filter: String): String {
        if (mediaType == MediaType.MANGA && filter == FILTER_AIRING) {
            return FILTER_PUBLISHING
        }
        return filter
    }

    companion object {
        const val FILTER_POPULAR = "bypopularity"
        const val FILTER_AIRING = "airing"
        const val FILTER_PUBLISHING = "publishing"
        const val FILTER_UPCOMING = "upcoming"
        const val FILTER_TOP_RATED = ""
    }
}
