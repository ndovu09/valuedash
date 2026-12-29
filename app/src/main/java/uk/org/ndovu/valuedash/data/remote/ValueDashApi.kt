package uk.org.ndovu.valuedash.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

/**
 * ndovu.org.uk/grocery Open Data API v1 (JSON). Every route goes through `api/v1/?r=<route>`,
 * which works with or without URL rewriting on the server.
 * Product lookups (Open Food Facts, USDA, GS1) run on the server, so the phone never contacts them directly.
 */
interface ValueDashApi {

    @GET("grocery/api/v1/")
    suspend fun product(@Query("r") route: String, @Query("lang") lang: String = "en"): Response<ApiEnvelope<ProductDto>>

    @GET("grocery/api/v1/")
    suspend fun productPrices(
        @Query("r") route: String,
        @Query("lat") lat: Double? = null,
        @Query("lng") lng: Double? = null,
        @Query("radius") radius: Double? = null
    ): Response<ApiEnvelope<ProductPricesDto>>

    /** Every shop that has community prices (name, position, number of prices). */
    @GET("grocery/api/v1/")
    suspend fun storesWithPrices(@Query("r") route: String = "stores"): Response<ApiEnvelope<List<StoreWithPricesDto>>>

    @GET("grocery/api/v1/")
    suspend fun alternatives(@Query("r") route: String): Response<ApiEnvelope<List<AlternativeDto>>>

    @GET("grocery/api/v1/")
    suspend fun wanted(
        @Query("r") route: String = "wanted",
        @Query("store_id") storeId: Int? = null,
        @Query("lat") lat: Double? = null,
        @Query("lng") lng: Double? = null,
        @Query("radius") radius: Double? = 15.0
    ): Response<ApiEnvelope<WantedDto>>

    @GET("grocery/api/v1/")
    suspend fun impact(@Query("r") route: String = "impact", @Query("username") username: String): Response<ApiEnvelope<ImpactDto>>

    @GET("grocery/api/v1/")
    suspend fun team(@Query("r") route: String): Response<ApiEnvelope<TeamDto>>

    @GET("grocery/api/v1/")
    suspend fun leaderboard(
        @Query("r") route: String = "leaderboard",
        @Query("period") period: String = "week",
        @Query("team") team: String? = null,
        @Query("username") username: String? = null
    ): Response<ApiEnvelope<LeaderboardDto>>

    @POST("grocery/api/v1/")
    suspend fun leaderboardOptIn(@Query("r") route: String = "leaderboard/optin", @Body body: Map<String, @JvmSuppressWildcards Any>): Response<SimpleResponse>

    @POST("grocery/api/v1/")
    suspend fun postPriceBatch(@Query("r") route: String = "prices/batch", @Body body: BatchRequest): Response<BatchResponse>

    @POST("grocery/api/v1/")
    suspend fun confirmPrice(@Query("r") route: String, @Body body: Map<String, String>): Response<SimpleResponse>

    @POST("grocery/api/v1/")
    suspend fun reportPrice(@Query("r") route: String, @Body body: Map<String, String>): Response<SimpleResponse>

    /** Product details from a label. Null values are left out of the JSON (unknown stays unknown). */
    @POST("grocery/api/v1/")
    suspend fun postProduct(@Query("r") route: String = "products", @Body body: Map<String, @JvmSuppressWildcards Any?>): Response<SimpleResponse>

    companion object {
        private const val BASE_URL = "https://ndovu.org.uk/"

        fun create(): ValueDashApi = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ValueDashApi::class.java)

        fun productRoute(barcode: String) = "products/$barcode"
        fun pricesRoute(barcode: String) = "products/$barcode/prices"
        fun alternativesRoute(barcode: String) = "products/$barcode/alternatives"
        fun confirmRoute(priceId: Int) = "prices/$priceId/confirm"
        fun reportRoute(priceId: Int) = "prices/$priceId/report"
        fun teamRoute(code: String) = "teams/${code.trim().uppercase()}"
    }
}

data class ApiEnvelope<T>(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("data") val data: T? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("meta") val meta: Map<String, Any?>? = null
)

data class UnitPriceDto(
    @SerializedName("value") val value: Double = 0.0,
    @SerializedName("per") val per: String = "kg"
)

data class StoreRefDto(
    @SerializedName("id") val id: Int? = null,
    @SerializedName("name") val name: String = "",
    @SerializedName("lat") val lat: Double? = null,
    @SerializedName("lng") val lng: Double? = null
)

data class PriceDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("barcode") val barcode: String = "",
    @SerializedName("product_name") val productName: String = "",
    @SerializedName("price") val price: Double = 0.0,
    @SerializedName("currency") val currency: String = "EUR",
    @SerializedName("is_promotional") val isPromotional: Boolean = false,
    @SerializedName("date") val date: String? = null,
    @SerializedName("last_seen") val lastSeen: String? = null,
    @SerializedName("age_days") val ageDays: Int? = null,
    @SerializedName("freshness") val freshness: String = "unknown",
    @SerializedName("confirmations") val confirmations: Int = 0,
    @SerializedName("unit_price") val unitPrice: UnitPriceDto? = null,
    @SerializedName("source_type") val sourceType: String = "community",
    @SerializedName("store") val store: StoreRefDto = StoreRefDto(),
    @SerializedName("distance_km") val distanceKm: Double? = null
)

data class HistoryWeekDto(
    @SerializedName("week") val week: String = "",
    @SerializedName("min") val min: Double = 0.0,
    @SerializedName("max") val max: Double = 0.0,
    @SerializedName("n") val n: Int = 0
)

data class ProductPricesDto(
    @SerializedName("barcode") val barcode: String = "",
    @SerializedName("cheapest") val cheapest: PriceDto? = null,
    @SerializedName("cheapest_anywhere") val cheapestAnywhere: PriceDto? = null,
    @SerializedName("stores") val stores: List<PriceDto> = emptyList(),
    @SerializedName("history") val history: List<HistoryWeekDto> = emptyList()
)

data class NutritionDto(
    @SerializedName("energy_kj") val energyKj: Double? = null,
    @SerializedName("energy_kcal") val energyKcal: Double? = null,
    @SerializedName("fat") val fat: Double? = null,
    @SerializedName("saturated_fat") val saturatedFat: Double? = null,
    @SerializedName("carbohydrates") val carbohydrates: Double? = null,
    @SerializedName("sugars") val sugars: Double? = null,
    @SerializedName("fibre") val fibre: Double? = null,
    @SerializedName("protein") val protein: Double? = null,
    @SerializedName("salt") val salt: Double? = null
) {
    val isEmpty: Boolean
        get() = listOf(energyKj, energyKcal, fat, saturatedFat, carbohydrates, sugars, fibre, protein, salt).all { it == null }
}

data class ProductDto(
    @SerializedName("barcode") val barcode: String = "",
    @SerializedName("found") val found: Boolean = false,
    @SerializedName("name") val name: String? = null,
    @SerializedName("brand") val brand: String? = null,
    @SerializedName("quantity") val quantity: String? = null,
    @SerializedName("categories") val categories: String? = null,
    @SerializedName("nutrition_100g") val nutrition: NutritionDto? = null,
    @SerializedName("nutriscore_grade") val nutriscoreGrade: String? = null,
    @SerializedName("nova_group") val novaGroup: Int? = null,
    @SerializedName("allergens") val allergens: List<String>? = null,
    @SerializedName("verified_by_store") val verifiedByStore: Boolean = false
)

data class AlternativeDto(
    @SerializedName("barcode") val barcode: String = "",
    @SerializedName("name") val name: String? = null,
    @SerializedName("brand") val brand: String? = null,
    @SerializedName("nutriscore_grade") val nutriscoreGrade: String? = null,
    @SerializedName("cheapest") val cheapest: PriceDto? = null
)

data class WantedProductDto(
    @SerializedName("barcode") val barcode: String = "",
    @SerializedName("name") val name: String = "",
    @SerializedName("reason") val reason: String = "",
    @SerializedName("other_shops") val otherShops: Int = 0,
    @SerializedName("only_shop") val onlyShop: String? = null
)

data class MissedSearchDto(
    @SerializedName("term") val term: String = "",
    @SerializedName("n") val n: Int = 0
)

data class WantedDto(
    @SerializedName("products") val products: List<WantedProductDto> = emptyList(),
    @SerializedName("missed_searches") val missedSearches: List<MissedSearchDto> = emptyList()
)

data class ImpactDto(
    @SerializedName("prices_total") val pricesTotal: Int = 0,
    @SerializedName("prices_30d") val prices30d: Int = 0,
    @SerializedName("views_7d") val views7d: Int = 0,
    @SerializedName("gaps_filled") val gapsFilled: Int = 0,
    @SerializedName("confirmations_received") val confirmationsReceived: Int = 0
)

data class TeamDto(
    @SerializedName("code") val code: String = "",
    @SerializedName("name") val name: String = "",
    @SerializedName("prices_7d") val prices7d: Int = 0,
    @SerializedName("prices_total") val pricesTotal: Int = 0
)

data class StoreWithPricesDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("name") val name: String = "",
    @SerializedName("brand") val brand: String? = null,
    @SerializedName("lat") val lat: Double? = null,
    @SerializedName("lng") val lng: Double? = null,
    @SerializedName("prices") val prices: Int = 0
)

data class LeaderboardTeamDto(
    @SerializedName("rank") val rank: Int = 0,
    @SerializedName("name") val name: String = "",
    @SerializedName("prices") val prices: Int = 0,
    @SerializedName("products") val products: Int = 0,
    @SerializedName("shops") val shops: Int = 0
)

data class LeaderboardPersonDto(
    @SerializedName("rank") val rank: Int = 0,
    @SerializedName("nickname") val nickname: String = "",
    @SerializedName("prices") val prices: Int = 0,
    @SerializedName("products") val products: Int = 0,
    @SerializedName("shops") val shops: Int = 0
)

data class LeaderboardMeDto(
    @SerializedName("nickname") val nickname: String = "",
    @SerializedName("on") val on: Boolean = false,
    @SerializedName("prices") val prices: Int = 0,
    @SerializedName("rank") val rank: Int? = null
)

data class LeaderboardTeamNameDto(@SerializedName("name") val name: String = "")

data class LeaderboardDto(
    @SerializedName("period") val period: String = "week",
    @SerializedName("team") val team: LeaderboardTeamNameDto? = null,
    @SerializedName("teams") val teams: List<LeaderboardTeamDto> = emptyList(),
    @SerializedName("people") val people: List<LeaderboardPersonDto> = emptyList(),
    @SerializedName("me") val me: LeaderboardMeDto? = null
)

data class BatchItem(
    @SerializedName("barcode") val barcode: String,
    @SerializedName("name") val name: String,
    @SerializedName("price") val price: String,
    @SerializedName("is_promotional") val isPromotional: Int = 0,
    @SerializedName("confirm_outlier") val confirmOutlier: Int = 0
)

data class BatchRequest(
    @SerializedName("store_name") val storeName: String,
    @SerializedName("store_lat") val storeLat: Double?,
    @SerializedName("store_lng") val storeLng: Double?,
    @SerializedName("username") val username: String,
    @SerializedName("team_code") val teamCode: String?,
    @SerializedName("currency") val currency: String = "EUR",
    @SerializedName("items") val items: List<BatchItem>
)

data class BatchResult(
    @SerializedName("index") val index: Int = 0,
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("needs_confirm") val needsConfirm: Boolean? = null,
    @SerializedName("median") val median: Double? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("store_id") val storeId: Int? = null
)

data class BatchResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("saved") val saved: Int = 0,
    @SerializedName("failed") val failed: Int = 0,
    @SerializedName("results") val results: List<BatchResult> = emptyList(),
    @SerializedName("message") val message: String? = null
)

data class SimpleResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("message") val message: String? = null,
    @SerializedName("needs_confirm") val needsConfirm: Boolean? = null,
    @SerializedName("problems") val problems: List<String>? = null,
    @SerializedName("duplicate") val duplicate: Boolean? = null
)
