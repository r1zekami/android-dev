package dev.android.lab06.ui

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.*
import androidx.navigation.fragment.findNavController
import coil.load
import coil.request.CachePolicy
import com.google.gson.Gson
import kotlinx.coroutines.launch
import dev.android.lab06.MainActivity
import dev.android.lab06.R
import dev.android.lab06.data.PokemonStat
import dev.android.lab06.databinding.FragmentDetailBinding
import java.util.Locale

class DetailFragment : Fragment(R.layout.fragment_detail) {
    private val model: DetailViewModel by viewModels {
        pokemonFactory((requireActivity() as MainActivity).repository)
    }
    private val gson = Gson()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val b = FragmentDetailBinding.bind(view)
        model.open(requireArguments().getString("pokemonKey").orEmpty())
        b.back.setOnClickListener { findNavController().popBackStack() }
        b.retry.setOnClickListener { model.load() }
        b.favorite.setOnClickListener { model.toggle() }
        b.openFavorites.setOnClickListener { findNavController().navigate(R.id.favoriteFragment) }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    model.preview.collect { preview ->
                        if (preview != null && model.state.value is ScreenState.Loading) {
                            b.name.text = preview.name.replaceFirstChar { it.uppercase() }
                            if (preview.spriteUrl.isNotBlank()) {
                                b.sprite.load(preview.spriteUrl) {
                                    networkCachePolicy(CachePolicy.DISABLED)
                                }
                            }
                        }
                    }
                }
                launch {
                    model.state.collect { state ->
                        b.progress.isVisible = state is ScreenState.Loading
                        b.retry.isVisible = state is ScreenState.Error || (state as? ScreenState.Content)?.data?.fromCache == true
                        b.favorite.isEnabled = state is ScreenState.Content
                        when (state) {
                            ScreenState.Loading -> b.status.text = "Загрузка..."
                            is ScreenState.Error -> b.status.text = state.message
                            is ScreenState.Content -> {
                                val p = state.data.pokemon
                                b.name.text = "#${p.id} ${p.name.replaceFirstChar { it.uppercase() }}"
                                b.sprite.load(p.spriteUrl) { crossfade(true) }
                                b.types.text = "Типы: ${p.types}"
                                b.measurements.text = String.format(
                                    Locale.forLanguageTag("ru-RU"),
                                    "Рост: %.1f м   ·   Вес: %.1f кг",
                                    p.height / 10.0,
                                    p.weight / 10.0
                                )
                                val labels = mapOf(
                                    "hp" to "Здоровье",
                                    "attack" to "Атака",
                                    "defense" to "Защита",
                                    "special-attack" to "Спец. атака",
                                    "special-defense" to "Спец. защита",
                                    "speed" to "Скорость"
                                )
                                val stats = gson.fromJson(p.statsJson, Array<PokemonStat>::class.java).orEmpty()
                                b.stats.text = stats.joinToString("\n") {
                                    "${labels[it.stat.name] ?: it.stat.name}: ${it.value}"
                                }
                                b.status.text = if (state.data.fromCache) {
                                    "Нет сети. Показаны сохранённые данные."
                                } else {
                                    "Данные PokeAPI"
                                }
                            }
                        }
                    }
                }
                launch {
                    model.isFavorite.collect { isFav ->
                        b.favorite.text = if (isFav) "В избранном · убрать" else "В избранное"
                    }
                }
                launch {
                    model.message.collect { message ->
                        if (message != null) {
                            b.status.text = message
                        }
                    }
                }
            }
        }
    }
}
