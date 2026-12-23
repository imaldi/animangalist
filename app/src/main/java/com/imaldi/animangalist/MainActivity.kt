package com.imaldi.animangalist

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.tabs.TabLayout
import com.imaldi.animangalist.core.domain.model.MediaType
import com.imaldi.animangalist.core.ui.CatalogAdapter
import com.imaldi.animangalist.core.utils.Resource
import com.imaldi.animangalist.databinding.ActivityMainBinding
import com.imaldi.animangalist.ui.detail.DetailActivity
import com.imaldi.animangalist.ui.home.HomeViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: HomeViewModel by viewModels()
    private lateinit var catalogAdapter: CatalogAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupToolbar()
        setupTabs()
        setupFilters()
        setupSearch()
        setupRecyclerView()
        observeUiState()
    }

    private fun setupToolbar() {
        binding.toolbar.setOnMenuItemClickListener { item ->
            if (item.itemId == R.id.action_favorite) {
                openFavoriteModule()
                true
            } else {
                false
            }
        }
    }

    private fun openFavoriteModule() {
        try {
            val favoriteClass = Class.forName("com.imaldi.animangalist.favorite.FavoriteActivity")
            startActivity(Intent(this, favoriteClass))
        } catch (_: Exception) {
            Toast.makeText(this, getString(R.string.favorite_module_unavailable), Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupTabs() {
        binding.tabMediaType.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                val selectedType = if (tab?.position == 1) MediaType.MANGA else MediaType.ANIME
                viewModel.setMediaType(selectedType)
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) = Unit
            override fun onTabReselected(tab: TabLayout.Tab?) = Unit
        })
    }

    private fun setupFilters() {
        binding.chipGroupFilter.setOnCheckedStateChangeListener { _, checkedIds ->
            val filter = when (checkedIds.firstOrNull()) {
                R.id.chip_airing -> HomeViewModel.FILTER_AIRING
                R.id.chip_upcoming -> HomeViewModel.FILTER_UPCOMING
                R.id.chip_top_rated -> HomeViewModel.FILTER_TOP_RATED
                else -> HomeViewModel.FILTER_POPULAR
            }
            viewModel.setFilter(filter)
        }
    }

    private fun setupSearch() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                viewModel.setSearchQuery(query.orEmpty())
                binding.searchView.clearFocus()
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                val query = newText.orEmpty()
                binding.scrollFilters.isVisible = query.isBlank()
                viewModel.setSearchQuery(query)
                return true
            }
        })
    }

    private fun setupRecyclerView() {
        catalogAdapter = CatalogAdapter { item ->
            val intent = Intent(this, DetailActivity::class.java).apply {
                putExtra(DetailActivity.EXTRA_MAL_ID, item.malId)
                putExtra(DetailActivity.EXTRA_MEDIA_TYPE, item.mediaType.name)
            }
            startActivity(intent)
        }
        binding.rvCatalog.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = catalogAdapter
        }
        binding.btnRetry.setOnClickListener { viewModel.retry() }
    }

    private fun observeUiState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.selectedMediaType.collect { mediaType ->
                        val targetIndex = if (mediaType == MediaType.MANGA) 1 else 0
                        if (binding.tabMediaType.selectedTabPosition != targetIndex) {
                            binding.tabMediaType.getTabAt(targetIndex)?.select()
                        }
                    }
                }

                launch {
                    viewModel.selectedFilter.collect { filter ->
                        val targetChipId = when (filter) {
                            HomeViewModel.FILTER_AIRING -> R.id.chip_airing
                            HomeViewModel.FILTER_UPCOMING -> R.id.chip_upcoming
                            HomeViewModel.FILTER_TOP_RATED -> R.id.chip_top_rated
                            else -> R.id.chip_popular
                        }
                        if (binding.chipGroupFilter.checkedChipId != targetChipId) {
                            binding.chipGroupFilter.check(targetChipId)
                        }
                    }
                }

                launch {
                    viewModel.uiState.collect { resource ->
                    when (resource) {
                        is Resource.Loading -> {
                            val hasCached = !resource.data.isNullOrEmpty()
                            binding.progressBar.isVisible = !hasCached
                            binding.layoutState.isVisible = false
                            binding.rvCatalog.isVisible = hasCached
                            if (hasCached) {
                                catalogAdapter.submitList(resource.data)
                            }
                        }
                        is Resource.Success -> {
                            binding.progressBar.isVisible = false
                            val list = resource.data.orEmpty()
                            if (list.isEmpty()) {
                                binding.rvCatalog.isVisible = false
                                binding.layoutState.isVisible = true
                                binding.tvStateMessage.text = getString(R.string.empty_result)
                                binding.btnRetry.isVisible = false
                            } else {
                                binding.rvCatalog.isVisible = true
                                binding.layoutState.isVisible = false
                                catalogAdapter.submitList(list)
                            }
                        }
                        is Resource.Error -> {
                            binding.progressBar.isVisible = false
                            val cached = resource.data.orEmpty()
                            if (cached.isNotEmpty()) {
                                binding.rvCatalog.isVisible = true
                                binding.layoutState.isVisible = false
                                catalogAdapter.submitList(cached)
                                Toast.makeText(
                                    this@MainActivity,
                                    resource.message ?: getString(R.string.error_generic),
                                    Toast.LENGTH_SHORT
                                ).show()
                            } else {
                                binding.rvCatalog.isVisible = false
                                binding.layoutState.isVisible = true
                                binding.tvStateMessage.text = resource.message ?: getString(R.string.error_generic)
                                binding.btnRetry.isVisible = true
                            }
                        }
                    }
                }
                }
            }
        }
    }
}
