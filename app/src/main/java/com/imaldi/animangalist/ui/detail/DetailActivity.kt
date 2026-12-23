package com.imaldi.animangalist.ui.detail

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.bumptech.glide.Glide
import com.google.android.material.chip.Chip
import com.imaldi.animangalist.R
import com.imaldi.animangalist.core.domain.model.CatalogItem
import com.imaldi.animangalist.core.domain.model.MediaType
import com.imaldi.animangalist.core.utils.Resource
import com.imaldi.animangalist.databinding.ActivityDetailBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding
    private val viewModel: DetailViewModel by viewModels()
    private var currentItem: CatalogItem? = null
    private var currentFavorite: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.detailRoot) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val malId = intent.getIntExtra(EXTRA_MAL_ID, -1)
        val mediaTypeName = intent.getStringExtra(EXTRA_MEDIA_TYPE) ?: MediaType.ANIME.name
        val mediaType = runCatching { MediaType.valueOf(mediaTypeName) }.getOrDefault(MediaType.ANIME)

        if (malId <= 0) {
            finish()
            return
        }

        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
        binding.btnRetry.setOnClickListener { viewModel.retry() }
        binding.fabFavorite.setOnClickListener {
            currentItem?.let { item ->
                val nextState = !currentFavorite
                viewModel.toggleFavorite(item, currentFavorite)
                val msgRes = if (nextState) R.string.added_to_favorite else R.string.removed_from_favorite
                Toast.makeText(this, getString(msgRes), Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.loadDetail(mediaType, malId)
        observeViewModel()
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.detailState.collect { resource ->
                        when (resource) {
                            is Resource.Loading -> {
                                val cached = resource.data
                                if (cached != null) {
                                    currentItem = cached
                                    binding.progressBar.isVisible = false
                                    binding.scrollContent.isVisible = true
                                    binding.fabFavorite.isVisible = true
                                    binding.layoutError.isVisible = false
                                    bindDetail(cached)
                                } else {
                                    binding.progressBar.isVisible = true
                                    binding.scrollContent.isVisible = false
                                    binding.layoutError.isVisible = false
                                    binding.fabFavorite.isVisible = false
                                }
                            }
                            is Resource.Success -> {
                                binding.progressBar.isVisible = false
                                binding.layoutError.isVisible = false
                                val item = resource.data
                                if (item != null) {
                                    currentItem = item
                                    binding.scrollContent.isVisible = true
                                    binding.fabFavorite.isVisible = true
                                    bindDetail(item)
                                }
                            }
                            is Resource.Error -> {
                                binding.progressBar.isVisible = false
                                val cached = resource.data
                                if (cached != null) {
                                    currentItem = cached
                                    binding.scrollContent.isVisible = true
                                    binding.fabFavorite.isVisible = true
                                    binding.layoutError.isVisible = false
                                    bindDetail(cached)
                                    Toast.makeText(
                                        this@DetailActivity,
                                        resource.message ?: getString(R.string.error_generic),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                } else {
                                    binding.scrollContent.isVisible = false
                                    binding.fabFavorite.isVisible = false
                                    binding.layoutError.isVisible = true
                                    binding.tvErrorMessage.text = resource.message ?: getString(R.string.error_generic)
                                }
                            }
                        }
                    }
                }

                launch {
                    viewModel.isFavorite.collect { isFav ->
                        currentFavorite = isFav
                        val iconRes = if (isFav) R.drawable.ic_favorite else R.drawable.ic_favorite_border
                        binding.fabFavorite.setImageResource(iconRes)
                    }
                }
            }
        }
    }

    private fun bindDetail(item: CatalogItem) {
        with(binding) {
            toolbar.title = item.title
            tvTitle.text = item.title
            tvTitleJp.text = item.titleJapanese
            tvTitleJp.isVisible = item.titleJapanese.isNotBlank()

            val scoreText = if (item.score > 0.0) {
                getString(R.string.score_format, item.score)
            } else {
                getString(R.string.score_na)
            }
            val rankText = if (item.rank > 0) {
                getString(R.string.rank_format, item.rank)
            } else {
                getString(R.string.rank_unranked)
            }
            tvScoreRank.text = getString(R.string.score_rank_format, scoreText, rankText)

            val countText = when (item.mediaType) {
                MediaType.ANIME -> if (item.episodesOrChapters > 0) {
                    getString(R.string.episodes_format, item.episodesOrChapters)
                } else {
                    getString(R.string.episodes_unknown)
                }
                MediaType.MANGA -> {
                    val ch = if (item.episodesOrChapters > 0) {
                        getString(R.string.chapters_format, item.episodesOrChapters)
                    } else {
                        getString(R.string.chapters_unknown)
                    }
                    val vol = if (item.volumes > 0) {
                        getString(R.string.volumes_suffix, item.volumes)
                    } else {
                        ""
                    }
                    "$ch$vol"
                }
            }
            tvMeta.text = getString(R.string.detail_meta_format, item.type, countText, item.status)

            tvCreatorsLabel.setText(
                if (item.mediaType == MediaType.ANIME) R.string.creators_anime_label else R.string.creators_manga_label
            )
            tvCreators.text = item.creators.joinToString(", ").ifBlank { "-" }
            tvSynopsis.text = item.synopsis

            chipGroupGenres.removeAllViews()
            item.genres.forEach { genre ->
                val chip = Chip(this@DetailActivity).apply {
                    text = genre
                    isClickable = false
                }
                chipGroupGenres.addView(chip)
            }

            Glide.with(this@DetailActivity)
                .load(item.imageUrl)
                .centerCrop()
                .into(ivPoster)
        }
    }

    companion object {
        const val EXTRA_MAL_ID = "extra_mal_id"
        const val EXTRA_MEDIA_TYPE = "extra_media_type"
    }
}
