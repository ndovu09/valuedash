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
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

data class NominatimResult(
    @SerializedName("lat")
    val latStr: String = "",
    @SerializedName("lon")
    val lonStr: String = "",
    @SerializedName("display_name")
    val displayName: String = ""
) {
    val latitude: Double
        get() = latStr.toDoubleOrNull() ?: 0.0

    val longitude: Double
        get() = lonStr.toDoubleOrNull() ?: 0.0
}

interface NominatimApi {
    @GET("search")
    suspend fun searchLocation(
        @Query("q") query: String,
        @Query("format") format: String = "json",
        @Query("limit") limit: Int = 1,
        @Header("User-Agent") userAgent: String = "ValueDash-Android/1.0 (contact@ndovu.org.uk)"
    ): Response<List<NominatimResult>>

    companion object {
        fun create(): NominatimApi {
            val client = OkHttpClient.Builder()
                .connectTimeout(5, TimeUnit.SECONDS)
                .readTimeout(5, TimeUnit.SECONDS)
                .build()

            return Retrofit.Builder()
                .baseUrl("https://nominatim.openstreetmap.org/")
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(NominatimApi::class.java)
        }
    }
}

class LocationGeocoder(
    private val nominatimApi: NominatimApi = NominatimApi.create()
) {
    suspend fun geocodeQuery(query: String): NominatimResult? = withContext(Dispatchers.IO) {
        val cleanQuery = query.trim()
        if (cleanQuery.isBlank()) return@withContext null

        runCatching {
            val response = nominatimApi.searchLocation(cleanQuery)
            if (response.isSuccessful && !response.body().isNullOrEmpty()) {
                response.body()!!.first()
            } else null
        }.getOrNull()
    }
}

/** Result of looking up a typed place: found, no such place, or the lookup itself failed (offline, server down). */
sealed class GeocodeOutcome {
    data class Found(val result: NominatimResult) : GeocodeOutcome()
    object NotFound : GeocodeOutcome()
    object Failed : GeocodeOutcome()
}

suspend fun LocationGeocoder.geocode(query: String, api: NominatimApi = NominatimApi.create()): GeocodeOutcome = withContext(Dispatchers.IO) {
    val clean = query.trim()
    if (clean.isBlank()) return@withContext GeocodeOutcome.NotFound
    try {
        val response = api.searchLocation(clean)
        if (!response.isSuccessful) return@withContext GeocodeOutcome.Failed
        val first = response.body().orEmpty().firstOrNull { it.latStr.toDoubleOrNull() != null && it.lonStr.toDoubleOrNull() != null }
        if (first == null) GeocodeOutcome.NotFound else GeocodeOutcome.Found(first)
    } catch (e: Exception) {
        GeocodeOutcome.Failed
    }
}
