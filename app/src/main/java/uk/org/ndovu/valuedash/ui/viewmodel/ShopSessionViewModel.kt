package uk.org.ndovu.valuedash.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import uk.org.ndovu.valuedash.data.remote.NearbyStore
import uk.org.ndovu.valuedash.data.remote.PriceDto
import uk.org.ndovu.valuedash.data.remote.WantedProductDto
import uk.org.ndovu.valuedash.ui.screens.SessionItem

/**
 * Everything on the "Add prices in a shop" screen. Kept in a ViewModel so that turning the phone
 * (or opening the leaderboard and coming back) keeps the chosen shop, the scanned product and the
 * prices waiting to be sent. Leaving the screen with Back starts a fresh visit next time.
 */
class ShopSessionViewModel : ViewModel() {
    var started by mutableStateOf(false)

    var shopName by mutableStateOf("")
    var shopLat by mutableStateOf<Double?>(null)
    var shopLng by mutableStateOf<Double?>(null)
    var shopId by mutableStateOf<Int?>(null)
    var typedShop by mutableStateOf("")
    var nearby by mutableStateOf<List<NearbyStore>>(emptyList())
    var findingShops by mutableStateOf(false)

    var currentBarcode by mutableStateOf<String?>(null)
    var currentName by mutableStateOf("")
    var hereText by mutableStateOf("")
    var herePrice by mutableStateOf<PriceDto?>(null)
    var priceInput by mutableStateOf("")
    var promo by mutableStateOf(false)
    var manualBarcode by mutableStateOf("")
    var readLabelRequested by mutableStateOf(false)
    var status by mutableStateOf("")
    var sending by mutableStateOf(false)
    var teamInput by mutableStateOf("")
    val items = mutableStateListOf<SessionItem>()
    var wanted by mutableStateOf<List<WantedProductDto>>(emptyList())
}
