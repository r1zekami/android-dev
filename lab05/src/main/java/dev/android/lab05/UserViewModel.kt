package dev.android.lab05
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import dev.android.lab05.data.*
import java.io.IOException

sealed interface UserState {
    data object Loading : UserState
    data class Content(val users: List<User>) : UserState
    data class Error(val message: String) : UserState
}
class UserViewModel(private val repository: UserRepository = UserRepository()) : ViewModel() {
    private val _state = MutableStateFlow<UserState>(UserState.Loading)
    val state = _state.asStateFlow()
    private var request: Job? = null

    init {
        load()
    }

    fun load() {
        request?.cancel()
        request = viewModelScope.launch {
            _state.value = UserState.Loading
            try {
                _state.value = UserState.Content(repository.getUsers())
            } catch (e: CancellationException) {
                throw e
            } catch (_: IOException) {
                _state.value = UserState.Error("Нет соединения с сервером. Проверьте интернет и повторите запрос.")
            } catch (_: Exception) {
                _state.value = UserState.Error("Не удалось загрузить пользователей. Попробуйте ещё раз.")
            }
        }
    }
}
