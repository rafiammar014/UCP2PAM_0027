package com.example.ucp2_0027.data.remote

import com.example.ucp2_0027.data.model.AuthResponse
import com.example.ucp2_0027.data.model.HewanListResponse
import com.example.ucp2_0027.data.model.HewanRequest
import com.example.ucp2_0027.data.model.LoginRequest
import com.example.ucp2_0027.data.model.RegisterRequest
import com.example.ucp2_0027.data.model.SingleHewanResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {

    @POST("auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<AuthResponse>

    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<AuthResponse>

    @GET("hewan")
    suspend fun getAllHewan(): Response<HewanListResponse>

    @GET("hewan/{id}")
    suspend fun getHewanById(
        @Path("id") id: Int
    ): Response<SingleHewanResponse>

    @POST("hewan")
    suspend fun createHewan(
        @Body request: HewanRequest
    ): Response<SingleHewanResponse>

    @PUT("hewan/{id}")
    suspend fun updateHewan(
        @Path("id") id: Int,
        @Body request: HewanRequest
    ): Response<SingleHewanResponse>

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(
        @Path("id") id: Int
    ): Response<SingleHewanResponse>
}
