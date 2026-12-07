package com.example.ucp2_0027.data.repository

import com.example.ucp2_0027.data.model.HewanDto
import com.example.ucp2_0027.data.model.HewanRequest
import com.example.ucp2_0027.data.remote.ApiService
import retrofit2.Response

class HewanRepository(
    private val apiService: ApiService
) {

    suspend fun getAllHewan(): Resource<List<HewanDto>> {
        return try {
            val response = apiService.getAllHewan()
            val body = response.body()

            if (response.isSuccessful && body != null) {
                Resource.Success(body.data)
            } else {
                buildHttpError(response)
            }
        } catch (e: Exception) {
            Resource.Error(message = mapNetworkException(e))
        }
    }

    suspend fun getHewanById(id: Int): Resource<HewanDto> {
        return try {
            val response = apiService.getHewanById(id)
            val body = response.body()

            if (response.isSuccessful && body?.data != null) {
                Resource.Success(body.data)
            } else if (response.isSuccessful) {
                Resource.Error(
                    message = body?.message?.takeIf { it.isNotBlank() }
                        ?: "Data hewan tidak ditemukan.",
                    code = response.code()
                )
            } else {
                buildHttpError(response)
            }
        } catch (e: Exception) {
            Resource.Error(message = mapNetworkException(e))
        }
    }

    suspend fun createHewan(request: HewanRequest): Resource<HewanDto> {
        return try {
            val response = apiService.createHewan(request)
            val body = response.body()

            if (response.isSuccessful && body?.data != null) {
                Resource.Success(body.data)
            } else if (response.isSuccessful) {
                Resource.Error(
                    message = "Gagal membaca data hewan yang baru ditambahkan.",
                    code = response.code()
                )
            } else {
                buildHttpError(response)
            }
        } catch (e: Exception) {
            Resource.Error(message = mapNetworkException(e))
        }
    }

    suspend fun updateHewan(id: Int, request: HewanRequest): Resource<HewanDto> {
        return try {
            val response = apiService.updateHewan(id, request)
            val body = response.body()

            if (response.isSuccessful && body?.data != null) {
                Resource.Success(body.data)
            } else if (response.isSuccessful) {
                Resource.Error(
                    message = "Gagal membaca data hewan hasil pembaruan.",
                    code = response.code()
                )
            } else {
                buildHttpError(response)
            }
        } catch (e: Exception) {
            Resource.Error(message = mapNetworkException(e))
        }
    }

    suspend fun deleteHewan(id: Int): Resource<String> {
        return try {
            val response = apiService.deleteHewan(id)
            val body = response.body()

            if (response.isSuccessful && body != null) {
                val successMsg = body.message.ifBlank { "Data hewan berhasil dihapus" }
                Resource.Success(successMsg)
            } else {
                buildHttpError(response)
            }
        } catch (e: Exception) {
            Resource.Error(message = mapNetworkException(e))
        }
    }

    private fun <T> buildHttpError(response: Response<T>): Resource.Error {
        val code = response.code()
        val isUnauthorized = code == 401 || code == 403
        val serverMessage = parseErrorMessage(response.errorBody())
        val finalMessage = if (isUnauthorized) {
            "Sesi Anda telah berakhir. Silakan masuk kembali."
        } else {
            serverMessage
        }
        return Resource.Error(
            message = finalMessage,
            code = code,
            isUnauthorized = isUnauthorized
        )
    }
}
