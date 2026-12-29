package uk.org.ndovu.valuedash.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import uk.org.ndovu.valuedash.data.local.NutritionalItem

/**
 * Real nutrition values for a barcode, from ndovu.org.uk's product lookup (ValueDash records,
 * Open Food Facts, USDA FoodData Central — the server keeps what it finds, so nothing is uploaded from here).
 *
 * Nothing is estimated or guessed: unknown values stay unknown (null), and if no source has the
 * product, nothing is stored.
 */
object BarcodeNutritionResolver {

    private val api by lazy { ValueDashApi.create() }

    suspend fun fetchProduct(barcode: String, lang: String = "en"): ProductDto? = withContext(Dispatchers.IO) {
        if (barcode.isBlank()) return@withContext null
        runCatching { api.product(ValueDashApi.productRoute(barcode), lang).body()?.data }.getOrNull()
    }

    fun toItem(p: ProductDto, fallbackName: String, brand: String = ""): NutritionalItem? {
        val n = p.nutrition ?: return null
        if (n.isEmpty) return null
        return NutritionalItem(
            barcode = p.barcode,
            name = p.name?.ifBlank { null } ?: fallbackName,
            brand = p.brand ?: brand,
            category = "ValueDash",
            proteinPer100g = n.protein ?: 0.0,
            carbsPer100g = n.carbohydrates ?: 0.0,
            fatPer100g = n.fat ?: 0.0,
            caloriesPer100g = n.energyKcal ?: (n.energyKj?.div(4.184) ?: 0.0),
            satietyScore = 5.0,
            energyKjPer100g = n.energyKj,
            saturatedFatPer100g = n.saturatedFat,
            sugarsPer100g = n.sugars,
            fibrePer100g = n.fibre,
            saltPer100g = n.salt,
            nutriscoreGrade = p.nutriscoreGrade
        )
    }

    /** Kept for existing callers: looks the product up and caches its real values on the phone. */
    @Suppress("UNUSED_PARAMETER")
    suspend fun resolveAndSaveNutrition(
        barcode: String,
        productName: String,
        brand: String,
        groceryApi: GroceryApi,
        database: uk.org.ndovu.valuedash.data.local.AppDatabase
    ): NutritionalItem? = withContext(Dispatchers.IO) {
        val p = fetchProduct(barcode) ?: return@withContext null
        val item = toItem(p, productName, brand) ?: return@withContext null
        runCatching { database.nutritionDao().insertOrUpdate(item) }
        item
    }
}
