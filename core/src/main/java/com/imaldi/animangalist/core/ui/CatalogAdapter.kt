package com.imaldi.animangalist.core.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.imaldi.animangalist.core.databinding.ItemCatalogBinding
import com.imaldi.animangalist.core.domain.model.CatalogItem
import java.util.Locale

class CatalogAdapter(
    private val onItemClick: (CatalogItem) -> Unit
) : ListAdapter<CatalogItem, CatalogAdapter.CatalogViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CatalogViewHolder {
        val binding = ItemCatalogBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CatalogViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CatalogViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class CatalogViewHolder(
        private val binding: ItemCatalogBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: CatalogItem) {
            with(binding) {
                tvTitle.text = item.title
                tvTypeStatus.text = "${item.type} • ${item.status}"
                tvScore.text = if (item.score > 0.0) {
                    String.format(Locale.US, "★ %.2f", item.score)
                } else {
                    "★ N/A"
                }
                tvGenres.text = item.genres.take(3).joinToString(", ").ifBlank { item.mediaType.label }

                Glide.with(itemView.context)
                    .load(item.imageUrl)
                    .centerCrop()
                    .into(ivPoster)

                root.setOnClickListener { onItemClick(item) }
            }
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<CatalogItem>() {
            override fun areItemsTheSame(oldItem: CatalogItem, newItem: CatalogItem): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: CatalogItem, newItem: CatalogItem): Boolean =
                oldItem == newItem
        }
    }
}
