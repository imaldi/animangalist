package com.imaldi.animangalist.favorite

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.imaldi.animangalist.core.domain.model.MediaType
import com.imaldi.animangalist.core.ui.CatalogAdapter
import com.imaldi.animangalist.di.FavoriteModuleDependencies
import com.imaldi.animangalist.favorite.databinding.ActivityFavoriteBinding
import com.imaldi.animangalist.favorite.di.DaggerFavoriteComponent
import com.imaldi.animangalist.favorite.di.ViewModelFactory
import com.imaldi.animangalist.ui.detail.DetailActivity
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.launch
import javax.inject.Inject

class FavoriteActivity : AppCompatActivity() {

    @Inject
    lateinit var factory: ViewModelFactory

    private val viewModel: FavoriteViewModel by viewModels { factory }
    private lateinit var binding: ActivityFavoriteBinding
    private lateinit var catalogAdapter: CatalogAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        DaggerFavoriteComponent.builder()
            .context(this)
            .appDependencies(
                EntryPointAccessors.fromApplication(
                    applicationContext,
                    FavoriteModuleDependencies::class.java
                )
            )
            .build()
            .inject(this)

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityFavoriteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.favoriteRoot) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
        setupFilterChips()
        setupRecyclerView()
        observeFavorites()
    }

    private fun setupFilterChips() {
        binding.chipGroupType.setOnCheckedStateChangeListener { _, checkedIds ->
            val type = when (checkedIds.firstOrNull()) {
                R.id.chip_anime -> MediaType.ANIME
                R.id.chip_manga -> MediaType.MANGA
                else -> null
            }
            viewModel.setMediaTypeFilter(type)
        }
    }

    private fun setupRecyclerView() {
        catalogAdapter = CatalogAdapter { item ->
            val intent = Intent(this, DetailActivity::class.java).apply {
                putExtra(DetailActivity.EXTRA_MAL_ID, item.malId)
                putExtra(DetailActivity.EXTRA_MEDIA_TYPE, item.mediaType.name)
            }
            startActivity(intent)
        }
        binding.rvFavorite.apply {
            layoutManager = LinearLayoutManager(this@FavoriteActivity)
            adapter = catalogAdapter
        }
    }

    private fun observeFavorites() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.favoriteList.collect { list ->
                    binding.tvEmpty.isVisible = list.isEmpty()
                    binding.rvFavorite.isVisible = list.isNotEmpty()
                    catalogAdapter.submitList(list)
                }
            }
        }
    }
}
