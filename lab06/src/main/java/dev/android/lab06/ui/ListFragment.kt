package dev.android.lab06.ui

import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.coroutines.launch
import dev.android.lab06.MainActivity
import dev.android.lab06.R
import dev.android.lab06.databinding.FragmentListBinding

class ListFragment : Fragment(R.layout.fragment_list) {
    private val model: ListViewModel by viewModels {
        pokemonFactory((requireActivity() as MainActivity).repository)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val b = FragmentListBinding.bind(view)
        val adapter = PokemonAdapter(
            onClick = { findNavController().navigate(R.id.detailFragment, bundleOf("pokemonKey" to it.key)) }
        )
        b.list.layoutManager = LinearLayoutManager(requireContext())
        b.list.adapter = adapter
        b.query.setText(model.query)

        b.search.setOnClickListener { model.search(b.query.text.toString()) }
        b.query.setOnEditorActionListener { _, action, _ ->
            if (action == EditorInfo.IME_ACTION_SEARCH) {
                model.search(b.query.text.toString())
                true
            } else {
                false
            }
        }
        b.favorites.setOnClickListener { findNavController().navigate(R.id.favoriteFragment) }
        b.previous.setOnClickListener { model.page(-1) }
        b.next.setOnClickListener { model.page(1) }
        b.refresh.setOnClickListener {
            b.query.setText("")
            model.load(true)
        }
        b.retry.setOnClickListener { model.retry() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                model.state.collect { state ->
                    val content = state as? ScreenState.Content
                    b.progress.isVisible = state is ScreenState.Loading
                    b.retry.isVisible = state is ScreenState.Error || content?.notice?.contains("Нет сети") == true
                    b.status.text = when (state) {
                        ScreenState.Loading -> "Загрузка..."
                        is ScreenState.Error -> state.message
                        is ScreenState.Content -> state.notice ?: if (state.data.isEmpty()) {
                            "Покемонов больше нет"
                        } else {
                            "Выберите покемона"
                        }
                    }
                    adapter.submitList(content?.data?.map { PokemonRow(it.name, it.name) }.orEmpty())
                    b.page.text = if (model.query.isBlank()) "Страница ${model.offset / 20 + 1}" else "Поиск"
                    b.previous.isEnabled = model.query.isBlank() && model.offset > 0 && state !is ScreenState.Loading
                    b.next.isEnabled = model.query.isBlank() && state !is ScreenState.Loading && (content?.data?.size ?: 0) >= 20
                }
            }
        }
    }
}
