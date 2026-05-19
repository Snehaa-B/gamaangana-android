package com.gamaangana.network

import com.gamaangana.models.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @POST("api/auth/admin-login")
    suspend fun adminLogin(@Body body: AdminLoginRequest): Response<ApiResponse<AdminLoginResponse>>

    @POST("api/auth/register")
    suspend fun register(
        @Header("Authorization") token: String,
        @Body body: RegisterRequest
    ): Response<ApiResponse<User>>

    @GET("api/auth/me")
    suspend fun getMe(@Header("Authorization") token: String): Response<ApiResponse<User>>

    @GET("api/halls")
    suspend fun getAllHalls(): Response<ApiResponse<List<Hall>>>

    @GET("api/halls/admin/stats")
    suspend fun getAdminStats(
        @Header("Authorization") token: String
    ): Response<ApiResponse<AdminStats>>

    @GET("api/halls/{id}")
    suspend fun getHallById(@Path("id") id: Int): Response<ApiResponse<Hall>>

    @GET("api/halls/{id}/availability")
    suspend fun getHallAvailability(
        @Path("id") id: Int,
        @Query("date") date: String
    ): Response<ApiResponse<AvailabilityResponse>>

    @POST("api/halls")
    suspend fun createHall(
        @Header("Authorization") token: String,
        @Body body: CreateHallRequest
    ): Response<ApiResponse<Hall>>

    @GET("api/bookings")
    suspend fun getBookings(
        @Header("Authorization") token: String,
        @Query("status") status: String? = null,
        @Query("hallId") hallId: Int? = null
    ): Response<ApiResponse<List<Booking>>>

    @POST("api/bookings")
    suspend fun createBooking(
        @Header("Authorization") token: String,
        @Body body: CreateBookingRequest
    ): Response<ApiResponse<Booking>>

    @PATCH("api/bookings/{id}/status")
    suspend fun updateBookingStatus(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Body body: UpdateStatusRequest
    ): Response<ApiResponse<Booking>>

    @GET("api/events/upcoming")
    suspend fun getUpcomingEvents(): Response<ApiResponse<List<Event>>>

    @GET("api/maintenance")
    suspend fun getMaintenanceItems(): Response<MaintenanceListResponse>

    @PATCH("api/maintenance/{id}/funds")
    suspend fun addFunds(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Body body: AddFundsRequest
    ): Response<ApiResponse<MaintenanceItem>>
}
