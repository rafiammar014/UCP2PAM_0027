package com.example.ucp2_0027.data.model

import com.google.gson.annotations.SerializedName

data class HewanDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("nama") val nama: String = "",
    @SerializedName("jenis") val jenis: String = "",
    @SerializedName("tanggal_lahir") val tanggalLahir: String? = null,
    @SerializedName("harga") val harga: Int = 0,
    @SerializedName("status") val status: String = STATUS_TERSEDIA,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("updatedAt") val updatedAt: String? = null
) {
    companion object {
        const val STATUS_TERSEDIA = "tersedia"
        const val STATUS_TERJUAL = "terjual"
    }
}

data class HewanRequest(
    @SerializedName("nama") val nama: String,
    @SerializedName("jenis") val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String? = null,
    @SerializedName("harga") val harga: Int,
    @SerializedName("status") val status: String? = null
)

data class HewanListResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("message") val message: String = "",
    @SerializedName("data") val data: List<HewanDto> = emptyList()
)

data class SingleHewanResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("message") val message: String = "",
    @SerializedName("data") val data: HewanDto? = null
)
