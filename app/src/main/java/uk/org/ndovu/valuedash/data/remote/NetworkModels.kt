package uk.org.ndovu.valuedash.data.remote

import com.google.gson.annotations.SerializedName
import java.util.Locale

fun resolveCurrencyFromCoordinates(lat: Double, lng: Double, countryName: String = ""): String {
    val country = countryName.lowercase(Locale.ROOT)
    if (country.contains("uk") || country.contains("united kingdom") || country.contains("england") || country.contains("scotland") || country.contains("wales") || country.contains("london")) return "GBP"
    if (country.contains("united states") || country.contains("usa") || country.contains("america") || country.contains("new york")) return "USD"
    if (country.contains("switzerland") || country.contains("schweiz") || country.contains("suisse") || country.contains("zürich") || country.contains("geneva")) return "CHF"
    if (country.contains("canada") || country.contains("toronto") || country.contains("montreal")) return "CAD"
    if (country.contains("australia") || country.contains("sydney") || country.contains("melbourne")) return "AUD"
    if (country.contains("sweden") || country.contains("sverige") || country.contains("stockholm")) return "SEK"
    if (country.contains("norway") || country.contains("norge") || country.contains("oslo")) return "NOK"
    if (country.contains("denmark") || country.contains("danmark") || country.contains("copenhagen")) return "DKK"
    if (country.contains("poland") || country.contains("polska") || country.contains("warsaw")) return "PLN"
    if (country.contains("czech") || country.contains("prague") || country.contains("praha")) return "CZK"
    if (country.contains("hungary") || country.contains("budapest")) return "HUF"
    if (country.contains("romania") || country.contains("bucharest")) return "RON"
    if (country.contains("bulgaria") || country.contains("sofia")) return "BGN"
    if (country.contains("turkey") || country.contains("türkiye") || country.contains("istanbul")) return "TRY"
    if (country.contains("south africa") || country.contains("cape town") || country.contains("johannesburg")) return "ZAR"
    if (country.contains("qatar") || country.contains("doha")) return "QAR"
    if (country.contains("uae") || country.contains("emirates") || country.contains("dubai")) return "AED"
    if (country.contains("india") || country.contains("delhi") || country.contains("mumbai")) return "INR"
    if (country.contains("japan") || country.contains("tokyo")) return "JPY"
    if (country.contains("new zealand") || country.contains("auckland")) return "NZD"
    if (country.contains("mexico")) return "MXN"
    if (country.contains("brazil") || country.contains("brasil")) return "BRL"

    // Geographic bounding box checks:
    // UK Bounding box (lat 49.8 to 60.8, lng -8.6 to 1.8)
    if (lat in 49.8..60.8 && lng in -8.6..1.8) return "GBP"
    // Switzerland Bounding box (lat 45.8 to 47.8, lng 5.9 to 10.5)
    if (lat in 45.8..47.8 && lng in 5.9..10.5) return "CHF"
    // Sweden Bounding box (lat 55 to 69, lng 11 to 24)
    if (lat in 55.0..69.0 && lng in 11.0..24.0) return "SEK"
    // Norway Bounding box (lat 57 to 71, lng 4 to 31)
    if (lat in 57.0..71.0 && lng in 4.0..31.0) return "NOK"
    // Poland Bounding box (lat 49 to 55, lng 14 to 24)
    if (lat in 49.0..55.0 && lng in 14.0..24.0) return "PLN"
    // North America / USA (lat 24 to 50, lng -125 to -66)
    if (lat in 24.0..50.0 && lng in -125.0..-66.0) return "USD"

    // Default for Eurozone countries (France, Germany, Luxembourg, Belgium, Spain, Italy, Estonia, Netherlands, Ireland, Portugal, Greece, Austria, Finland, etc.)
    return "EUR"
}

fun getCurrencySymbol(currencyCode: String): String {
    return when (currencyCode.uppercase(Locale.ROOT)) {
        "GBP" -> "£"
        "USD" -> "$"
        "EUR" -> "€"
        "CHF" -> "CHF "
        "CAD" -> "CA$"
        "AUD" -> "A$"
        "SEK" -> "kr "
        "NOK" -> "kr "
        "DKK" -> "kr "
        "PLN" -> "zł "
        "CZK" -> "Kč "
        "HUF" -> "Ft "
        "RON" -> "lei "
        "BGN" -> "лв "
        "TRY" -> "₺"
        "ZAR" -> "R "
        "QAR" -> "QAR "
        "AED" -> "AED "
        "INR" -> "₹"
        "JPY" -> "¥"
        "NZD" -> "NZ$"
        "MXN" -> "MX$"
        "BRL" -> "R$"
        else -> if (currencyCode.isNotBlank()) "$currencyCode " else "€"
    }
}

/**
 * Maps to an entry in prices.json returned by get_prices.php or external price APIs
 */
data class GroceryItemPrice(
    @SerializedName("id")
    val id: String = "",
    @SerializedName("barcode")
    val barcode: String = "",
    @SerializedName("name")
    val name: String = "",
    @SerializedName("price")
    val priceStr: String? = null,
    @SerializedName("store_name")
    val rawStoreName: String? = null,
    @SerializedName("store")
    val legacyStore: String? = null,
    @SerializedName("store_lat")
    val storeLatStr: String? = null,
    @SerializedName("store_lng")
    val storeLngStr: String? = null,
    @SerializedName("country")
    val country: String = "",
    @SerializedName("currency")
    val currency: String = "EUR",
    @SerializedName("username")
    val username: String = "",
    @SerializedName("recorded_at")
    val recordedAt: String = "",
    @SerializedName("distance_km")
    val distanceKmStr: String? = null
) {
    val cleanName: String
        get() = name.replace("&#039;", "'")
            .replace("&#39;", "'")
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&lt;", "<")
            .replace("&gt;", ">")

    val storeName: String
        get() = rawStoreName ?: legacyStore ?: "Local Store"

    val price: Double
        get() = priceStr?.toDoubleOrNull() ?: 0.0

    val latitude: Double
        get() = storeLatStr?.toDoubleOrNull() ?: 0.0

    val longitude: Double
        get() = storeLngStr?.toDoubleOrNull() ?: 0.0

    val distanceKm: Double?
        get() = distanceKmStr?.toDoubleOrNull()

    val brand: String
        get() = if (cleanName.contains(" - ")) cleanName.substringBefore(" - ").trim() else ""

    val category: String
        get() = "Groceries"

    val currencyCode: String
        get() = if (currency.isNotBlank()) currency else resolveCurrencyFromCoordinates(latitude, longitude, country)

    val currencySymbol: String
        get() = getCurrencySymbol(currencyCode)
}

data class ApiResponse(
    @SerializedName("success")
    val success: Boolean = false,
    @SerializedName("message")
    val message: String? = null
)

// --- Search Prices Response Model ---
data class SearchPricesResponse(
    @SerializedName("success")
    val success: Boolean = false,
    @SerializedName("radius_km")
    val radiusKm: Double = 30.0,
    @SerializedName("results")
    val results: Map<String, List<GroceryItemPrice>> = emptyMap()
)
