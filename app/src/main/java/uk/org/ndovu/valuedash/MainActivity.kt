package uk.org.ndovu.valuedash

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import uk.org.ndovu.valuedash.data.local.AppDatabase
import uk.org.ndovu.valuedash.data.local.NutritionalItem
import uk.org.ndovu.valuedash.data.pref.UserPreferencesRepository
import uk.org.ndovu.valuedash.data.remote.GroceryApi
import uk.org.ndovu.valuedash.data.remote.GroceryItemPrice
import uk.org.ndovu.valuedash.engine.OptimizationEngine
import uk.org.ndovu.valuedash.engine.RouteOption
import uk.org.ndovu.valuedash.ui.scanner.BarcodeScannerOverlay
import uk.org.ndovu.valuedash.ui.scanner.PriceContributionDialog
import uk.org.ndovu.valuedash.ui.screens.LocationPromptScreen
import uk.org.ndovu.valuedash.ui.screens.OmniSearchScreen
import uk.org.ndovu.valuedash.ui.screens.RadarScreen
import uk.org.ndovu.valuedash.ui.screens.ResultsRoutingScreen
import uk.org.ndovu.valuedash.ui.screens.WelcomeScreen
import uk.org.ndovu.valuedash.ui.theme.ThemeMode
import uk.org.ndovu.valuedash.ui.theme.ValueDashTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class MainActivity : ComponentActivity() {

    private val userPrefsRepo by lazy { UserPreferencesRepository(applicationContext) }
    private val database by lazy { AppDatabase.getDatabase(applicationContext) }
    private val groceryApi by lazy { GroceryApi.create() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()


        setContent {
            val userSettings by userPrefsRepo.userSettingsFlow.collectAsState(
                initial = null
            )

            val currentTheme = userSettings?.themeMode ?: ThemeMode.LIGHT

            ValueDashTheme(themeMode = currentTheme) {
                MainAppScaffold(
                    userPrefsRepo = userPrefsRepo,
                    database = database,
                    groceryApi = groceryApi,
                    onShowToast = { msg ->
                        Toast.makeText(this@MainActivity, msg, Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }
}

@Composable
fun MainAppScaffold(
    userPrefsRepo: UserPreferencesRepository,
    database: AppDatabase,
    groceryApi: GroceryApi,
    onShowToast: (String) -> Unit
) {
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()
    val currentContext = androidx.compose.ui.platform.LocalContext.current

    val userSettings by userPrefsRepo.userSettingsFlow.collectAsState(initial = null)
    val teamCode by userPrefsRepo.teamCodeFlow.collectAsState(initial = "")
    val currentTheme = userSettings?.themeMode ?: ThemeMode.LIGHT

    val viewModel = androidx.lifecycle.viewmodel.compose.viewModel<uk.org.ndovu.valuedash.ui.viewmodel.MainViewModel>()

    // Pricing cache from OVH flat-file ledger
    var cachedPrices by viewModel::cachedPrices
    var nutritionalMap by remember { mutableStateOf<Map<String, NutritionalItem>>(emptyMap()) }

    // Computed routes
    var calculatedRoutes by viewModel::calculatedRoutes

    // Active shopping criteria (Persistent Basket from DataStore)
    val activeBasketItems = remember {
        androidx.compose.runtime.mutableStateListOf<String>()
    }

    val persistentBasket by userPrefsRepo.userBasketFlow.collectAsState(initial = emptyList())

    LaunchedEffect(persistentBasket) {
        if (persistentBasket.isNotEmpty() && activeBasketItems.isEmpty()) {
            activeBasketItems.addAll(uk.org.ndovu.valuedash.ui.util.Basket.dedupe(persistentBasket))
        }
    }

    val activeSearchQueries = viewModel.activeSearchQueries
    var activeRadiusKm by viewModel::activeRadiusKm
    var activeFuelEconomy by viewModel::activeFuelEconomy

    // Scanner dialog states
    var showScanner by remember { mutableStateOf(false) }
    var scannedBarcodeForSubmission by remember { mutableStateOf<String?>(null) }
    var detectedProductName by remember { mutableStateOf("") }
    var detectedProductBrand by remember { mutableStateOf("") }
    var detectedLookupSource by remember { mutableStateOf("") }
    var showActionChoiceDialog by remember { mutableStateOf(false) }
    var showPriceContributionDialog by remember { mutableStateOf(false) }
    var showSuggestionDialog by remember { mutableStateOf(false) }

    // OpenStreetMap stores
    var nearbyOsmStores by remember { mutableStateOf<List<uk.org.ndovu.valuedash.data.remote.NearbyStore>>(emptyList()) }
    var isLoadingOsmStores by remember { mutableStateOf(false) }

    val barcodeResolver = remember { uk.org.ndovu.valuedash.data.remote.BarcodeLookupResolver() }
    val osmStoreLocator = remember { uk.org.ndovu.valuedash.data.remote.OsmStoreLocator() }
    val combinedPriceRepo = remember { uk.org.ndovu.valuedash.data.remote.CombinedPriceRepository(groceryApi) }

    // Initial setup: ensure alias, seed DB, and fetch aggregated prices
    LaunchedEffect(Unit) {
        userPrefsRepo.ensureAliasInitialized()

        withContext(Dispatchers.IO) {
            val count = database.nutritionDao().getCount()
            if (count == 0) {
                AppDatabase.seedNutritionalDatabase(database.nutritionDao())
            }
            val nutritionList = database.nutritionDao().searchByNameOrCategory("")
            nutritionalMap = nutritionList.associateBy { it.barcode }

            // Fetch live prices across Ndovu, Open Price Engine, and Open Food Facts
            runCatching {
                cachedPrices = combinedPriceRepo.fetchAggregatedPrices(activeBasketItems.toList())
            }
        }
    }

    // No adverts: ValueDash shows no banner and loads no advertising code.
    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = "welcome"
            ) {
                composable("welcome") {
                    WelcomeScreen(
                        currentTheme = currentTheme,
                        currentLanguage = userSettings?.appLanguage ?: uk.org.ndovu.valuedash.ui.util.AppLanguage.EN,
                        onCycleTheme = {
                            val next = when (currentTheme) {
                                ThemeMode.LIGHT -> ThemeMode.DARK
                                ThemeMode.DARK -> ThemeMode.HIGH_CONTRAST
                                ThemeMode.HIGH_CONTRAST -> ThemeMode.GROCERY_LIST
                                ThemeMode.GROCERY_LIST -> ThemeMode.LIGHT
                            }
                            scope.launch { userPrefsRepo.setThemeMode(next) }
                        },
                        onSelectLanguage = { lang ->
                            scope.launch { userPrefsRepo.setLanguage(lang) }
                        },
                        onGetStarted = {
                            navController.navigate("location")
                        }
                    )
                }

                composable("location") {
                    LocationPromptScreen(
                        currentLanguage = userSettings?.appLanguage ?: uk.org.ndovu.valuedash.ui.util.AppLanguage.EN,
                        onLocationResolved = { lat, lon, city ->
                            viewModel.userLat = lat
                            viewModel.userLon = lon
                            viewModel.currentCityName = city
                            navController.navigate("omni_search")
                        }
                    )
                }

                composable("omni_search") {
                    val savedLists by userPrefsRepo.savedShoppingListsFlow.collectAsState(initial = emptyList())

                    OmniSearchScreen(
                        currentCity = viewModel.currentCityName,
                        currentLanguage = userSettings?.appLanguage ?: uk.org.ndovu.valuedash.ui.util.AppLanguage.EN,
                        selectedItems = activeBasketItems,
                        savedLists = savedLists,
                        onLaunchBarcodeScanner = {
                            showScanner = true
                        },
                        onLaunchShopSession = {
                            navController.navigate("shop_session")
                        },
                        onOpenLeaderboard = {
                            navController.navigate("leaderboard")
                        },
                        onOpenSuggestions = {
                            showSuggestionDialog = true
                        },
                        onShareApp = {
                            val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(android.content.Intent.EXTRA_SUBJECT, "ValueDash - Grocery Price Tracker")
                                putExtra(android.content.Intent.EXTRA_TEXT, "Compare supermarket prices, calculate travel fuel, and save on groceries with ValueDash! Download on Google Play: https://play.google.com/store/apps/details?id=uk.org.ndovu.valuedash")
                            }
                            currentContext.startActivity(android.content.Intent.createChooser(shareIntent, "Share ValueDash App"))
                        },
                        onSaveCurrentList = { name, items ->
                            scope.launch {
                                userPrefsRepo.saveShoppingList(name, items)
                                onShowToast("Saved list \"$name\" for future searches!")
                            }
                        },
                        onLoadSavedList = { items ->
                            activeBasketItems.clear()
                            activeBasketItems.addAll(uk.org.ndovu.valuedash.ui.util.Basket.dedupe(items))
                            scope.launch {
                                userPrefsRepo.saveBasketItems(items)
                                onShowToast("Loaded ${items.size} items from saved list")
                            }
                        },
                        onDeleteSavedList = { entry ->
                            scope.launch {
                                userPrefsRepo.deleteSavedShoppingList(entry)
                            }
                        },
                        onBasketItemsChanged = { updatedItems ->
                            scope.launch {
                                userPrefsRepo.saveBasketItems(updatedItems)
                            }
                        },
                        onExecuteRadarSearch = { items, radiusKm, fuelConsumption ->
                            viewModel.activeSearchQueries.clear()
                            viewModel.activeSearchQueries.addAll(items)
                            activeRadiusKm = radiusKm
                            activeFuelEconomy = fuelConsumption
                            navController.navigate("radar")
                        }
                    )
                }

                composable("radar") {
                    RadarScreen(
                        radiusKm = activeRadiusKm,
                        onScanComplete = {
                            // Re-query aggregated prices across Ndovu, Open Price Engine & Open Food Facts Prices
                            scope.launch {
                                withContext(Dispatchers.IO) {
                                    runCatching {
                                        cachedPrices = combinedPriceRepo.fetchAggregatedPrices(
                                            searchQueries = activeSearchQueries.toList(),
                                            userLat = viewModel.userLat,
                                            userLon = viewModel.userLon,
                                            radiusKm = activeRadiusKm
                                        )
                                        
                                        val queriesToFetchFromOff = mutableListOf<String>()
                                        val lowercaseQueries = activeSearchQueries.map { it.lowercase(Locale.ROOT) }
                                        
                                        for (q in lowercaseQueries) {
                                            // Check if we already have it mapped via barcode or direct name
                                            val foundLocally = nutritionalMap.values.any { it.name.lowercase(Locale.ROOT).contains(q) } || nutritionalMap.containsKey(q)
                                            if (!foundLocally) {
                                                queriesToFetchFromOff.add(q)
                                            }
                                        }

                                        if (queriesToFetchFromOff.isNotEmpty()) {
                                            val dynamicNutrition = combinedPriceRepo.fetchNutritionalDataFromOff(queriesToFetchFromOff)
                                            if (dynamicNutrition.isNotEmpty()) {
                                                nutritionalMap = nutritionalMap + dynamicNutrition
                                            }
                                        }
                                    }
                                }

                                calculatedRoutes = OptimizationEngine.computeOptimizedRoutes(
                                    searchQueries = activeSearchQueries,
                                    availablePrices = cachedPrices,
                                    nutritionalDb = nutritionalMap,
                                    userLat = viewModel.userLat,
                                    userLon = viewModel.userLon,
                                    maxRadiusKm = activeRadiusKm,
                                    fuelConsumptionL100km = activeFuelEconomy,
                                    fuelPricePerLiter = userSettings?.fuelPricePerLiter?.toDouble() ?: 1.85
                                )
                                navController.navigate("results") {
                                    popUpTo("omni_search")
                                }
                            }
                        }
                    )
                }

                composable("product/{barcode}") { entry ->
                    val code = entry.arguments?.getString("barcode").orEmpty()
                    uk.org.ndovu.valuedash.ui.screens.ProductScreen(
                        barcode = code,
                        userLat = viewModel.userLat,
                        userLon = viewModel.userLon,
                        userAlias = userSettings?.alias ?: "User_ANON",
                        currentLanguage = userSettings?.appLanguage ?: uk.org.ndovu.valuedash.ui.util.AppLanguage.EN,
                        onBack = { navController.popBackStack() },
                        onShowToast = onShowToast
                    )
                }

                composable("shop_session") {
                    uk.org.ndovu.valuedash.ui.screens.ShopSessionScreen(
                        userLat = viewModel.userLat,
                        userLon = viewModel.userLon,
                        userAlias = userSettings?.alias ?: "User_ANON",
                        teamCode = teamCode,
                        currentLanguage = userSettings?.appLanguage ?: uk.org.ndovu.valuedash.ui.util.AppLanguage.EN,
                        onSetTeamCode = { c -> scope.launch { userPrefsRepo.setTeamCode(c) } },
                        onOpenLeaderboard = { navController.navigate("leaderboard") },
                        onBack = { navController.popBackStack() },
                        onShowToast = onShowToast
                    )
                }

                composable("leaderboard") {
                    uk.org.ndovu.valuedash.ui.screens.LeaderboardScreen(
                        userAlias = userSettings?.alias ?: "User_ANON",
                        teamCode = teamCode,
                        currentLanguage = userSettings?.appLanguage ?: uk.org.ndovu.valuedash.ui.util.AppLanguage.EN,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable("results") {
                    ResultsRoutingScreen(
                        routes = calculatedRoutes,
                        currentLanguage = userSettings?.appLanguage ?: uk.org.ndovu.valuedash.ui.util.AppLanguage.EN,
                        onBackToSearch = {
                            navController.popBackStack()
                        },
                        onAddMissingItem = { missingName ->
                            detectedProductName = missingName
                            scannedBarcodeForSubmission = "MANUAL-${System.currentTimeMillis()}"
                            showPriceContributionDialog = true
                            scope.launch {
                                isLoadingOsmStores = true
                                nearbyOsmStores = osmStoreLocator.findNearbyStores(viewModel.userLat, viewModel.userLon)
                                isLoadingOsmStores = false
                            }
                        },
                        searchedItems = activeSearchQueries.toList(),
                        radiusKm = activeRadiusKm,
                        cityName = viewModel.currentCityName,
                        userLat = viewModel.userLat,
                        userLon = viewModel.userLon,
                        onSearchWider = { km ->
                            activeRadiusKm = km
                            navController.navigate("radar") { popUpTo("omni_search") }
                        },
                        onAddPrices = { navController.navigate("shop_session") },
                        onTipDeveloper = { tipAmount ->
                            scope.launch {
                                userPrefsRepo.addSavings(tipAmount.toFloat())
                                onShowToast("Thank you for supporting ValueDash!")
                            }
                        }
                    )
                }
            }

            // ML Kit Barcode Scanner Overlay
            if (showScanner) {
                BarcodeScannerOverlay(
                    onDismiss = { showScanner = false },
                    onBarcodeScanned = { barcode ->
                        showScanner = false
                        scannedBarcodeForSubmission = barcode
                        scope.launch {
                            // 3-Stage Resolver (Open Food Facts -> UPCitemdb -> Community History)
                            val resolved = barcodeResolver.resolveBarcode(
                                barcode = barcode,
                                cachedRegionalPrices = cachedPrices,
                                database = database
                            )
                            detectedProductName = resolved?.name ?: ""
                            detectedProductBrand = resolved?.brand ?: ""
                            detectedLookupSource = resolved?.source ?: ""

                            // Present user choice: Search best price vs. Log local store price
                            showActionChoiceDialog = true
                        }
                    }
                )
            }

            // Choice Dialog: (1) Add to Basket List OR (2) Log Local Store Price
            if (showActionChoiceDialog && scannedBarcodeForSubmission != null) {
                uk.org.ndovu.valuedash.ui.scanner.BarcodeActionDialog(
                    barcode = scannedBarcodeForSubmission!!,
                    detectedName = detectedProductName,
                    onDismiss = {
                        showActionChoiceDialog = false
                        scannedBarcodeForSubmission = null
                    },
                    onViewPrices = {
                        val code = scannedBarcodeForSubmission
                        showActionChoiceDialog = false
                        scannedBarcodeForSubmission = null
                        if (code != null) navController.navigate("product/$code")
                    },
                    onAddProductToBasket = { query ->
                        showActionChoiceDialog = false
                        scannedBarcodeForSubmission = null
                        if (!uk.org.ndovu.valuedash.ui.util.Basket.contains(activeBasketItems, query)) {
                            activeBasketItems.add(query)
                        }
                        onShowToast("Added '$query' to your shopping basket!")
                    },
                    onAddPriceContribution = {
                        showActionChoiceDialog = false
                        showPriceContributionDialog = true

                        // Fetch local supermarkets & convenience stores from OpenStreetMap around current GPS
                        scope.launch {
                            isLoadingOsmStores = true
                            nearbyOsmStores = osmStoreLocator.findNearbyStores(viewModel.userLat, viewModel.userLon)
                            isLoadingOsmStores = false
                        }
                    }
                )
            }

            // Price Contribution Dialog with OpenStreetMap store selector & Currency Picker
            if (showPriceContributionDialog && scannedBarcodeForSubmission != null) {
                val initialCurrency = uk.org.ndovu.valuedash.data.remote.resolveCurrencyFromCoordinates(
                    viewModel.userLat,
                    viewModel.userLon,
                    viewModel.currentCityName
                )

                PriceContributionDialog(
                    scannedBarcode = scannedBarcodeForSubmission!!,
                    initialName = detectedProductName,
                    initialBrand = detectedProductBrand,
                    detectedSource = detectedLookupSource,
                    defaultCurrency = initialCurrency,
                    nearbyStores = nearbyOsmStores,
                    isLoadingStores = isLoadingOsmStores,
                    onDismiss = {
                        showPriceContributionDialog = false
                        scannedBarcodeForSubmission = null
                    },
                    onSubmit = { bCode, name, brand, store, storeLat, storeLng, price, currency ->
                        showPriceContributionDialog = false
                        scannedBarcodeForSubmission = null
                        scope.launch {
                            val allowed = userPrefsRepo.recordContributionEdit()
                            if (allowed) {
                                val currentAlias = userSettings?.alias ?: "User_ANON"

                                val formattedName = if (brand.isNotBlank() && !name.startsWith(brand, ignoreCase = true)) {
                                    "$brand - $name"
                                } else {
                                    name
                                }

                                val finalLat = if (storeLat != 0.0) storeLat else viewModel.userLat
                                val finalLng = if (storeLng != 0.0) storeLng else viewModel.userLon

                                withContext(Dispatchers.IO) {
                                    runCatching {
                                        groceryApi.savePriceForm(
                                            barcode = bCode,
                                            name = formattedName,
                                            price = String.format(Locale.US, "%.2f", price),
                                            storeName = store,
                                            storeLat = finalLat.toString(),
                                            storeLng = finalLng.toString(),
                                            username = currentAlias,
                                            currency = currency
                                        )
                                    }
                                }

                                // Update local cache immediately
                                val newEntry = GroceryItemPrice(
                                    id = System.currentTimeMillis().toString(),
                                    barcode = bCode,
                                    name = formattedName,
                                    priceStr = String.format(Locale.US, "%.2f", price),
                                    rawStoreName = store,
                                    storeLatStr = finalLat.toString(),
                                    storeLngStr = finalLng.toString(),
                                    country = viewModel.currentCityName,
                                    currency = currency,
                                    username = currentAlias,
                                    recordedAt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
                                )
                                cachedPrices = cachedPrices + newEntry
                                onShowToast("Price added to ndovu.org.uk ledger ($currency) as $currentAlias!")

                                // Look up real nutrition values on Open Food Facts (no estimates) and share them with ndovu.org.uk
                                scope.launch {
                                    val nutItem = uk.org.ndovu.valuedash.data.remote.BarcodeNutritionResolver.resolveAndSaveNutrition(
                                        barcode = bCode,
                                        productName = formattedName,
                                        brand = brand,
                                        groceryApi = groceryApi,
                                        database = database
                                    )
                                    if (nutItem != null) {
                                        nutritionalMap = nutritionalMap + (bCode to nutItem)
                                        onShowToast("Nutrition added from Open Food Facts")
                                    }
                                }
                            } else {
                                onShowToast("Daily limit of 50 edits reached for today.")
                            }
                        }
                    }
                )
            }

            // App Suggestion & Diagnostic Email Dialog
            if (showSuggestionDialog) {
                uk.org.ndovu.valuedash.ui.dialogs.SuggestionDialog(
                    userAlias = userSettings?.alias ?: "User_ANON",
                    currentCity = viewModel.currentCityName,
                    currentLanguage = userSettings?.appLanguage ?: uk.org.ndovu.valuedash.ui.util.AppLanguage.EN,
                    onDismiss = { showSuggestionDialog = false }
                )
            }
        }
    }
}
