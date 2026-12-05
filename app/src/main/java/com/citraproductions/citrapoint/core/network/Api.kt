package com.citraproductions.citrapoint.core.network

import com.citraproductions.citrapoint.BuildConfig
import com.google.gson.annotations.SerializedName
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

object ApiConfig {
    const val DEFAULT_BASE_URL = "https://cp-api.atalariq.dev/api/v1/"
    val baseUrl: String get() = BuildConfig.API_BASE_URL
}

// Bentuk JSON apa adanya dari server (DTO)
data class MetaDto(@SerializedName("last_page") val lastPage: Int? = null)
data class PageDto<T>(val data: List<T>? = null, val meta: MetaDto? = null)
data class CategoryDto(val slug: String? = null, val title: String? = null)
data class PhotoDto(val url: String? = null, @SerializedName("alt_text") val altText: String? = null, val position: Int? = null)
data class PackagingDto(val title: String? = null)
data class ProductDto(
    val slug: String? = null, val title: String? = null, val description: String? = null,
    @SerializedName("price_min") val priceMin: Long? = null,
    @SerializedName("price_max") val priceMax: Long? = null,
    @SerializedName("is_featured") val isFeatured: Boolean? = null,
    val category: CategoryDto? = null,
    val packagings: List<PackagingDto>? = null,
    val photos: List<PhotoDto>? = null
)
data class FaqDto(val id: Int? = null, val question: String? = null, val answer: String? = null)
data class PortfolioDto(
    val id: Int? = null, val title: String? = null,
    @SerializedName("event_year") val eventYear: Int? = null,
    @SerializedName("event_month") val eventMonth: Int? = null,
    val description: String? = null,
    @SerializedName("is_featured") val isFeatured: Boolean? = null,
    val photos: List<PhotoDto>? = null
)
data class ProductRefDto(val slug: String? = null, val title: String? = null)
data class TestimonyDto(
    val id: Int? = null,
    @SerializedName("author_name") val authorName: String? = null,
    @SerializedName("author_context") val authorContext: String? = null,
    val content: String? = null,
    val product: ProductRefDto? = null,
    @SerializedName("upvote_count") val upvoteCount: Int? = null
)
data class SiteContentsDto(
    val about: String? = null, val address: String? = null,
    @SerializedName("operating_hours") val operatingHours: String? = null,
    val whatsapp: String? = null, val instagram: String? = null
)
data class DataDto<T>(val data: T? = null)
data class MessageDto(val message: String? = null)
data class UpvoteDto(val upvoted: Boolean? = null, @SerializedName("upvote_count") val upvoteCount: Int? = null)

data class TestimonyRequest(
    @SerializedName("author_name") val authorName: String,
    @SerializedName("author_context") val authorContext: String?,
    val content: String,
    @SerializedName("product_slug") val productSlug: String?
)
data class FaqRequest(val question: String)

interface CitraApi {
    @GET("categories") suspend fun categories(@Query("page") page: Int = 1, @Query("per_page") perPage: Int = 50): PageDto<CategoryDto>
    @GET("products") suspend fun products(@Query("page") page: Int, @Query("per_page") perPage: Int): PageDto<ProductDto>
    @GET("faqs") suspend fun faqs(@Query("page") page: Int = 1, @Query("per_page") perPage: Int = 50): PageDto<FaqDto>
    @GET("portfolios") suspend fun portfolios(@Query("page") page: Int = 1, @Query("per_page") perPage: Int = 50): PageDto<PortfolioDto>
    @GET("testimonies") suspend fun testimonies(@Query("page") page: Int = 1, @Query("sort") sort: String = "newest", @Query("per_page") perPage: Int = 50): PageDto<TestimonyDto>
    @GET("site-contents") suspend fun siteContents(): DataDto<SiteContentsDto>
    @POST("testimonies") suspend fun submitTestimony(@Body body: TestimonyRequest): MessageDto
    @POST("testimonies/{id}/upvotes") suspend fun upvote(@Path("id") id: Int): UpvoteDto
    @POST("faqs") suspend fun submitFaq(@Body body: FaqRequest): MessageDto
}

object ApiFactory {
    /** Klien bersama: timeout eksplisit supaya layar tidak menunggu tanpa batas saat jaringan buruk. */
    fun create(baseUrl: String = ApiConfig.baseUrl): CitraApi {
        val client = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .callTimeout(45, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CitraApi::class.java)
    }
}
