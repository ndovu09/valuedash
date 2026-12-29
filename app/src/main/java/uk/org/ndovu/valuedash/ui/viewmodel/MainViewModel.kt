package uk.org.ndovu.valuedash.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import uk.org.ndovu.valuedash.data.remote.GroceryItemPrice
import uk.org.ndovu.valuedash.engine.RouteOption

class MainViewModel : ViewModel() {
    var userLat by mutableDoubleStateOf(50.8503)
    var userLon by mutableDoubleStateOf(4.3517)
    var currentCityName by mutableStateOf("Brussels")

    // Maintain state across orientation changes
    var cachedPrices by mutableStateOf<List<GroceryItemPrice>>(emptyList())
    var calculatedRoutes by mutableStateOf<List<RouteOption>>(emptyList())

    var activeSearchQueries = mutableStateListOf<String>()
    var activeRadiusKm by mutableDoubleStateOf(10.0)
    var activeFuelEconomy by mutableDoubleStateOf(7.5)
}
