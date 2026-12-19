package dev.android.lab06.ui

import androidx.lifecycle.*
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import retrofit2.HttpException
import dev.android.lab06.data.*

fun errorMessage(e: Exception): String = when {
    e is HttpException && e.code() == 404 -> "Покемон не найден"
    else -> "Не удалось загрузить данные. Проверьте соединение и повторите."
}
class ListViewModel(private val repo: PokemonRepository, private val saved: SavedStateHandle) : ViewModel() {
    private val _state = MutableStateFlow<ScreenState<List<PokemonListEntity>>>(ScreenState.Loading)
    val state = _state.asStateFlow()
    var offset: Int = saved["offset"] ?: 0; private set
    var query: String = saved["query"] ?: ""; private set
    private var request: Job? = null
    init { if (query.isBlank()) load() else search(query) }
    fun load(refresh: Boolean = false) {
        request?.cancel(); query = ""; saved["query"] = ""
        request = viewModelScope.launch {
            _state.value = ScreenState.Loading
            try {
                val cached = repo.cachedPage(offset)
                if (cached.isNotEmpty()) _state.value = ScreenState.Content(cached, if (refresh) "Обновляется..." else "Страница из кеша")
                val page = repo.getListPage(offset, refresh)
                _state.value = ScreenState.Content(page)
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) {
                val cached = repo.cachedPage(offset)
                _state.value = if (cached.isNotEmpty()) ScreenState.Content(cached, "Нет сети. Показан кеш страницы.") else ScreenState.Error(errorMessage(e))
            }
        }
    }
    fun page(delta: Int) { offset = (offset + delta * 20).coerceAtLeast(0); saved["offset"] = offset; load() }
    fun search(text: String) {
        val key = text.trim().lowercase(java.util.Locale.ROOT)
        if (key.isEmpty()) { load(); return }
        request?.cancel(); query = key; saved["query"] = key
        request = viewModelScope.launch {
            _state.value = ScreenState.Loading
            try {
                val result = repo.getDetail(key)
                _state.value = ScreenState.Content(listOf(PokemonListEntity(result.pokemon.name,
                    "https://pokeapi.co/api/v2/pokemon/${result.pokemon.id}/", -1)), if (result.fromCache) "Результат из кеша" else null)
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { _state.value = ScreenState.Error(errorMessage(e)) }
        }
    }
    fun retry() { if (query.isBlank()) load(true) else search(query) }
}
class DetailViewModel(private val repo: PokemonRepository, private val saved: SavedStateHandle) : ViewModel() {
    private val _state = MutableStateFlow<ScreenState<DetailResult>>(ScreenState.Loading)
    val state = _state.asStateFlow()
    private val _favorite = MutableStateFlow(false)
    val isFavorite = _favorite.asStateFlow()
    private val _message = MutableStateFlow<String?>(null)
    val message = _message.asStateFlow()
    private val _preview = MutableStateFlow<FavoriteEntity?>(null)
    val preview = _preview.asStateFlow()
    private var request: Job? = null
    private var favoriteJob: Job? = null
    private var toggleJob: Job? = null
    private var key: String? = null
    fun open(value: String) {
        if (key == value) return
        key = value; saved["key"] = value
        load()
    }
    fun load() {
        val value = key ?: saved.get<String>("key") ?: return
        request?.cancel()
        request = viewModelScope.launch {
            _state.value = ScreenState.Loading
            try {
                _preview.value = value.toIntOrNull()?.let { repo.favorite(it) }
                val result = repo.getDetail(value)
                _state.value = ScreenState.Content(result)
                favoriteJob?.cancel()
                favoriteJob = viewModelScope.launch { repo.isFavorite(result.pokemon.id).collect { _favorite.value = it } }
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { _state.value = ScreenState.Error(errorMessage(e)) }
        }
    }
    fun toggle() {
        val p = (_state.value as? ScreenState.Content)?.data?.pokemon ?: return
        if (toggleJob?.isActive == true) return
        toggleJob = viewModelScope.launch {
            try { repo.toggleFavorite(p); _message.value = null }
            catch (e: CancellationException) { throw e }
            catch (_: Exception) { _message.value = "Не удалось изменить избранное" }
        }
    }
}
class FavoriteViewModel(private val repo: PokemonRepository) : ViewModel() {
    val state: StateFlow<ScreenState<List<FavoriteEntity>>> = repo.observeFavorites()
        .map<List<FavoriteEntity>, ScreenState<List<FavoriteEntity>>> { ScreenState.Content(it) }
        .catch { emit(ScreenState.Error("Не удалось прочитать избранное")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ScreenState.Loading)
    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()
    fun remove(id: Int) { viewModelScope.launch {
        try { repo.removeFavorite(id); _error.value = null }
        catch (e: CancellationException) { throw e }
        catch (_: Exception) { _error.value = "Не удалось удалить из избранного" }
    } }
}

fun pokemonFactory(repo: PokemonRepository) = viewModelFactory {
    initializer { ListViewModel(repo, createSavedStateHandle()) }
    initializer { DetailViewModel(repo, createSavedStateHandle()) }
    initializer { FavoriteViewModel(repo) }
}
