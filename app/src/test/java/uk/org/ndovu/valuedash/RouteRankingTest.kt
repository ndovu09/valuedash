package uk.org.ndovu.valuedash

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import uk.org.ndovu.valuedash.data.remote.GroceryItemPrice
import uk.org.ndovu.valuedash.engine.OptimizationEngine
import uk.org.ndovu.valuedash.engine.RouteType

/**
 * Regression tests for the route fixes of 11 Dec 2026 (v1.4.1):
 * shops are ranked by how much of the basket they have before price, branches with the same name are kept apart,
 * product names match in EN/FR/DE/LB, drinks and ready meals do not count as basic foods,
 * and one product can cover two basket entries ("Milk" and "milch").
 */
class RouteRankingTest {

    // Home near Perl / Schengen, as in the bug report
    private val homeLat = 49.4363
    private val homeLng = 6.4623

    private fun price(id: String, name: String, euros: String, store: String, lat: Double, lng: Double) =
        GroceryItemPrice(
            id = id, name = name, priceStr = euros, rawStoreName = store,
            storeLatStr = lat.toString(), storeLngStr = lng.toString(), recordedAt = "2026-12-01"
        )

    private fun routes(queries: List<String>, prices: List<GroceryItemPrice>, radiusKm: Double = 30.0) =
        OptimizationEngine.computeOptimizedRoutes(queries, prices, emptyMap(), homeLat, homeLng, maxRadiusKm = radiusKm)

    @Test
    fun shopWithMoreOfTheBasketBeatsShopWithOneCheapItem() {
        val prices = listOf(
            // Far shop with only milk: cheapest total, but it is missing most of the basket
            price("c1", "Lait Demi-Ecrémé UHT 50cL", "0.85", "Carrefour Thionville", 49.355, 6.141),
            // Nearer shop with four of the items
            price("d1", "8 french letzebuerger eeer", "3.19", "Delhaize", 49.4817, 6.3654),
            price("d2", "milk 1 litte", "1.65", "Delhaize", 49.4817, 6.3654),
            price("d3", "Bosto - Long grain & wild rice", "3.59", "Delhaize", 49.4817, 6.3654),
            price("d4", "Delhaize Thon Yellow fin", "2.75", "Delhaize", 49.4817, 6.3654)
        )
        val result = routes(listOf("Eggs", "Chicken Breast", "Oats", "Milk", "Rice", "Tuna", "milch"), prices)
        val best = result.first()
        assertEquals(RouteType.CHEAPEST_ONE_STOP, best.type)
        assertEquals("Delhaize", best.stops.single().storeName)
        assertEquals(listOf("Chicken Breast", "Oats"), best.missingItems)
    }

    @Test
    fun branchesWithTheSameNameAreSeparateShops() {
        val prices = listOf(
            price("r1", "Milch länger haltbar", "0.85", "Rewe", 49.4513, 6.4743),   // about 1.9 km away
            price("r2", "Jasminreis", "1.99", "Rewe", 49.4513, 6.4743),
            price("r3", "Basmati Express Reis", "1.49", "Rewe", 49.476, 6.386)      // about 7 km away
        )
        val best = routes(listOf("Milk", "Rice"), prices).first()
        val stop = best.stops.single()
        assertTrue("Nearest Rewe should be used, was ${stop.distanceKm} km", stop.distanceKm < 3.0)
        assertTrue(best.missingItems.isEmpty())
    }

    @Test
    fun oneCartonCoversMilkAndMilchAndIsCountedOnce() {
        val prices = listOf(price("m1", "milk 1 litte", "1.65", "Delhaize", 49.4817, 6.3654))
        val best = routes(listOf("Milk", "milch"), prices).first()
        assertTrue(best.missingItems.isEmpty())
        assertEquals(1, best.stops.single().items.size)
        assertEquals(1.65, best.cartSubtotal, 0.001)
    }

    @Test
    fun hustlerSplitIsOfferedWhenItFindsMoreOfTheBasket() {
        val prices = listOf(
            price("a1", "Rolled Oats 1kg", "1.00", "Aldi", 49.441, 6.466),
            price("l1", "Hähnchenbrustfilet 400g", "5.99", "Lidl", 49.445, 6.470)
        )
        val split = routes(listOf("Oats", "Chicken Breast"), prices).first()
        assertEquals(RouteType.HUSTLER_SPLIT, split.type)
        assertEquals(2, split.stops.size)
        assertTrue(split.missingItems.isEmpty())
    }

    @Test
    fun noRoutesForAnEmptyBasket() {
        assertTrue(routes(emptyList(), listOf(price("x", "Milk", "1.00", "Aldi", 49.44, 6.46))).isEmpty())
    }

    @Test
    fun shopsOutsideTheRadiusAreIgnored() {
        val prices = listOf(price("c1", "Lait UHT", "0.85", "Carrefour Thionville", 49.355, 6.141))
        assertTrue(routes(listOf("Milk"), prices, radiusKm = 10.0).isEmpty())
    }

    @Test
    fun foodNamesMatchInSeveralLanguages() {
        val m = OptimizationEngine::matchesQuery
        assertTrue(m("Delhaize Thon Yellow fin", "", "Tuna"))
        assertTrue(m("Thunfisch in eigenem Saft", "", "Tuna"))
        assertTrue(m("ja!, Rewe - Jasminreis", "", "Rice"))
        assertTrue(m("Riz basmati 1kg", "", "Rice"))
        assertTrue(m("8 french letzebuerger eeer", "", "Eggs"))
        assertTrue(m("Œufs frais x12", "", "Eggs"))
        assertTrue(m("Freilandeier 10 Stück", "", "Eggs"))
        assertTrue(m("Hähnchenbrustfilet 400g", "", "Chicken Breast"))
        assertTrue(m("Filet de poulet", "", "Chicken Breast"))
        assertTrue(m("Flocons d'avoine 500g", "", "Oats"))
        assertTrue(m("Kölln Haferflocken", "", "Oats"))
        assertTrue(m("Lait Demi-Ecrémé Stérilisé UHT", "", "Milk"))
        assertTrue(m("Frische Vollmilch 3,5%", "", "Milk"))
        assertTrue(m("milk 1 litte", "", "milch"))
        assertTrue(m("COCA-COLA SERVICES SA/NV - Coca-Cola Original", "", "Coke"))
    }

    @Test
    fun drinksDessertsAndReadyMealsAreNotBasicFoods() {
        val m = OptimizationEngine::matchesQuery
        assertFalse(m("Luxlait - Egg Nog", "", "Eggs"))
        assertFalse(m("prepmymeal - BUTTER CHICKEN", "", "Chicken Breast"))
        assertFalse(m("Protein Chocolate Brownie Flavour Milkshake 200 ml", "", "Milk"))
        assertFalse(m("Boisson à Base de Lait Fraise", "", "Milk"))
        assertFalse(m("Riz au lait vanille", "", "Rice"))
        assertFalse(m("Riz au lait vanille", "", "Milk"))
        assertFalse(m("Oatly - Haver barista edition", "", "Oats"))
        assertFalse(m("Salade de thon", "", "Tuna"))
        // ...unless the shopper asked for exactly that
        assertTrue(m("Lait chocolaté", "", "chocolate milk"))
        assertNotNull(m)
    }
}
