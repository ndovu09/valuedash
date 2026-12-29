package uk.org.ndovu.valuedash

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import uk.org.ndovu.valuedash.data.local.NutritionalItem
import uk.org.ndovu.valuedash.data.remote.GroceryItemPrice
import uk.org.ndovu.valuedash.engine.OptimizationEngine
import uk.org.ndovu.valuedash.engine.RouteType

class OptimizationEngineTest {

    @Test
    fun testHaversineDistance_LondonToParis() {
        // London (51.5074, -0.1278) to Paris (48.8566, 2.3522) is roughly ~343 km
        val distance = OptimizationEngine.calculateHaversineDistance(
            51.5074, -0.1278,
            48.8566, 2.3522
        )
        assertTrue("Distance should be between 330km and 360km", distance in 330.0..360.0)
    }

    @Test
    fun testTrueCostFormula() {
        // Cart total: 50.00
        // Round trip: 20 km
        // Fuel economy: 8.0 L / 100km -> Fuel used = (20/100) * 8.0 = 1.6 Liters
        // Fuel price: 2.00 / Liter -> Fuel cost = 3.20
        // Expected True Cost = 50.00 + 3.20 = 53.20
        val trueCost = OptimizationEngine.calculateTrueCost(
            cartPrice = 50.00,
            totalDistanceKm = 20.0,
            fuelConsumptionL100km = 8.0,
            fuelPricePerLiter = 2.00
        )
        assertEquals(53.20, trueCost, 0.001)
    }

    @Test
    fun testSearchNormalizationAndSynonyms() {
        // "COCA-COLA SERVICES SA/NV - Coca-Cola Original" in database
        val productName = "COCA-COLA SERVICES SA/NV - Coca-Cola Original"
        val category = "Beverages"

        // All of these should match regardless of punctuation, case, or aliases:
        assertTrue("cola should match", OptimizationEngine.matchesQuery(productName, category, "cola"))
        assertTrue("Cola should match", OptimizationEngine.matchesQuery(productName, category, "Cola"))
        assertTrue("COke should match", OptimizationEngine.matchesQuery(productName, category, "COke"))
        assertTrue("coke should match", OptimizationEngine.matchesQuery(productName, category, "coke"))
        assertTrue("Coca Cola should match", OptimizationEngine.matchesQuery(productName, category, "Coca Cola"))
        assertTrue("coca-cola! should match", OptimizationEngine.matchesQuery(productName, category, "coca-cola!"))
    }


    @Test
    fun testHustlerSplitRoutingComputation() {
        val userLat = 52.5200
        val userLon = 13.4050

        // Store A (Aldi) is cheap on oats and milk, but expensive on chicken
        val prices = listOf(
            GroceryItemPrice("1", "b1", "Rolled Oats (1kg)", "1.00", "Aldi", null, (userLat + 0.01).toString(), (userLon + 0.01).toString(), "User_A"),
            GroceryItemPrice("2", "b2", "Chicken Breast (1kg)", "12.00", "Aldi", null, (userLat + 0.01).toString(), (userLon + 0.01).toString(), "User_A"),

            // Store B (Lidl) is expensive on oats, but cheap on chicken
            GroceryItemPrice("3", "b1", "Rolled Oats (1kg)", "3.00", "Lidl", null, (userLat + 0.012).toString(), (userLon + 0.012).toString(), "User_B"),
            GroceryItemPrice("4", "b2", "Chicken Breast (1kg)", "6.00", "Lidl", null, (userLat + 0.012).toString(), (userLon + 0.012).toString(), "User_B")
        )

        val nutritionalDb = mapOf(
            "b1" to NutritionalItem("b1", "Rolled Oats", proteinPer100g = 13.0, carbsPer100g = 60.0, fatPer100g = 7.0, caloriesPer100g = 380.0, satietyScore = 4.5),
            "b2" to NutritionalItem("b2", "Chicken Breast", proteinPer100g = 31.0, carbsPer100g = 0.0, fatPer100g = 3.0, caloriesPer100g = 160.0, satietyScore = 4.9)
        )

        val routes = OptimizationEngine.computeOptimizedRoutes(
            searchQueries = listOf("Oats", "Chicken"),
            availablePrices = prices,
            nutritionalDb = nutritionalDb,
            userLat = userLat,
            userLon = userLon,
            maxRadiusKm = 10.0,
            fuelConsumptionL100km = 7.0,
            fuelPricePerLiter = 1.80,
            minHustlerSavingsThreshold = 1.00
        )

        assertNotNull("Routes should not be null", routes)
        assertTrue("Routes should be computed", routes.isNotEmpty())

        val hustlerRoute = routes.find { it.type == RouteType.HUSTLER_SPLIT }
        assertNotNull("Should discover Hustler Split route between Aldi & Lidl", hustlerRoute)
        assertEquals(2, hustlerRoute?.stops?.size)
    }
}
