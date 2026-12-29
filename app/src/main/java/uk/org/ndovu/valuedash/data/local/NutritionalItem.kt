package uk.org.ndovu.valuedash.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Per-100 g values. The first four are kept for the route and protein maths (0 = unknown for older rows);
 * the EU-label extras are null when unknown — never estimated.
 */
@Entity(tableName = "nutritional_items")
data class NutritionalItem(
    @PrimaryKey
    val barcode: String,
    val name: String,
    val brand: String = "",
    val category: String = "Staples",
    val proteinPer100g: Double, // in grams
    val carbsPer100g: Double,   // in grams
    val fatPer100g: Double,     // in grams
    val caloriesPer100g: Double,
    val satietyScore: Double,   // Scale 1.0 - 5.0 (Mk.42 custom formula)
    val energyKjPer100g: Double? = null,
    val saturatedFatPer100g: Double? = null,
    val sugarsPer100g: Double? = null,
    val fibrePer100g: Double? = null,
    val saltPer100g: Double? = null,
    val nutriscoreGrade: String? = null
)
