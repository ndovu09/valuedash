package uk.org.ndovu.valuedash.data.remote

import com.google.mlkit.vision.text.Text

/** Values read from a nutrition table (per 100 g / 100 ml). Null = not found on the photo. */
data class LabelNutrition(
    val energyKj: Double? = null,
    val energyKcal: Double? = null,
    val fat: Double? = null,
    val saturatedFat: Double? = null,
    val carbohydrates: Double? = null,
    val sugars: Double? = null,
    val fibre: Double? = null,
    val protein: Double? = null,
    val salt: Double? = null
) {
    val found: Int get() = listOf(energyKj, energyKcal, fat, saturatedFat, carbohydrates, sugars, fibre, protein, salt).count { it != null }
}

/**
 * Reads an EU nutrition table from on-device text recognition (ML Kit). Works with English, French,
 * German, Luxembourgish-market and Dutch/Italian labels. Only the first value on each row is used,
 * which on EU labels is the "per 100 g / 100 ml" column. The user always checks the values before saving.
 */
object NutritionLabelParser {

    private val number = Regex("""(?<![\d.,])<?\s*(\d{1,4}(?:[.,]\d{1,3})?)""")

    private data class Row(val key: String, val words: Regex)

    // Order matters: "saturates" and "sugars" lines also contain the words for fat / carbohydrate in some languages.
    private val rows = listOf(
        Row("saturatedFat", Regex("""satur|gesättig|gesattig|verzadig|saturi""", RegexOption.IGNORE_CASE)),
        Row("sugars", Regex("""sugar|sucre|zucker|zuccher|suiker""", RegexOption.IGNORE_CASE)),
        Row("fat", Regex("""\b(fat|fats|matières grasses|matieres grasses|lipides|fett|grassi|vetten|vet)\b""", RegexOption.IGNORE_CASE)),
        Row("carbohydrates", Regex("""carbohydrate|glucides|kohlenhydrat|carboidrati|koolhydrat""", RegexOption.IGNORE_CASE)),
        Row("fibre", Regex("""fibre|fiber|fibres|ballaststoff|vezel|fibra""", RegexOption.IGNORE_CASE)),
        Row("protein", Regex("""protein|protéin|protei|eiweiß|eiweiss|eiwit""", RegexOption.IGNORE_CASE)),
        Row("salt", Regex("""\b(salt|sel|salz|sale|zout)\b""", RegexOption.IGNORE_CASE))
    )

    private fun firstNumber(s: String): Double? =
        number.find(s)?.groupValues?.get(1)?.replace(',', '.')?.toDoubleOrNull()

    fun parse(fullText: String): LabelNutrition {
        val lines = fullText.lines().map { it.trim() }.filter { it.isNotEmpty() }
        val found = mutableMapOf<String, Double>()

        // Energy: "1046 kJ / 250 kcal" can sit on one line or be split across lines.
        Regex("""(\d{1,4}(?:[.,]\d{1,2})?)\s*kj""", RegexOption.IGNORE_CASE).find(fullText)
            ?.groupValues?.get(1)?.replace(',', '.')?.toDoubleOrNull()?.let { found["energyKj"] = it }
        Regex("""(\d{1,4}(?:[.,]\d{1,2})?)\s*kcal""", RegexOption.IGNORE_CASE).find(fullText)
            ?.groupValues?.get(1)?.replace(',', '.')?.toDoubleOrNull()?.let { found["energyKcal"] = it }

        for ((i, line) in lines.withIndex()) {
            val row = rows.firstOrNull { it.words.containsMatchIn(line) } ?: continue
            if (found.containsKey(row.key)) continue
            // Value on the same line (after the words), else on the next line.
            val afterWords = line.substring(row.words.find(line)?.range?.last?.plus(1) ?: 0)
            val v = firstNumber(afterWords) ?: lines.getOrNull(i + 1)?.let { next ->
                if (rows.any { it.words.containsMatchIn(next) }) null else firstNumber(next)
            }
            if (v != null && v <= 100.0) found[row.key] = v
        }
        return LabelNutrition(
            energyKj = found["energyKj"], energyKcal = found["energyKcal"], fat = found["fat"],
            saturatedFat = found["saturatedFat"], carbohydrates = found["carbohydrates"], sugars = found["sugars"],
            fibre = found["fibre"], protein = found["protein"], salt = found["salt"]
        )
    }
}

/** The big price on a shelf label, plus whether it looks like an offer. */
data class ShelfLabel(val price: Double?, val isPromotional: Boolean)

/**
 * Picks the shelf price from on-device text recognition: among lines that look like a price,
 * the one printed largest wins, ignoring per-kg / per-litre prices.
 */
object ShelfLabelParser {
    private val price = Regex("""(?<![\d.,])(\d{1,3})\s*[.,]\s*(\d{2})(?!\d)""")
    private val perUnit = Regex("""(/\s*(kg|l|lt|100\s*g)|le kg|le l\b|pro kg|per kg|par kg|prix au|kilo|litre|liter)""", RegexOption.IGNORE_CASE)
    private val promo = Regex("""promo|aktion|angebot|offre|action|réduction|remise|%|-\d""", RegexOption.IGNORE_CASE)

    fun parse(text: Text): ShelfLabel {
        var best: Double? = null
        var bestHeight = -1
        for (block in text.textBlocks) for (line in block.lines) {
            val s = line.text
            if (perUnit.containsMatchIn(s)) continue
            val m = price.find(s) ?: continue
            val v = "${m.groupValues[1]}.${m.groupValues[2]}".toDoubleOrNull() ?: continue
            if (v <= 0.0 || v > 500.0) continue
            val h = line.boundingBox?.height() ?: 0
            if (h > bestHeight) { bestHeight = h; best = v }
        }
        return ShelfLabel(best, promo.containsMatchIn(text.text))
    }
}
