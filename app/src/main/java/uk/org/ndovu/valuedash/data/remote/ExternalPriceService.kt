package uk.org.ndovu.valuedash.data.remote

import uk.org.ndovu.valuedash.BuildConfig

import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query
import java.util.Locale
import java.util.concurrent.TimeUnit

// --- Open Price Engine Models & Service ---
data class OpePriceItem(
    @SerializedName("Date")
    val date: String = "",
    @SerializedName("Price")
    val price: Double = 0.0
)

data class OpeProductResult(
    @SerializedName("Country")
    val country: String = "",
    @SerializedName("Currency")
    val currency: String = "EUR",
    @SerializedName("Store")
    val store: String = "",
    @SerializedName("Product Name")
    val productName: String = "",
    @SerializedName("Price over time")
    val priceHistory: List<OpePriceItem> = emptyList()
)

interface OpenPriceEngineApi {
    @GET("api/v1/search/prices/query")
    suspend fun queryPrices(
        @Query("productname") productName: String,
        @Header("Authorization") apiKey: String = BuildConfig.OPEN_PRICE_ENGINE_API_KEY
    ): Response<List<OpeProductResult>>

    companion object {
        fun create(): OpenPriceEngineApi {
            val client = OkHttpClient.Builder()
                .connectTimeout(5, TimeUnit.SECONDS)
                .readTimeout(5, TimeUnit.SECONDS)
                .build()

            return Retrofit.Builder()
                .baseUrl("https://openpricengine.com/")
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(OpenPriceEngineApi::class.java)
        }
    }
}


// --- Open Food Facts Product API (Nutrition) ---
data class OffNutriments(
    @SerializedName("energy-kcal_100g") val energyKcal100g: Double? = null,
    @SerializedName("proteins_100g") val proteins100g: Double? = null,
    @SerializedName("carbohydrates_100g") val carbs100g: Double? = null,
    @SerializedName("fat_100g") val fat100g: Double? = null,
    @SerializedName("sugars_100g") val sugars100g: Double? = null,
    @SerializedName("salt_100g") val salt100g: Double? = null
)

data class OffProduct(
    @SerializedName("_id") val barcode: String = "",
    @SerializedName("product_name") val productName: String = "",
    @SerializedName("nutriments") val nutriments: OffNutriments? = null,
    @SerializedName("image_url") val imageUrl: String? = null
)

data class OffSearchResponse(
    @SerializedName("products") val products: List<OffProduct> = emptyList()
)

interface OffProductApi {
    @GET("cgi/search.pl?search_simple=1&action=process&json=1")
    suspend fun searchProducts(
        @Query("search_terms") searchTerms: String,
        @Query("page_size") pageSize: Int = 3,
        @Header("User-Agent") userAgent: String = "ValueDash-Android/1.0 (https://ndovu.org.uk/grocery)"
    ): Response<OffSearchResponse>

    companion object {
        fun create(): OffProductApi {
            val client = OkHttpClient.Builder()
                .connectTimeout(5, TimeUnit.SECONDS)
                .readTimeout(5, TimeUnit.SECONDS)
                .build()
            return Retrofit.Builder()
                .baseUrl("https://fr.openfoodfacts.org/")
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(OffProductApi::class.java)
        }
    }
}

// --- Open Food Facts Prices Models & Service ---
data class OffPriceLocation(
    @SerializedName("osm_name")
    val osmName: String? = null,
    @SerializedName("osm_address_city")
    val city: String? = null,
    @SerializedName("osm_address_country")
    val country: String? = null,
    @SerializedName("osm_lat")
    val lat: Double? = null,
    @SerializedName("osm_lon")
    val lon: Double? = null
)

data class OffPriceEntry(
    @SerializedName("id")
    val id: Long = 0,
    @SerializedName("product_code")
    val barcode: String = "",
    @SerializedName("product_name")
    val productName: String? = null,
    @SerializedName("price")
    val price: Double = 0.0,
    @SerializedName("currency")
    val currency: String = "EUR",
    @SerializedName("date")
    val date: String = "",
    @SerializedName("location")
    val location: OffPriceLocation? = null,
    @SerializedName("owner")
    val owner: String = ""
)

data class OffPricesResponse(
    @SerializedName("items")
    val items: List<OffPriceEntry> = emptyList()
)

interface OffPricesApi {
    @GET("api/v1/prices")
    suspend fun getRecentPrices(
        @Query("size") size: Int = 100,
        @Header("User-Agent") userAgent: String = "ValueDash-Android/1.0 (https://ndovu.org.uk/grocery)"
    ): Response<OffPricesResponse>

    @GET("api/v1/prices")
    suspend fun searchPricesByProduct(
        @Query("product_name__like") productName: String,
        @Query("size") size: Int = 20,
        @Header("User-Agent") userAgent: String = "ValueDash-Android/1.0 (https://ndovu.org.uk/grocery)"
    ): Response<OffPricesResponse>

    companion object {
        fun create(): OffPricesApi {
            val client = OkHttpClient.Builder()
                .connectTimeout(5, TimeUnit.SECONDS)
                .readTimeout(5, TimeUnit.SECONDS)
                .build()

            return Retrofit.Builder()
                .baseUrl("https://prices.openfoodfacts.org/")
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(OffPricesApi::class.java)
        }
    }
}

/**
 * Aggregates live price feeds prioritizing:
 * 1. Ndovu.org.uk Dedicated Search API & prices.json (Primary)
 * 2. Open Food Facts Prices (Secondary)
 * 3. Open Price Engine (Tertiary)
 */
class CombinedPriceRepository(
    private val groceryApi: GroceryApi = GroceryApi.create(),
    private val offPricesApi: OffPricesApi = OffPricesApi.create(),
    private val openPriceEngineApi: OpenPriceEngineApi = OpenPriceEngineApi.create()
) {

    private val excludedDistantCountries = setOf(
        "zimbabwe", "south africa", "qatar", "india", "philippines", "australia",
        "singapore", "nigeria", "kenya", "egypt", "brazil", "chile", "colombia"
    )

    private val excludedDistantStoreKeywords = listOf(
        "zimbabwe", "south africa", "pick n pay", "pnp", "woolworths za", "family food centre", "checkers za"
    )

    suspend fun fetchNutritionalDataFromOff(queries: List<String>): Map<String, uk.org.ndovu.valuedash.data.local.NutritionalItem> = withContext(Dispatchers.IO) {
        val offProductApi = OffProductApi.create()
        val resultMap = mutableMapOf<String, uk.org.ndovu.valuedash.data.local.NutritionalItem>()
        
        for (query in queries) {
            if (query.isBlank()) continue
            runCatching {
                val response = offProductApi.searchProducts(searchTerms = query)
                if (response.isSuccessful && response.body() != null) {
                    val products = response.body()!!.products
                    if (products.isNotEmpty()) {
                        val p = products.first()
                        val n = p.nutriments
                        resultMap[query.lowercase(Locale.ROOT)] = uk.org.ndovu.valuedash.data.local.NutritionalItem(
                            barcode = p.barcode,
                            name = p.productName,
                            category = "OpenFoodFacts",
                            caloriesPer100g = n?.energyKcal100g ?: 0.0,
                            proteinPer100g = n?.proteins100g ?: 0.0,
                            carbsPer100g = n?.carbs100g ?: 0.0,
                            fatPer100g = n?.fat100g ?: 0.0,
                                                                                    satietyScore = 5.0
                        )
                    }
                }
            }
        }
        resultMap
    }

    suspend fun fetchAggregatedPrices(
        searchQueries: List<String>,
        userLat: Double = 0.0,
        userLon: Double = 0.0,
        radiusKm: Double = 30.0
    ): List<GroceryItemPrice> = withContext(Dispatchers.IO) {
        val ndovuList = mutableListOf<GroceryItemPrice>()
        val offList = mutableListOf<GroceryItemPrice>()
        val opeList = mutableListOf<GroceryItemPrice>()

        // 1. Primary Source: Dedicated ndovu.org.uk SQL search_prices.php API
        val commaQueries = searchQueries.joinToString(",")
        if (commaQueries.isNotBlank()) {
            runCatching {
                val searchResponse = groceryApi.searchPrices(
                    lat = userLat,
                    lng = userLon,
                    radiusKm = radiusKm,
                    queries = commaQueries
                )
                if (searchResponse.isSuccessful && searchResponse.body()?.success == true) {
                    val map = searchResponse.body()!!.results
                    for ((_, items) in map) {
                        ndovuList.addAll(items)
                    }
                }
            }
        }

        // 1b. Fallback to get_prices.php for items outside exact query matches or if search_prices failed
        runCatching {
            val ndovuResponse = groceryApi.getPrices()
            if (ndovuResponse.isSuccessful && ndovuResponse.body() != null) {
                ndovuList.addAll(ndovuResponse.body()!!)
            }
        }

        // 2. Secondary Source: Open Food Facts Prices API (Recent + Targeted per search query)
        runCatching {
            val offPricesResponse = offPricesApi.getRecentPrices(size = 100)
            if (offPricesResponse.isSuccessful && offPricesResponse.body() != null) {
                val entries = offPricesResponse.body()!!.items
                for (e in entries) {
                    val cName = e.location?.country?.lowercase(Locale.ROOT) ?: ""
                    if (excludedDistantCountries.contains(cName)) continue

                    val storeName = e.location?.osmName ?: "OpenFoodFacts Store"
                    offList.add(
                        GroceryItemPrice(
                            id = "off-${e.id}",
                            barcode = e.barcode,
                            name = e.productName ?: "Grocery Item ${e.barcode}",
                            priceStr = String.format(Locale.US, "%.2f", e.price),
                            rawStoreName = storeName,
                            storeLatStr = e.location?.lat?.toString() ?: "",
                            storeLngStr = e.location?.lon?.toString() ?: "",
                            country = e.location?.country ?: "",
                            currency = e.currency.ifBlank { "EUR" },
                            username = e.owner.ifBlank { "OFF Contributor" },
                            recordedAt = e.date.ifBlank { "2026-11-06" }
                        )
                    )
                }
            }
        }

        // Targeted query lookup from Open Food Facts Prices for active queries
        for (query in searchQueries) {
            if (query.isBlank()) continue
            runCatching {
                val searchRes = offPricesApi.searchPricesByProduct(productName = "%$query%", size = 15)
                if (searchRes.isSuccessful && searchRes.body() != null) {
                    for (e in searchRes.body()!!.items) {
                        val cName = e.location?.country?.lowercase(Locale.ROOT) ?: ""
                        if (excludedDistantCountries.contains(cName)) continue

                        val storeName = e.location?.osmName ?: "OpenFoodFacts Store"
                        offList.add(
                            GroceryItemPrice(
                                id = "off-${e.id}",
                                barcode = e.barcode,
                                name = e.productName ?: "$query (OFF)",
                                priceStr = String.format(Locale.US, "%.2f", e.price),
                                rawStoreName = storeName,
                                storeLatStr = e.location?.lat?.toString() ?: "",
                                storeLngStr = e.location?.lon?.toString() ?: "",
                                country = e.location?.country ?: "",
                                currency = e.currency.ifBlank { "EUR" },
                                username = e.owner.ifBlank { "OFF Contributor" },
                                recordedAt = e.date.ifBlank { "2026-11-06" }
                            )
                        )
                    }
                }
            }
        }

        // 3. Tertiary Source: Open Price Engine API Query (skipped when no key is set in local.properties)
        if (BuildConfig.OPEN_PRICE_ENGINE_API_KEY.isNotBlank()) for (query in searchQueries) {
            if (query.isBlank()) continue
            runCatching {
                val opeResponse = openPriceEngineApi.queryPrices(productName = query)
                if (opeResponse.isSuccessful && opeResponse.body() != null) {
                    val opeResults = opeResponse.body()!!
                    for (res in opeResults) {
                        val cName = res.country.lowercase(Locale.ROOT)
                        val sName = res.store.lowercase(Locale.ROOT)

                        if (excludedDistantCountries.contains(cName) ||
                            excludedDistantStoreKeywords.any { sName.contains(it) } ||
                            (res.currency.isNotBlank() && res.currency != "EUR" && res.currency != "Default")
                        ) {
                            continue
                        }

                        val latestPrice = res.priceHistory.lastOrNull() ?: continue
                        opeList.add(
                            GroceryItemPrice(
                                id = "ope-${res.store}-${res.productName.hashCode()}",
                                barcode = "",
                                name = res.productName,
                                priceStr = String.format(Locale.US, "%.2f", latestPrice.price),
                                rawStoreName = res.store,
                                storeLatStr = "",
                                storeLngStr = "",
                                country = res.country,
                                username = "OpenPriceEngine",
                                recordedAt = latestPrice.date
                            )
                        )
                    }
                }
            }
        }

        val allPrices = mutableListOf<GroceryItemPrice>()
        allPrices.addAll(ndovuList)
        allPrices.addAll(offList)
        allPrices.addAll(opeList)

        allPrices.distinctBy { it.id.ifBlank { "${it.storeName}-${it.cleanName}" } }
            .sortedByDescending { it.recordedAt }
    }
}
