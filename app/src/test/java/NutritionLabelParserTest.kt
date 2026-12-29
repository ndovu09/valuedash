package uk.org.ndovu.valuedash.data.remote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Run with: ./gradlew :app:testDebugUnitTest  (checks the nutrition-label reader on typical EU labels) */
class NutritionLabelParserTest {
    @Test fun englishLabel() {
        val n = NutritionLabelParser.parse("Typical values per 100g per serving\nEnergy 1046 kJ / 250 kcal 523 kJ\nFat 1.5g 0.8g\nof which saturates 0.3g\nCarbohydrate 48g\nof which sugars 3.0g\nFibre 6.0g\nProtein 8.0g\nSalt 1.2g")
        assertEquals(1046.0, n.energyKj!!, 0.001); assertEquals(250.0, n.energyKcal!!, 0.001)
        assertEquals(1.5, n.fat!!, 0.001); assertEquals(0.3, n.saturatedFat!!, 0.001)
        assertEquals(48.0, n.carbohydrates!!, 0.001); assertEquals(3.0, n.sugars!!, 0.001)
        assertEquals(6.0, n.fibre!!, 0.001); assertEquals(8.0, n.protein!!, 0.001); assertEquals(1.2, n.salt!!, 0.001)
    }

    @Test fun frenchLabelWithCommas() {
        val n = NutritionLabelParser.parse("Valeurs nutritionnelles moyennes pour 100 g\nÉnergie 2252 kJ\n539 kcal\nMatières grasses 30,9 g\ndont acides gras saturés 10,6 g\nGlucides 57,5 g\ndont sucres 56,3 g\nFibres alimentaires 0 g\nProtéines 6,3 g\nSel 0,107 g")
        assertEquals(30.9, n.fat!!, 0.001); assertEquals(10.6, n.saturatedFat!!, 0.001)
        assertEquals(56.3, n.sugars!!, 0.001); assertEquals(0.107, n.salt!!, 0.0001)
    }

    @Test fun germanLabelValuesOnNextLine() {
        val n = NutritionLabelParser.parse("Nährwerte pro 100 ml\nBrennwert 180 kJ / 42 kcal\nFett\n0 g\ndavon gesättigte Fettsäuren\n0 g\nKohlenhydrate 10,6 g\ndavon Zucker 10,6 g\nEiweiß 0 g\nSalz 0 g")
        assertEquals(42.0, n.energyKcal!!, 0.001); assertEquals(0.0, n.fat!!, 0.001)
        assertEquals(10.6, n.carbohydrates!!, 0.001); assertNull(n.fibre)
    }
}
