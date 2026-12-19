package dev.android.lab06.ui

import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.*
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.coroutines.launch
import dev.android.lab06.MainActivity
import dev.android.lab06.R
import dev.android.lab06.databinding.FragmentFavoriteBinding

class FavoriteFragment : Fragment(R.layout.fragment_favorite) {
    private val model: FavoriteViewModel by viewModels {
        pokemonFactory((requireActivity() as MainActivity).repository)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val b = FragmentFavoriteBinding.bind(view)
        b.back.setOnClickListener { findNavController().popBackStack() }

        val adapter = PokemonAdapter(
            onClick = { findNavController().navigate(R.id.detailFragment, bundleOf("pokemonKey" to it.key)) },
            onRemove = { model.remove(it.key.toInt()) }
        )
        b.list.layoutManager = LinearLayoutManager(requireContext())
        b.list.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    model.state.collect { state ->
                        b.progress.isVisible = state is ScreenState.Loading
                        b.status.text = when (state) {
                            ScreenState.Loading -> "Загрузка..."
                            is ScreenState.Error -> state.message
                            is ScreenState.Content -> if (state.data.isEmpty()) {
                                "Пока пусто. Добавьте покемона на экране деталей."
                            } else {
                                "Сохранено на устройстве"
                            }
                        }
                        val rows = (state as? ScreenState.Content)?.data
                            ?.map { PokemonRow(it.pokemonId.toString(), it.name, it.spriteUrl) }
                            .orEmpty()
                        adapter.submitList(rows)
                    }
                }
                launch {
                    model.error.collect { message ->
                        if (message != null) {
                            b.status.text = message
                        }
                    }
                }
            }
        }
    }
}
