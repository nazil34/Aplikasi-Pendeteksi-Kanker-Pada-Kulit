package com.dicoding.asclepius.utils

sealed class ResultUtils<out R> private constructor() {
    data class Success<out T>(val data: T) : ResultUtils<T>()
    data class Error(val error: String) : ResultUtils<Nothing>()
    data object Loading : ResultUtils<Nothing>()
}