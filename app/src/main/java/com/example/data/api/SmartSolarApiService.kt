package com.example.data.api

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit service containing ONLY the approved, implemented endpoints listed in Section 22.
 * Do NOT add unverified routes (such as PATCH/DELETE seller products, DELETE addresses,
 * /orders/{id}/cancel-request, or GET /support/tickets). See API_GAPS_REPORT.md.
 */
interface SmartSolarApiService {

    // Platform & Meta
    @GET("app/settings")
    suspend fun getAppSettings(): Response<ApiEnvelope<AppSettingsData>>

    @GET("meta/yemen-cities")
    suspend fun getYemenCities(): Response<ApiEnvelope<YemenCitiesData>>

    // Auth
    @POST("auth/register")
    suspend fun registerCustomer(@Body request: RegisterCustomerRequest): Response<ApiEnvelope<AuthData>>

    @Multipart
    @POST("auth/register-partner")
    suspend fun registerPartner(
        @Part parts: List<MultipartBody.Part>,
        @Part files: List<MultipartBody.Part>,
    ): Response<ApiEnvelope<AuthData>>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ApiEnvelope<AuthData>>

    @POST("auth/logout")
    suspend fun logout(): Response<ApiEnvelope<Unit>>

    // Profile
    @GET("profile")
    suspend fun getProfile(): Response<ApiEnvelope<UserProfile>>

    @Multipart
    @POST("profile/complete")
    suspend fun completeProfile(
        @Part parts: List<MultipartBody.Part>,
        @Part files: List<MultipartBody.Part>,
    ): Response<ApiEnvelope<UserProfile>>

    // Catalog
    @GET("categories")
    suspend fun getCategories(): Response<ApiEnvelope<List<CategoryItem>>>

    @GET("products")
    suspend fun getProducts(
        @Query("category_id") categoryId: Long? = null,
        @Query("currency") currency: String? = null,
        @Query("q") query: String? = null,
    ): Response<ApiEnvelope<List<ProductItem>>>

    // Addresses
    @GET("addresses")
    suspend fun getAddresses(): Response<ApiEnvelope<List<AddressItem>>>

    @POST("addresses")
    suspend fun createAddress(@Body request: CreateAddressRequest): Response<ApiEnvelope<AddressItem>>

    // Join applications
    @Multipart
    @POST("join-applications")
    suspend fun submitJoinApplication(
        @Part parts: List<MultipartBody.Part>,
        @Part files: List<MultipartBody.Part>,
    ): Response<ApiEnvelope<Map<String, Any>>>

    // Orders
    @GET("orders")
    suspend fun getOrders(): Response<ApiEnvelope<List<OrderSummary>>>

    @POST("orders")
    suspend fun createProductOrder(@Body request: CreateProductOrderRequest): Response<ApiEnvelope<OrderSummary>>

    @POST("orders")
    suspend fun createServiceOrder(@Body request: CreateServiceOrderRequest): Response<ApiEnvelope<OrderSummary>>

    @POST("orders/request-deletion")
    suspend fun requestOrderDeletion(@Body request: OrderDeletionRequest): Response<ApiEnvelope<Unit>>

    @POST("orders/confirm-received")
    suspend fun confirmOrderReceived(@Body request: ConfirmOrderReceivedRequest): Response<ApiEnvelope<Unit>>

    // Solar Designs
    @POST("solar-designs")
    suspend fun submitSolarDesign(@Body request: SolarDesignRequest): Response<ApiEnvelope<SolarDesignResult>>

    // Seller
    @GET("seller/products")
    suspend fun getSellerProducts(): Response<ApiEnvelope<List<ProductItem>>>

    @Multipart
    @POST("seller/products")
    suspend fun createSellerProduct(
        @Part("sku") sku: RequestBody,
        @Part("name") name: RequestBody,
        @Part("category_id") categoryId: RequestBody,
        @Part("description") description: RequestBody,
        @Part("price") price: RequestBody,
        @Part("currency_code") currencyCode: RequestBody,
        @Part("stock_qty") stockQty: RequestBody,
        @Part("warranty_years") warrantyYears: RequestBody,
        @Part images: List<MultipartBody.Part>,
    ): Response<ApiEnvelope<ProductItem>>

    @GET("seller/orders")
    suspend fun getSellerOrders(): Response<ApiEnvelope<List<SellerOrderSummary>>>

    @POST("seller/orders/{id}/status")
    suspend fun updateSellerOrderStatus(
        @Path("id") subOrderId: Long,
        @Body request: UpdateSellerOrderStatusRequest,
    ): Response<ApiEnvelope<SellerOrderSummary>>

    // Engineer
    @POST("engineer/availability")
    suspend fun updateEngineerAvailability(
        @Body request: UpdateAvailabilityRequest,
    ): Response<ApiEnvelope<Unit>>

    @GET("engineer/tasks")
    suspend fun getEngineerTasks(): Response<ApiEnvelope<List<EngineerTaskItem>>>

    @POST("engineer/tasks/{id}/accept")
    suspend fun acceptEngineerTask(@Path("id") taskId: Long): Response<ApiEnvelope<Unit>>

    @POST("engineer/tasks/{id}/reject")
    suspend fun rejectEngineerTask(
        @Path("id") taskId: Long,
        @Body request: RejectTaskRequest,
    ): Response<ApiEnvelope<Unit>>

    @POST("engineer/tasks/{id}/start")
    suspend fun startEngineerTask(@Path("id") taskId: Long): Response<ApiEnvelope<Unit>>

    // Task-bound report format: report_text, before_image, after_image
    @Multipart
    @POST("engineer/tasks/{id}/report")
    suspend fun submitTaskReport(
        @Path("id") taskId: Long,
        @Part("report_text") reportText: RequestBody,
        @Part beforeImage: MultipartBody.Part?,
        @Part afterImage: MultipartBody.Part?,
    ): Response<ApiEnvelope<Unit>>

    // General multipart report format: service_request_id, report_text, before_images[], after_images[]
    @Multipart
    @POST("engineer/tasks/report")
    suspend fun submitGeneralTaskReport(
        @Part("service_request_id") serviceRequestId: RequestBody,
        @Part("report_text") reportText: RequestBody,
        @Part beforeImages: List<MultipartBody.Part>,
        @Part afterImages: List<MultipartBody.Part>,
    ): Response<ApiEnvelope<Unit>>

    // Notifications, Balances, Reviews, Support
    @GET("notifications")
    suspend fun getNotifications(): Response<ApiEnvelope<List<NotificationItem>>>

    @GET("balances")
    suspend fun getBalances(): Response<ApiEnvelope<List<BalanceItem>>>

    @POST("reviews")
    suspend fun submitReview(@Body request: ReviewRequest): Response<ApiEnvelope<Unit>>

    @POST("support/tickets")
    suspend fun createSupportTicket(
        @Body request: SupportTicketRequest,
    ): Response<ApiEnvelope<SupportTicketResult>>
}
