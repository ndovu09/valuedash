package uk.org.ndovu.valuedash.data.remote

import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path
import retrofit2.http.Query
import uk.org.ndovu.valuedash.data.local.AppDatabase
import java.util.concurrent.TimeUnit

// --- 1. Open Food Facts API Models & Interface ---
data class OpenFoodFactsProduct(
    @SerializedName("product_name")
    val productName: String? = null,
    @SerializedName("product_name_en")
    val productNameEn: String? = null,
    @SerializedName("product_name_fr")
    val productNameFr: String? = null,
    @SerializedName("product_name_de")
    val productNameDe: String? = null,
    @SerializedName("generic_name")
    val genericName: String? = null,
    @SerializedName("brands")
    val brands: String? = null
) {
    val bestName: String?
        get() = productName?.ifBlank { null }
            ?: productNameEn?.ifBlank { null }
            ?: productNameFr?.ifBlank { null }
            ?: productNameDe?.ifBlank { null }
            ?: genericName?.ifBlank { null }
}

data class OpenFoodFactsResponse(
    @SerializedName("status")
    val status: Int = 0,
    @SerializedName("product")
    val product: OpenFoodFactsProduct? = null
)

interface OpenFoodFactsApi {
    @GET("api/v0/product/{barcode}.json")
    suspend fun getProduct(
        @Path("barcode") barcode: String,
        @Header("User-Agent") userAgent: String = "ValueDash-Android/1.0 (contact@ndovu.org.uk)"
    ): Response<OpenFoodFactsResponse>

    companion object {
        fun create(): OpenFoodFactsApi {
            val client = OkHttpClient.Builder()
                .connectTimeout(6, TimeUnit.SECONDS)
                .readTimeout(6, TimeUnit.SECONDS)
                .build()

            return Retrofit.Builder()
                .baseUrl("https://world.openfoodfacts.org/")
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(OpenFoodFactsApi::class.java)
        }
    }
}

// --- 2. UPCitemdb API Models & Interface ---
data class UpcItem(
    @SerializedName("title")
    val title: String? = null,
    @SerializedName("brand")
    val brand: String? = null
)

data class UpcItemDbResponse(
    @SerializedName("code")
    val code: String? = null,
    @SerializedName("total")
    val total: Int = 0,
    @SerializedName("items")
    val items: List<UpcItem>? = null
)

interface UpcItemDbApi {
    @GET("prod/trial/lookup")
    suspend fun lookupBarcode(
        @Query("upc") barcode: String,
        @Header("User-Agent") userAgent: String = "ValueDash-Android/1.0"
    ): Response<UpcItemDbResponse>

    companion object {
        fun create(): UpcItemDbApi {
            val client = OkHttpClient.Builder()
                .connectTimeout(6, TimeUnit.SECONDS)
                .readTimeout(6, TimeUnit.SECONDS)
                .build()

            return Retrofit.Builder()
                .baseUrl("https://api.upcitemdb.com/")
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(UpcItemDbApi::class.java)
        }
    }
}

data class BarcodeLookupResult(
    val name: String,
    val brand: String = "",
    val source: String
)

/**
 * 3-Stage Cascading Barcode Resolver:
 * 1. Open Food Facts (Primary European Crowdsourced DB with custom User-Agent)
 * 2. UPCitemdb (Secondary Global UPC/EAN DB)
 * 3. Self-Learning Local Ledger (Loaded OVH prices.json + Mk.42 local Room DB)
 */
class BarcodeLookupResolver(
    private val openFoodFactsApi: OpenFoodFactsApi = OpenFoodFactsApi.create(),
    private val upcItemDbApi: UpcItemDbApi = UpcItemDbApi.create()
) {

    suspend fun resolveBarcode(
        barcode: String,
        cachedRegionalPrices: List<GroceryItemPrice>,
        database: AppDatabase
    ): BarcodeLookupResult? = withContext(Dispatchers.IO) {
        val cleanBarcode = barcode.trim()
        if (cleanBarcode.isBlank()) return@withContext null

        // --- STAGE 1: Open Food Facts ---
        try {
            val offResponse = openFoodFactsApi.getProduct(cleanBarcode)
            if (offResponse.isSuccessful) {
                val body = offResponse.body()
                val bestName = body?.product?.bestName
                if (body != null && body.status == 1 && !bestName.isNullOrBlank()) {
                    return@withContext BarcodeLookupResult(
                        name = bestName,
                        brand = body.product.brands ?: "",
                        source = "Open Food Facts"
                    )
                }
            }
        } catch (_: Exception) {
            // Proceed to Stage 2 on timeout or network error
        }

        // --- STAGE 2: UPCitemdb (Global UPC Database) ---
        try {
            val upcResponse = upcItemDbApi.lookupBarcode(cleanBarcode)
            if (upcResponse.isSuccessful) {
                val body = upcResponse.body()
                val firstItem = body?.items?.firstOrNull()
                if (firstItem != null && !firstItem.title.isNullOrBlank()) {
                    return@withContext BarcodeLookupResult(
                        name = firstItem.title,
                        brand = firstItem.brand ?: "",
                        source = "UPCitemdb"
                    )
                }
            }
        } catch (_: Exception) {
            // Proceed to Stage 3 on timeout or network error
        }

        // --- STAGE 3: The "Self-Learning" Local Database ---
        // 3a. Check loaded regional prices.json (from ndovu.org.uk/grocery)
        val matchInPricesJson = cachedRegionalPrices.firstOrNull { it.barcode.equals(cleanBarcode, ignoreCase = true) }
        if (matchInPricesJson != null && matchInPricesJson.name.isNotBlank()) {
            return@withContext BarcodeLookupResult(
                name = matchInPricesJson.name,
                brand = matchInPricesJson.brand,
                source = "Community Ledger (prices.json)"
            )
        }

        // 3b. Check local Mk.42 Room Database
        val localRoomMatch = database.nutritionDao().getByBarcode(cleanBarcode)
        if (localRoomMatch != null && localRoomMatch.name.isNotBlank()) {
            return@withContext BarcodeLookupResult(
                name = localRoomMatch.name,
                brand = localRoomMatch.brand,
                source = "Mk.42 Local DB"
            )
        }

        null
    }
}
