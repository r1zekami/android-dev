package dev.android.lab04

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import dev.android.lab04.data.AppDatabase
import dev.android.lab04.data.Task

class TaskViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).taskDao()
    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    val tasks = dao.observeAll()
        .catch {
            _error.value = "Не удалось прочитать задачи"
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun add(title: String) {
        if (title.isNotBlank()) {
            modify { dao.insert(Task(title = title.trim())) }
        }
    }

    fun toggle(task: Task) = modify { dao.update(task.copy(isDone = !task.isDone)) }

    fun delete(task: Task) = modify { dao.delete(task) }

    fun clearError() {
        _error.value = null
    }

    private fun modify(block: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _error.value = "Не удалось сохранить изменение"
            }
        }
    }
}
