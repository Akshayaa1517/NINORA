package com.example.ninora.core.common

sealed interface NinoraResult<out T> {
    data class Success<T>(val data: T) : NinoraResult<T>
    data class Error(val message: String, val cause: Throwable? = null) : NinoraResult<Nothing>
}
