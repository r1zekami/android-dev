package dev.android.lab06.ui
sealed interface ScreenState<out T> {
    data object Loading : ScreenState<Nothing>
    data class Content<T>(val data: T, val notice: String? = null) : ScreenState<T>
    data class Error(val message: String) : ScreenState<Nothing>
}
