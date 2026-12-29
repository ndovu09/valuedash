package uk.org.ndovu.valuedash.engine

import uk.org.ndovu.valuedash.data.local.NutritionalItem
import uk.org.ndovu.valuedash.data.remote.GroceryItemPrice
import java.util.Calendar
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

enum class RouteType {
    CHEAPEST_ONE_STOP,
    HUSTLER_SPLIT,
    CLOSEST_COMPLETE
}

data class StoreItemMatch(
    val priceEntry: GroceryItemPrice,
    val matchedSearchQuery: String,
    val nutritionalItem: NutritionalItem? = null,
    val pricePer10gProtein: Double? = null,
    val waitToBuyAlert: Boolean = false,
    val priceDropPercentEstimate: Double = 0.0
)

data class StoreStop(
    val storeName: String,
    val latitude: Double,
    val longitude: Double,
    val distanceKm: Double,
    val items: List<StoreItemMatch>,
    val subtotalPrice: Double
)

data class RouteOption(
    val type: RouteType,
    val title: String,
    val stops: List<StoreStop>,
    val cartSubtotal: Double,
    val travelDistanceKm: Double,
    val fuelCost: Double,
    val trueCost: Double,
    val missingItems: List<String> = emptyList(),
    val savingsVsBaseline: Double? = null
)

object OptimizationEngine {

    /**
     * Calculates the great-circle distance between two GPS coordinates using the Haversine formula.
     */
    fun calculateHaversineDistance(
        lat1: Double, lon1: Double,
        lat2: Double, lon2: Double
    ): Double {
        val r = 6371.0 // Earth radius in kilometers
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }

    /**
     * Computes the fuel driving cost for a total distance in km.
     */
    fun calculateFuelCost(
        totalDistanceKm: Double,
        fuelConsumptionL100km: Double = 7.5,
        fuelPricePerLiter: Double = 1.85
    ): Double {
        val totalLiters = (totalDistanceKm / 100.0) * fuelConsumptionL100km
        return totalLiters * fuelPricePerLiter
    }

    /**
     * Computes the "True Cost" combining cart subtotal and fuel expense.
     */
    fun calculateTrueCost(
        cartPrice: Double,
        totalDistanceKm: Double,
        fuelConsumptionL100km: Double = 7.5,
        fuelPricePerLiter: Double = 1.85
    ): Double {
        return cartPrice + calculateFuelCost(totalDistanceKm, fuelConsumptionL100km, fuelPricePerLiter)
    }

    /**
     * Calculates the Nutritional ROI (€ per 10g protein) according to the Mk.42 formula:
     * €/10g = (Price / (ProteinPer100g * (PackageGrams / 100))) * 10
     */
    fun calculateProteinCost(
        price: Double,
        proteinPer100g: Double,
        packageWeightGrams: Double = 500.0
    ): Double? {
        val totalProteinInPack = proteinPer100g * (packageWeightGrams / 100.0)
        if (totalProteinInPack <= 0) return null
        return (price / totalProteinInPack) * 10.0
    }

    /**
     * Predicts potential price drops based on historical variance and promotional days (e.g., routine Thursday drops).
     */
    fun analyzePriceTrend(
        currentPrice: Double,
        history: List<GroceryItemPrice>
    ): Pair<Boolean, Double> {
        val calendar = Calendar.getInstance()
        val currentDayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)

        // Routine Thursday price drops check (Calendar.THURSDAY = 5)
        val isBeforeThursdayDrop = currentDayOfWeek == Calendar.TUESDAY || currentDayOfWeek == Calendar.WEDNESDAY

        if (history.size >= 2) {
            val prices = history.map { it.price }
            val avg = prices.average()
            val variance = prices.map { (it - avg).pow(2) }.average()
            val stdDev = sqrt(variance)

            val isElevated = currentPrice > (avg + 0.5 * stdDev)
            if (isElevated || isBeforeThursdayDrop) {
                val dropPercent = if (avg > 0) ((currentPrice - avg).coerceAtLeast(0.15 * currentPrice) / currentPrice) * 100 else 15.0
                return Pair(true, dropPercent)
            }
        } else if (isBeforeThursdayDrop) {
            return Pair(true, 15.0)
        }

        return Pair(false, 0.0)
    }

    private val stopWords = setOf("st", "la", "le", "de", "des", "du", "in", "and", "or", "of", "to", "a", "an", "the", "with", "sp", "z", "o", "g", "l", "ml", "cl")

    /**
     * A basic food the matcher understands in EN / FR / DE / LB (plus a little NL).
     * [query] recognises the shopper's word, [product] recognises shop product names,
     * and [exclude] rejects products that only mention the food (drinks, ready meals, sweets).
     * An exclusion is ignored when the shopper typed that word themselves (e.g. "chocolate milk").
     */
    private class Staple(queryPattern: String, productPattern: String, val exclude: List<String>) {
        val query = Regex(queryPattern, RegexOption.IGNORE_CASE)
        val product = Regex(productPattern, RegexOption.IGNORE_CASE)
    }

    private val staples = listOf(
        // Cola
        Staple(
            "\\b(coca|cola|coke|pepsi)\\b",
            "\\b(coca|cola|coke|pepsi)\\b",
            emptyList()
        ),
        // Chocolate (checked before milk so "milk chocolate" means chocolate)
        Staple(
            "\\b(choc|chocolat|chocolate|chocolade|schokolade|truffle|bounty|kinder|meurisse|oxfam)\\b",
            "\\b(choc|chocolat|chocolate|chocolade|schokolade|truffle|bounty|kinder|meurisse|oxfam)\\b",
            emptyList()
        ),
        // Oats
        Staple(
            "\\b(oat|oats|porridge|avoine|hafer\\w*|haver\\w*)\\b",
            "\\b(oat|oats|porridge|avoine|hafer\\w*|haver\\w*)\\b",
            listOf("oatly", "barista", "drink", "boisson", "getränk", "lait", "milk", "milch", "bar", "cookie", "biscuit", "keks", "riegel")
        ),
        // Eggs
        Staple(
            "\\b(egg|eggs|oeuf|oeufs|œuf|œufs|eier|ei|eeer|eeër)\\b",
            "\\b(egg|eggs|oeuf|oeufs|œuf|œufs|eier|ei|eeer|eeër|\\w+eier)\\b",
            listOf("nog", "likör", "liqueur", "chocolat", "choco", "kinder", "nudel", "nouille", "pasta", "noodle", "mayo", "salade", "salad", "salat", "sandwich")
        ),
        // Chicken
        Staple(
            "\\b(chicken|poulet|hähnchen\\w*|hühnchen|huhn|kip)\\b",
            "\\b(chicken|poulet|\\w*hähnchen\\w*|hühnchen|huhn|kip|kipfilet)\\b",
            listOf("butter chicken", "curry", "nugget", "soup", "soupe", "suppe", "bouillon", "brühe", "stock", "meal", "sandwich",
                "pizza", "chips", "crisps", "flavour", "saveur", "salad", "salade", "salat", "wrap", "noodle", "nouille", "nudel")
        ),
        // Pasta
        Staple(
            "\\b(pasta|pâtes|spaghetti|nouilles|nudeln|penne|fusilli)\\b",
            "\\b(pasta|pâtes|spaghetti|nouilles|nudeln|penne|fusilli|tagliatelle|macaroni)\\b",
            listOf("sauce", "soße", "salade", "salad", "salat")
        ),
        // Bread
        Staple(
            "\\b(bread|pain|brot|brout|toast|baguette)\\b",
            "\\b(bread|pain|\\w*brot|brout|toast|baguette)\\b",
            listOf("chocolat", "raisin", "épice", "crumbs", "chapelure", "paniermehl")
        ),
        // Rice
        Staple(
            "\\b(rice|riz|reis|rijst|ris)\\b",
            "\\b(rice|riz|rijst|\\w*reis)\\b",
            listOf("au lait", "pudding", "milchreis", "dessert", "cake", "galette", "waffel", "crisp", "chips", "krispies", "drink", "boisson",
                "rice milk", "vinegar", "vinaigre", "essig", "noodle", "nouille", "nudel", "preis")
        ),
        // Tuna
        Staple(
            "\\b(tuna|thon|thunfisch|tonijn|thoun)\\b",
            "\\b(tuna|thon|thunfisch\\w*|tonijn)\\b",
            listOf("salade", "salad", "salat", "pizza", "sandwich", "rillettes", "pâté", "wrap", "chat", "cat food", "katze", "felix", "whiskas")
        ),
        // Milk (cow's milk; plant drinks, flavoured drinks and desserts are left out)
        Staple(
            "\\b(milk|lait|milch|mëllech|mellech)\\b",
            "\\b(milk|lait|\\w*milch|mëllech|mellech)\\b",
            listOf("shake", "chocolat", "choco", "kakao", "cacao", "nog", "riz au lait", "milchreis", "boisson", "drink", "getränk",
                "yaourt", "yogurt", "yoghurt", "joghurt", "dessert", "pudding", "fraise", "strawberry", "banane", "banana", "vanille", "vanilla",
                "protein", "crème", "cream", "sahne", "beurre", "butter", "coco", "kokos", "avoine", "oat", "hafer", "soja", "soy",
                "amande", "almond", "mandel", "corps", "body", "toilette", "solaire", "café", "coffee", "kaffee", "condensé", "kondens")
        )
    )

    /**
     * Matches a shopper's query against a product name, understanding the basic foods above in several languages.
     */
    fun matchesQuery(productName: String, category: String, query: String): Boolean {
        val qClean = query.trim().lowercase(Locale.ROOT).replace("œ", "oe")
        if (qClean.isBlank()) return false

        val pClean = productName.replace("-", " ").replace("_", " ").lowercase(Locale.ROOT).replace("œ", "oe")

        // Basic foods: synonym match plus exclusions
        val staple = staples.firstOrNull { it.query.containsMatchIn(qClean) }
        if (staple != null) {
            if (!staple.product.containsMatchIn(pClean)) return false
            return staple.exclude.none { word -> !qClean.contains(word) && pClean.contains(word) }
        }

        // Direct case-insensitive substring
        if (productName.contains(query, ignoreCase = true) || category.contains(query, ignoreCase = true)) {
            return true
        }

        // Word-level token matching with stop-word filter
        val queryTokens = qClean
            .split(Regex("[^a-z0-9]+"))
            .filter { it.length >= 2 && !stopWords.contains(it) }

        val nameTokens = pClean
            .split(Regex("[^a-z0-9]+"))
            .filter { it.length >= 2 && !stopWords.contains(it) }

        if (queryTokens.isEmpty() || nameTokens.isEmpty()) return false

        return queryTokens.any { qTok ->
            nameTokens.any { nTok ->
                nTok == qTok || (nTok.length >= 3 && qTok.length >= 3 && (nTok.contains(qTok) || qTok.contains(nTok)))
            }
        }
    }

    private val distantStoreKeywords = listOf(
        "zimbabwe", "south africa", "pick n pay", "pnp", "woolworths za", "family food centre", "checkers za", "qatar", "baladna"
    )

    /** Prices for the same shop name within this distance of each other are treated as one branch. */
    private const val BRANCH_RADIUS_KM = 0.5

    /** One physical shop: a name plus a location (0.0 / 0.0 when the location is unknown). */
    private data class Branch(val name: String, val lat: Double, val lng: Double) {
        val located: Boolean get() = lat != 0.0 && lng != 0.0
    }

    /** What one branch can supply for the basket. */
    private class Candidate(
        val branch: Branch,
        val items: List<StoreItemMatch>,          // distinct products (one carton can cover "Milk" and "milch")
        val byQuery: Map<String, StoreItemMatch>, // lower-case query -> product that covers it
        val distanceKm: Double                    // -1.0 when the location is unknown
    ) {
        val subtotal: Double get() = items.sumOf { it.priceEntry.price }
        val coverage: Int get() = byQuery.size
    }

    /**
     * Splits prices into branches: same shop name AND within [BRANCH_RADIUS_KM] of each other.
     * Prices without a location join their shop's branch only when exactly one branch of that name is nearby;
     * otherwise they form their own "location unverified" branch.
     */
    private fun groupIntoBranches(prices: List<GroceryItemPrice>): Map<Branch, List<GroceryItemPrice>> {
        val result = linkedMapOf<Branch, MutableList<GroceryItemPrice>>()
        val unlocated = mutableListOf<GroceryItemPrice>()

        for (p in prices) {
            if (p.latitude == 0.0 || p.longitude == 0.0) { unlocated.add(p); continue }
            val existing = result.keys.firstOrNull { b ->
                b.located && b.name.equals(p.storeName, ignoreCase = true) &&
                    calculateHaversineDistance(b.lat, b.lng, p.latitude, p.longitude) <= BRANCH_RADIUS_KM
            }
            val key = existing ?: Branch(p.storeName, p.latitude, p.longitude)
            result.getOrPut(key) { mutableListOf() }.add(p)
        }

        for (p in unlocated) {
            val sameName = result.keys.filter { it.located && it.name.equals(p.storeName, ignoreCase = true) }
            val key = if (sameName.size == 1) sameName.first() else Branch(p.storeName, 0.0, 0.0)
            result.getOrPut(key) { mutableListOf() }.add(p)
        }
        return result
    }

    /** Fewer missing items first, then the lowest true cost. */
    private val routeOrder = compareBy<RouteOption>({ it.missingItems.size }, { it.trueCost })

    /**
     * Executes the True Cost & Hustler Split routing optimization.
     * Routes are ranked by how much of the basket they cover first, and by true cost second,
     * so a shop is never picked just because it stocks fewer of the items.
     */
    fun computeOptimizedRoutes(
        searchQueries: List<String>,
        availablePrices: List<GroceryItemPrice>,
        nutritionalDb: Map<String, NutritionalItem>, // Barcode -> Entity
        userLat: Double,
        userLon: Double,
        maxRadiusKm: Double = 15.0,
        fuelConsumptionL100km: Double = 7.5,
        fuelPricePerLiter: Double = 1.85,
        minHustlerSavingsThreshold: Double = 3.50, // Minimum savings in € to justify multi-stop
        maxHustlerRoutes: Int = 3
    ): List<RouteOption> {
        val queries = searchQueries.filter { it.isNotBlank() }
        if (queries.isEmpty()) return emptyList()

        // 1. Filter prices within user's radius
        val nearbyPrices = availablePrices.filter { price ->
            val sName = price.storeName.lowercase(Locale.ROOT)
            val cName = price.country.lowercase(Locale.ROOT)

            val isExplicitlyDistant = distantStoreKeywords.any { sName.contains(it) || cName.contains(it) }

            if (isExplicitlyDistant) {
                false
            } else if (price.latitude != 0.0 && price.longitude != 0.0) {
                calculateHaversineDistance(userLat, userLon, price.latitude, price.longitude) <= maxRadiusKm
            } else {
                true // Local community un-geotagged entries
            }
        }

        // 2. Work out what each branch can supply
        val candidates = groupIntoBranches(nearbyPrices).mapNotNull { (branch, items) ->
            val byQuery = linkedMapOf<String, StoreItemMatch>()
            for (query in queries) {
                val key = query.lowercase(Locale.ROOT)
                if (byQuery.containsKey(key)) continue
                val matchingPrice = items
                    .filter { matchesQuery(it.cleanName, it.category, query) }
                    .minByOrNull { it.price } ?: continue

                val nutrition = nutritionalDb[matchingPrice.barcode] ?: nutritionalDb[key]
                val proteinCost = if (nutrition != null && nutrition.proteinPer100g > 0) {
                    calculateProteinCost(matchingPrice.price, nutrition.proteinPer100g, 500.0)
                } else null
                val (waitToBuy, dropPercent) = analyzePriceTrend(matchingPrice.price, items.filter { it.name.equals(matchingPrice.name, true) })

                byQuery[key] = StoreItemMatch(
                    priceEntry = matchingPrice,
                    matchedSearchQuery = query,
                    nutritionalItem = nutrition,
                    pricePer10gProtein = proteinCost,
                    waitToBuyAlert = waitToBuy,
                    priceDropPercentEstimate = dropPercent
                )
            }
            if (byQuery.isEmpty()) return@mapNotNull null

            val distinctItems = byQuery.values.distinctBy { it.priceEntry.id.ifBlank { it.priceEntry.name } }
            val dist = if (branch.located) calculateHaversineDistance(userLat, userLon, branch.lat, branch.lng) else -1.0
            if (dist > maxRadiusKm) return@mapNotNull null
            Candidate(branch, distinctItems, byQuery, dist)
        }

        fun missingFor(covered: Set<String>) = queries.filter { !covered.contains(it.lowercase(Locale.ROOT)) }
        fun stopFor(c: Candidate, items: List<StoreItemMatch> = c.items, dist: Double = c.distanceKm) =
            StoreStop(c.branch.name, c.branch.lat, c.branch.lng, dist, items, items.sumOf { it.priceEntry.price })
        fun oneStopTrueCost(c: Candidate) =
            if (c.distanceKm > 0.0) calculateTrueCost(c.subtotal, c.distanceKm * 2, fuelConsumptionL100km, fuelPricePerLiter) else c.subtotal

        val resultRoutes = mutableListOf<RouteOption>()

        // 3. Cheapest One-Stop: among the shops that cover the MOST items, the lowest true cost
        val bestCoverage = candidates.maxOfOrNull { it.coverage } ?: 0
        val cheapestOneStop = candidates
            .filter { it.coverage == bestCoverage }
            .minByOrNull { oneStopTrueCost(it) }

        cheapestOneStop?.let { c ->
            val roundTrip = if (c.distanceKm > 0.0) c.distanceKm * 2 else 0.0
            val fuel = if (c.distanceKm > 0.0) calculateFuelCost(roundTrip, fuelConsumptionL100km, fuelPricePerLiter) else 0.0
            resultRoutes.add(
                RouteOption(
                    type = RouteType.CHEAPEST_ONE_STOP,
                    title = "Cheapest One-Stop",
                    stops = listOf(stopFor(c)),
                    cartSubtotal = c.subtotal,
                    travelDistanceKm = roundTrip,
                    fuelCost = fuel,
                    trueCost = c.subtotal + fuel,
                    missingItems = missingFor(c.byQuery.keys)
                )
            )
        }

        // 4. Closest Complete: nearest shop that has everything (shops with a known location first)
        val closestComplete = candidates
            .filter { it.coverage == queries.map { q -> q.lowercase(Locale.ROOT) }.distinct().size }
            .minWithOrNull(compareBy<Candidate>({ !it.branch.located }, { it.distanceKm }))
        if (closestComplete != null && closestComplete.branch != cheapestOneStop?.branch) {
            val c = closestComplete
            val roundTrip = if (c.distanceKm > 0.0) c.distanceKm * 2 else 0.0
            val fuel = calculateFuelCost(roundTrip, fuelConsumptionL100km, fuelPricePerLiter)
            resultRoutes.add(
                RouteOption(
                    type = RouteType.CLOSEST_COMPLETE,
                    title = "Closest Complete",
                    stops = listOf(stopFor(c)),
                    cartSubtotal = c.subtotal,
                    travelDistanceKm = roundTrip,
                    fuelCost = fuel,
                    trueCost = c.subtotal + fuel,
                    missingItems = emptyList()
                )
            )
        }

        // 5. Multi-Store "Hustler Split": worth it if it finds more of the basket, or the same amount for less
        val baseline = resultRoutes.firstOrNull { it.type == RouteType.CHEAPEST_ONE_STOP }
        val baselineMissing = baseline?.missingItems?.size ?: queries.size
        val baselineTrueCost = baseline?.trueCost ?: Double.MAX_VALUE
        val located = candidates.filter { it.branch.located }
        val splits = mutableListOf<RouteOption>()

        for (i in located.indices) {
            for (j in i + 1 until located.size) {
                val a = located[i]
                val b = located[j]
                val splitA = mutableListOf<StoreItemMatch>()
                val splitB = mutableListOf<StoreItemMatch>()
                val covered = mutableSetOf<String>()

                for (query in queries) {
                    val key = query.lowercase(Locale.ROOT)
                    val matchA = a.byQuery[key]
                    val matchB = b.byQuery[key]
                    val pick = when {
                        matchA != null && matchB != null -> if (matchA.priceEntry.price <= matchB.priceEntry.price) matchA to splitA else matchB to splitB
                        matchA != null -> matchA to splitA
                        matchB != null -> matchB to splitB
                        else -> null
                    } ?: continue
                    covered.add(key)
                    val (match, list) = pick
                    // One product can cover two basket entries (e.g. "Milk" and "milch"): buy it once
                    if (list.none { it.priceEntry.id.ifBlank { it.priceEntry.name } == match.priceEntry.id.ifBlank { match.priceEntry.name } }) {
                        list.add(match)
                    }
                }
                if (splitA.isEmpty() || splitB.isEmpty()) continue

                val distToA = calculateHaversineDistance(userLat, userLon, a.branch.lat, a.branch.lng)
                val distAB = calculateHaversineDistance(a.branch.lat, a.branch.lng, b.branch.lat, b.branch.lng)
                val distBToHome = calculateHaversineDistance(b.branch.lat, b.branch.lng, userLat, userLon)
                val totalDistance = distToA + distAB + distBToHome
                val cartSum = splitA.sumOf { it.priceEntry.price } + splitB.sumOf { it.priceEntry.price }
                val fuel = calculateFuelCost(totalDistance, fuelConsumptionL100km, fuelPricePerLiter)
                val trueCost = cartSum + fuel
                val missing = missingFor(covered)
                val savings = baselineTrueCost - trueCost
                val extraItems = baselineMissing - missing.size

                val worthIt = extraItems > 0 || (extraItems == 0 && savings >= minHustlerSavingsThreshold)
                if (!worthIt) continue

                val title = if (extraItems > 0) {
                    "The Hustler Split (+$extraItems item${if (extraItems == 1) "" else "s"})"
                } else {
                    "The Hustler Split (Save €${String.format(Locale.US, "%.2f", savings)})"
                }
                splits.add(
                    RouteOption(
                        type = RouteType.HUSTLER_SPLIT,
                        title = title,
                        stops = listOf(stopFor(a, splitA, distToA), stopFor(b, splitB, distAB)),
                        cartSubtotal = cartSum,
                        travelDistanceKm = totalDistance,
                        fuelCost = fuel,
                        trueCost = trueCost,
                        missingItems = missing,
                        savingsVsBaseline = if (extraItems == 0) savings else null
                    )
                )
            }
        }
        resultRoutes.addAll(splits.sortedWith(routeOrder).take(maxHustlerRoutes))

        return resultRoutes.sortedWith(routeOrder)
    }
}
