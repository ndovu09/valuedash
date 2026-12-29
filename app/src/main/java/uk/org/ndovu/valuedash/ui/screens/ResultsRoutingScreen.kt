package uk.org.ndovu.valuedash.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import uk.org.ndovu.valuedash.engine.RouteOption
import uk.org.ndovu.valuedash.engine.RouteType
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ResultsRoutingScreen(
    routes: List<RouteOption>,
    currentLanguage: uk.org.ndovu.valuedash.ui.util.AppLanguage = uk.org.ndovu.valuedash.ui.util.AppLanguage.EN,
    onBackToSearch: () -> Unit,
    onAddMissingItem: (String) -> Unit = {},
    searchedItems: List<String> = emptyList(),
    radiusKm: Double = 15.0,
    cityName: String = "",
    userLat: Double = 0.0,
    userLon: Double = 0.0,
    onSearchWider: (Double) -> Unit = {},
    onAddPrices: () -> Unit = {},
    onTipDeveloper: (amount: Double) -> Unit
) {
    val context = LocalContext.current
    var showTipJarSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBackToSearch) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = uk.org.ndovu.valuedash.ui.util.Strings.get("optimal_itineraries", currentLanguage),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                // Tip Jar Trigger
                IconButton(onClick = { showTipJarSheet = true }) {
                    Icon(
                        imageVector = Icons.Default.Coffee,
                        contentDescription = "Tip Jar",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = uk.org.ndovu.valuedash.ui.util.Strings.get("true_cost_notice", currentLanguage),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }

            if (routes.isEmpty()) {
                item {
                    NoResultsCard(
                        searchedItems = searchedItems, radiusKm = radiusKm, cityName = cityName,
                        userLat = userLat, userLon = userLon, lang = currentLanguage,
                        onSearchWider = onSearchWider, onAddPrices = onAddPrices
                    )
                }
            }

            items(routes) { route ->
                RouteCardItem(route = route, currentLanguage = currentLanguage, context = context, onAddMissingItem = onAddMissingItem)
            }

            item {
                Spacer(modifier = Modifier.height(60.dp))
            }
        }
    }

    // Tip Jar Bottom Sheet
    if (showTipJarSheet) {
        ModalBottomSheet(
            onDismissRequest = { showTipJarSheet = false },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Coffee,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                )

                Text(
                    text = uk.org.ndovu.valuedash.ui.util.Strings.get("tip_jar", currentLanguage),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = uk.org.ndovu.valuedash.ui.util.Strings.get("tip_jar_desc", currentLanguage),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )

                Button(
                    onClick = {
                        onTipDeveloper(2.00)
                        scope.launch { sheetState.hide() }.invokeOnCompletion {
                            showTipJarSheet = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(uk.org.ndovu.valuedash.ui.util.Strings.get("tip_dev", currentLanguage))
                }

                OutlinedButton(
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "ValueDash - Grocery Price Tracker & Route Optimizer")
                            putExtra(Intent.EXTRA_TEXT, "Compare supermarket prices, calculate fuel costs, and save on groceries with ValueDash! Download: https://play.google.com/store/apps/details?id=uk.org.ndovu.valuedash")
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share ValueDash App"))
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(uk.org.ndovu.valuedash.ui.util.Strings.get("share_app", currentLanguage))
                }

                OutlinedButton(
                    onClick = {
                        scope.launch { sheetState.hide() }.invokeOnCompletion {
                            showTipJarSheet = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Close")
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun RouteCardItem(
    route: RouteOption,
    currentLanguage: uk.org.ndovu.valuedash.ui.util.AppLanguage = uk.org.ndovu.valuedash.ui.util.AppLanguage.EN,
    context: android.content.Context,
    onAddMissingItem: (String) -> Unit = {}
) {
    val isHustler = route.type == RouteType.HUSTLER_SPLIT

    // Interactive quantity state: map of item key -> quantity
    val itemQuantities = remember {
        mutableStateMapOf<String, Int>().apply {
            route.stops.flatMap { it.items }.forEach {
                put(it.priceEntry.id.ifBlank { it.priceEntry.name }, 1)
            }
        }
    }

    // Removed item keys
    val removedItemKeys = remember { androidx.compose.runtime.mutableStateSetOf<String>() }

    // Dynamic cart subtotal calculation based on quantities and non-removed items
    val currentCartSubtotal = route.stops.flatMap { it.items }.sumOf { item ->
        val key = item.priceEntry.id.ifBlank { item.priceEntry.name }
        if (removedItemKeys.contains(key)) {
            0.0
        } else {
            val qty = itemQuantities[key] ?: 1
            item.priceEntry.price * qty
        }
    }

    val currentTrueCost = currentCartSubtotal + route.fuelCost

    val currSymbol = route.stops.firstOrNull()?.items?.firstOrNull()?.priceEntry?.currencySymbol ?: "€"

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isHustler) Modifier.border(
                    2.dp,
                    MaterialTheme.colorScheme.secondary,
                    RoundedCornerShape(16.dp)
                ) else Modifier
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Title & Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = route.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (isHustler) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "$currSymbol${String.format(Locale.US, "%.2f", currentTrueCost)}",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                )
            }

            // Cost Breakdown
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Text(
                        text = "${uk.org.ndovu.valuedash.ui.util.Strings.get("cart_subtotal", currentLanguage)} $currSymbol${String.format(Locale.US, "%.2f", currentCartSubtotal)}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DirectionsCar,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    val travelText = if (route.travelDistanceKm > 0.0) {
                        "${String.format(Locale.US, "%.1f", route.travelDistanceKm)}km (+$currSymbol${String.format(Locale.US, "%.2f", route.fuelCost)} ${uk.org.ndovu.valuedash.ui.util.Strings.get("travel_fuel", currentLanguage)})"
                    } else {
                        uk.org.ndovu.valuedash.ui.util.Strings.get("cart_only", currentLanguage)
                    }
                    Text(
                        text = travelText,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

            // Unmatched / Missing Items Banner
            if (route.missingItems.isNotEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "⚠️ Items not found locally in radius:",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.error
                        )

                        for (missing in route.missingItems) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "• $missing",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                OutlinedButton(
                                    onClick = { onAddMissingItem(missing) },
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("+ Contribute Price", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Stops & Editable Items with Quantities & Removal
            for (stop in route.stops) {
                val activeStopItems = stop.items.filter { item ->
                    val key = item.priceEntry.id.ifBlank { item.priceEntry.name }
                    !removedItemKeys.contains(key)
                }

                if (activeStopItems.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val locationText = if (stop.distanceKm > 0.0) {
                                "${String.format(Locale.US, "%.1f", stop.distanceKm)}km ${uk.org.ndovu.valuedash.ui.util.Strings.get("away", currentLanguage)}"
                            } else {
                                uk.org.ndovu.valuedash.ui.util.Strings.get("location_unverified", currentLanguage)
                            }
                            Text(
                                text = "📍 ${uk.org.ndovu.valuedash.ui.util.Strings.get("stop_label", currentLanguage)}: ${stop.storeName} ($locationText)",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.primary
                            )

                            if (stop.latitude != 0.0 && stop.longitude != 0.0) {
                                Text(
                                    text = "🗺️ Map",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .clickable {
                                            val mapUri = Uri.parse("https://www.google.com/maps?q=${stop.latitude},${stop.longitude}")
                                            context.startActivity(Intent(Intent.ACTION_VIEW, mapUri))
                                        }
                                        .padding(4.dp)
                                )
                            }
                        }

                        for (item in activeStopItems) {
                            val key = item.priceEntry.id.ifBlank { item.priceEntry.name }
                            val currentQty = itemQuantities[key] ?: 1
                            val recordedDate = item.priceEntry.recordedAt.split(" ").firstOrNull() ?: ""

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                        Text(
                                            text = item.priceEntry.cleanName,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                                        )

                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            if (recordedDate.isNotBlank()) {
                                                Text(
                                                    text = "🗓️ $recordedDate",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                                )
                                            }
                                            if (item.priceEntry.username.isNotBlank()) {
                                                Text(
                                                    text = "• by ${item.priceEntry.username}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                                )
                                            }


                                        }

                                        if (item.nutritionalItem != null) {
                                            val n = item.nutritionalItem
                                            Text(
                                                text = "🥗 ${n.caloriesPer100g}kcal • ${n.proteinPer100g}g Pro • ${n.carbsPer100g}g Carb • ${n.fatPer100g}g Fat / 100g",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.tertiary,
                                                modifier = Modifier.padding(top = 4.dp)
                                            )
                                        }

                                        item.pricePer10gProtein?.let { proteinCost ->
                                            Text(
                                                text = "${item.priceEntry.currencySymbol}${String.format(Locale.US, "%.2f", proteinCost)} / 10g Protein",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                        }
                                    }

                                    // Quantity Stepper (- Qty +) & Delete Button
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        IconButton(
                                            onClick = {
                                                if (currentQty > 1) {
                                                    itemQuantities[key] = currentQty - 1
                                                } else {
                                                    removedItemKeys.add(key)
                                                }
                                            },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Remove,
                                                contentDescription = "Decrease Quantity",
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }

                                        Text(
                                            text = "${currentQty}x",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                        )

                                        IconButton(
                                            onClick = {
                                                itemQuantities[key] = currentQty + 1
                                            },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Add,
                                                contentDescription = "Increase Quantity",
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }

                                        Text(
                                            text = "${item.priceEntry.currencySymbol}${String.format(Locale.US, "%.2f", item.priceEntry.price * currentQty)}",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                        )

                                        IconButton(
                                            onClick = { removedItemKeys.add(key) },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Remove Item",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Share / Export Shopping List CTA with App Link
            val primaryStoreName = route.stops.firstOrNull()?.storeName ?: "Store"
            Button(
                onClick = {
                    val activeStopsText = route.stops.mapNotNull { stop ->
                        val activeItems = stop.items.filter { item ->
                            val key = item.priceEntry.id.ifBlank { item.priceEntry.name }
                            !removedItemKeys.contains(key)
                        }
                        if (activeItems.isEmpty()) null
                        else {
                            val stopSubtotal = activeItems.sumOf {
                                val key = it.priceEntry.id.ifBlank { it.priceEntry.name }
                                val qty = itemQuantities[key] ?: 1
                                it.priceEntry.price * qty
                            }
                            val mapLocationText = if (stop.latitude != 0.0 && stop.longitude != 0.0) {
                                "📍 Store: ${stop.storeName} (${String.format(Locale.US, "%.1f", stop.distanceKm)}km away)\nCoordinates: ${stop.latitude}, ${stop.longitude}\nMap: https://www.google.com/maps?q=${stop.latitude},${stop.longitude}"
                            } else {
                                "📍 Store: ${stop.storeName} (Location unverified)"
                            }

                            mapLocationText + "\n" + activeItems.joinToString("\n") {
                                val key = it.priceEntry.id.ifBlank { it.priceEntry.name }
                                val qty = itemQuantities[key] ?: 1
                                "• ${qty}x ${it.priceEntry.name} - €${String.format(Locale.US, "%.2f", it.priceEntry.price * qty)}"
                            } + "\nSubtotal: €${String.format(Locale.US, "%.2f", stopSubtotal)}"
                        }
                    }.joinToString("\n\n")

                    val shareText = "🛒 ValueDash Shopping Plan ($primaryStoreName)\n" +
                            "Total Cart: €${String.format(Locale.US, "%.2f", currentCartSubtotal)}\n" +
                            "Travel: ${String.format(Locale.US, "%.1f", route.travelDistanceKm)}km (+€${String.format(Locale.US, "%.2f", route.fuelCost)} Fuel)\n" +
                            "True Cost: €${String.format(Locale.US, "%.2f", currentTrueCost)}\n\n" +
                            activeStopsText + "\n\n" +
                            "Find the cheapest grocery routes in your area! Download ValueDash on Google Play:\n" +
                            "https://play.google.com/store/apps/details?id=uk.org.ndovu.valuedash"

                    val sendIntent = Intent().apply {
                        action = Intent.ACTION_SEND
                        putExtra(Intent.EXTRA_TEXT, shareText)
                        type = "text/plain"
                    }
                    context.startActivity(Intent.createChooser(sendIntent, "Share or Export Shopping List"))
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("📤 Export / Share Shopping List")
            }
        }
    }
}

/**
 * Shown when nothing was found: says what was searched and how far, names the nearest shop that does have
 * community prices and offers to search that far (PrimeTestLab M-03 and S-03).
 */
@Composable
private fun NoResultsCard(
    searchedItems: List<String>,
    radiusKm: Double,
    cityName: String,
    userLat: Double,
    userLon: Double,
    lang: uk.org.ndovu.valuedash.ui.util.AppLanguage,
    onSearchWider: (Double) -> Unit,
    onAddPrices: () -> Unit
) {
    val texts = uk.org.ndovu.valuedash.ui.util.S3
    // null = still looking; Pair(name, km) = nearest shop; Pair("", -1) = none known
    var nearest by remember { mutableStateOf<Pair<String, Int>?>(null) }
    LaunchedEffect(userLat, userLon) {
        val shops = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            runCatching { uk.org.ndovu.valuedash.data.remote.ValueDashApi.create().storesWithPrices().body()?.data }.getOrNull()
        }.orEmpty()
        val best = shops.filter { it.lat != null && it.lng != null && it.prices > 0 }
            .minByOrNull { distanceKm(userLat, userLon, it.lat!!, it.lng!!) }
        nearest = if (best == null) Pair("", -1)
        else Pair(best.name, kotlin.math.ceil(distanceKm(userLat, userLon, best.lat!!, best.lng!!)).toInt())
    }
    val itemsText = when {
        searchedItems.isEmpty() -> "…"
        searchedItems.size <= 4 -> searchedItems.joinToString(", ")
        else -> searchedItems.take(4).joinToString(", ") + " …"
    }
    val place = cityName.substringBefore(",").trim().ifBlank { "…" }
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(texts.t("none_title", lang), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface)
            Text(texts.f("none_body", lang, itemsText, radiusKm.toInt(), place), style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
            val n = nearest
            when {
                n == null -> Text(texts.t("none_checking", lang), style = MaterialTheme.typography.bodySmall)
                n.second < 0 -> Text(texts.t("none_far", lang), style = MaterialTheme.typography.bodyMedium)
                else -> {
                    Text(texts.f("none_nearest", lang, n.first, n.second), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                    // Offer a wider search only when that shop is outside the radius just searched.
                    if (n.second > radiusKm && n.second <= 200) {
                        val wider = (((n.second + 4) / 5) * 5).coerceAtLeast(radiusKm.toInt() + 5)
                        Button(onClick = { onSearchWider(wider.toDouble()) }, modifier = Modifier.fillMaxWidth()) {
                            Text(texts.f("none_wider", lang, wider))
                        }
                    }
                }
            }
            Text(texts.t("none_help", lang), style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
            OutlinedButton(onClick = onAddPrices, modifier = Modifier.fillMaxWidth()) {
                Text(texts.t("none_add", lang))
            }
        }
    }
}

private fun distanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val r = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = kotlin.math.sin(dLat / 2).let { it * it } +
        kotlin.math.cos(Math.toRadians(lat1)) * kotlin.math.cos(Math.toRadians(lat2)) * kotlin.math.sin(dLon / 2).let { it * it }
    return 2 * r * kotlin.math.asin(kotlin.math.sqrt(a))
}
