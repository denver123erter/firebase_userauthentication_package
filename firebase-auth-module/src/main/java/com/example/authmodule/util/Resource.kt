package com.example.authmodule.util

sealed class Resource<out T> {
    data class Success<out T>(val data: T) : Resource<T>()
    data class Error(val exception: Throwable, val message: String = exception.localizedMessage ?: "Unknown Error") : Resource<Nothing>()
}
