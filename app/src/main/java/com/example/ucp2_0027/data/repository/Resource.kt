package com.example.ucp2_0027.data.repository

import com.example.ucp2_0027.data.model.ErrorResponse
import com.google.gson.Gson
import okhttp3.ResponseBody
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

sealed class Resource<out T> {
    data object Loading : Resource<Nothing>()
    data class Success<out T>(val data: T) : Resource<T>()
    data class Error(
        val message: String,
        val code: Int? = null,
        val isUnauthorized: Boolean = false
    ) : Resource<Nothing>()
}

private val errorGson = Gson()

fun parseErrorMessage(errorBody: ResponseBody?): String {
    if (errorBody == null) {
        return "Terjadi kesalahan pada server. Silakan coba lagi."
    }

    return try {
        val rawJson = errorBody.string()
        if (rawJson.isBlank()) {
            return "Terjadi kesalahan pada server. Silakan coba lagi."
        }

        val parsed = errorGson.fromJson(rawJson, ErrorResponse::class.java)
        val validationMessages = parsed?.errors
            ?.mapNotNull { item -> item.msg.trim().takeIf { it.isNotEmpty() } }
            ?.distinct()
            .orEmpty()

        when {
            validationMessages.isNotEmpty() -> validationMessages.joinToString("\n")
            !parsed?.message.isNullOrBlank() -> parsed.message.trim()
            !parsed?.error.isNullOrBlank() -> parsed.error.trim()
            else -> "Permintaan gagal diproses oleh server."
        }
    } catch (_: Exception) {
        "Terjadi kesalahan saat membaca respons server."
    }
}

fun mapNetworkException(throwable: Throwable): String {
    return when (throwable) {
        is SocketTimeoutException ->
            "Koneksi ke server melebihi batas waktu. Silakan coba lagi."
        is ConnectException, is UnknownHostException ->
            "Tidak dapat terhubung ke server. Pastikan server backend sedang berjalan."
        is IOException ->
            "Gangguan jaringan. Periksa koneksi internet Anda lalu coba lagi."
        else ->
            throwable.localizedMessage?.takeIf { it.isNotBlank() }
                ?: "Terjadi kesalahan yang tidak terduga."
    }
}
