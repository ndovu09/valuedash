package uk.org.ndovu.valuedash.data.remote

import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface GroceryApi {
    /**
     * Latest 500 visible prices (get_prices.php).
     */
    @GET("grocery/get_prices.php")
    suspend fun getPrices(): Response<List<GroceryItemPrice>>

    /**
     * Dedicated backend SQL price & radius search API
     */
    @GET("grocery/search_prices.php")
    suspend fun searchPrices(
        @Query("lat") lat: Double,
        @Query("lng") lng: Double,
        @Query("radius") radiusKm: Double,
        @Query("q") queries: String // comma-separated
    ): Response<SearchPricesResponse>

    /**
     * Submits a new price entry to save_price.php using the exact same POST parameters
     * as the website's submitGroceryPrice() FormData, including local currency code.
     */
    @FormUrlEncoded
    @POST("grocery/save_price.php")
    suspend fun savePriceForm(
        @Field("barcode") barcode: String,
        @Field("name") name: String,
        @Field("price") price: String,
        @Field("store_name") storeName: String,
        @Field("store_lat") storeLat: String,
        @Field("store_lng") storeLng: String,
        @Field("username") username: String,
        @Field("currency") currency: String = "EUR"
    ): Response<ApiResponse>

    /**
     * Submits scanned product nutrition info to save_product.php for OVH MySQL Products table storage
     */
    @FormUrlEncoded
    @POST("grocery/save_product.php")
    suspend fun saveProductNutrition(
        @Field("barcode") barcode: String,
        @Field("product_name") productName: String,
        @Field("brand") brand: String,
        @Field("calories_100g") calories100g: Double?,
        @Field("protein_100g") protein100g: Double?,
        @Field("carbohydrates_100g") carbs100g: Double?,
        @Field("fats_100g") fat100g: Double?,
        @Field("username") username: String = ""
    ): Response<ApiResponse>

    companion object {
        private const val BASE_URL = "https://ndovu.org.uk/"

        fun create(): GroceryApi {
            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(GroceryApi::class.java)
        }
    }
}
