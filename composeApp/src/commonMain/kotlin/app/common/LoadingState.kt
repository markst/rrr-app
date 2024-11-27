package app.common

sealed class LoadingState<out T> {
    object Loading : LoadingState<Nothing>()
    data class Loaded<out T>(val data: T) : LoadingState<T>()
    data class Error(val exception: Throwable) : LoadingState<Nothing>()
}
