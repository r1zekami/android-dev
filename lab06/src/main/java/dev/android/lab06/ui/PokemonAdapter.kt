package dev.android.lab06.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import coil.request.CachePolicy
import dev.android.lab06.databinding.ItemPokemonBinding

data class PokemonRow(val key: String, val name: String, val sprite: String = "")
class PokemonAdapter(private val onClick: (PokemonRow) -> Unit, private val onRemove: ((PokemonRow) -> Unit)? = null) :
    ListAdapter<PokemonRow, PokemonAdapter.Holder>(object : DiffUtil.ItemCallback<PokemonRow>() {
        override fun areItemsTheSame(a: PokemonRow, b: PokemonRow) = a.key == b.key
        override fun areContentsTheSame(a: PokemonRow, b: PokemonRow) = a == b
    }) {
    class Holder(val binding: ItemPokemonBinding) : RecyclerView.ViewHolder(binding.root)
    override fun onCreateViewHolder(parent: ViewGroup, type: Int) = Holder(ItemPokemonBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = getItem(position)
        holder.binding.apply {
            name.text = item.name.replaceFirstChar { it.uppercase() }
            if (item.sprite.isNotBlank()) {
                sprite.isVisible = true
                sprite.load(item.sprite) {
                    networkCachePolicy(CachePolicy.DISABLED)
                    crossfade(true)
                }
            } else {
                sprite.isVisible = false
                sprite.setImageDrawable(null)
            }
            root.setOnClickListener { onClick(item) }
            remove.isVisible = onRemove != null
            remove.setOnClickListener { onRemove?.invoke(item) }
        }
    }
}
