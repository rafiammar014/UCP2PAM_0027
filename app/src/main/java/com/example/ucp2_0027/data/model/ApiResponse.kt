package com.example.ucp2_0027.data.model

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("message") val message: String = "",
    @SerializedName("data") val data: T? = null
)

data class ErrorResponse(
    @SerializedName("success") val success: Boolean? = false,
    @SerializedName("message") val message: String? = null,
    @SerializedName("error") val error: String? = null,
    @SerializedName("errors") val errors: List<ValidationErrorItem>? = null
)

data class ValidationErrorItem(
    @SerializedName("type") val type: String? = null,
    @SerializedName("value") val value: String? = null,
    @SerializedName("msg") val msg: String = "",
    @SerializedName("path") val path: String? = null,
    @SerializedName("location") val location: String? = null
)
