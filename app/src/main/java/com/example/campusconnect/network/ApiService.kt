package com.example.campusconnect.network

import com.example.campusconnect.data.Club
import com.example.campusconnect.data.User
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {
    // Django Authentication Endpoints
    @POST("api/auth/login/")
    suspend fun login(@Body credentials: Map<String, String>): Response<User>

    @POST("api/auth/register/")
    suspend fun register(@Body user: User): Response<User>

    // Club Management
    @GET("api/clubs/")
    suspend fun getClubs(): Response<List<Club>>

    @POST("api/clubs/")
    suspend fun createClub(@Body club: Club): Response<Club>

    // AI Moderation (Mock endpoint for now)
    @POST("api/ai/moderate/")
    suspend fun moderateContent(@Body content: Map<String, String>): Response<Boolean>
}
