package uk.org.ndovu.valuedash.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import uk.org.ndovu.valuedash.data.remote.BatchItem
import uk.org.ndovu.valuedash.data.remote.BatchRequest
import uk.org.ndovu.valuedash.data.remote.NearbyStore
import uk.org.ndovu.valuedash.data.remote.OsmStoreLocator
import uk.org.ndovu.valuedash.data.remote.PriceDto
import uk.org.ndovu.valuedash.data.remote.ShelfLabelParser
import uk.org.ndovu.valuedash.data.remote.ValueDashApi
import uk.org.ndovu.valuedash.data.remote.WantedProductDto
import uk.org.ndovu.valuedash.ui.util.AppLanguage
import uk.org.ndovu.valuedash.ui.util.S2
import java.util.concurrent.Executors
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import uk.org.ndovu.valuedash.ui.viewmodel.ShopSessionViewModel

/** A price waiting to be sent from this shop visit. */
data class SessionItem(
    val barcode: String,
    val name: String,
    val price: String,
    val promo: Boolean,
    val status: String = "new",          // new | sent | check | error
    val message: String = "",
    val confirmOutlier: Boolean = false
)

/**
 * Shop session: pick the shop once, then scan → type (or read) the price → next. Prices are sent together.
 * The camera keeps running; the same barcode is ignored for a few seconds so one product isn't added twice.
 */
@SuppressLint("UnsafeOptInUsageError")
@Composable
fun ShopSessionScreen(
    userLat: Double,
    userLon: Double,
    userAlias: String,
    teamCode: String,
    currentLanguage: AppLanguage,
    onSetTeamCode: (String) -> Unit,
    onOpenLeaderboard: () -> Unit = {},
    onBack: () -> Unit,
    onShowToast: (String) -> Unit
) {
    val lang = currentLanguage
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    // Lookups and sending keep running while the screen is rebuilt after a turn.
    val vm: ShopSessionViewModel = viewModel()
    val scope = vm.viewModelScope
    val api = remember { ValueDashApi.create() }
    val locator = remember { OsmStoreLocator() }

    // All of this lives in a ViewModel so turning the phone doesn't lose the shop or the prices (bug report 28 Dec 2026).
    LaunchedEffect(Unit) { if (!vm.started) { vm.teamInput = teamCode; vm.started = true } }
    var shopName by vm::shopName
    var shopLat by vm::shopLat
    var shopLng by vm::shopLng
    var shopId by vm::shopId
    var typedShop by vm::typedShop
    var nearby by vm::nearby
    var findingShops by vm::findingShops

    var currentBarcode by vm::currentBarcode
    var currentName by vm::currentName
    var hereText by vm::hereText
    var herePrice by vm::herePrice
    var priceInput by vm::priceInput
    var promo by vm::promo
    var manualBarcode by vm::manualBarcode
    var readLabelRequested by vm::readLabelRequested
    var status by vm::status
    var sending by vm::sending
    var teamInput by vm::teamInput
    val items = vm.items
    var wanted by vm::wanted

    var hasCamera by remember { mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { hasCamera = it }

    fun loadWanted() {
        scope.launch {
            val w = withContext(Dispatchers.IO) {
                runCatching { api.wanted(storeId = shopId, lat = shopLat, lng = shopLng).body() }.getOrNull()
            }
            wanted = w?.data?.products?.take(15) ?: emptyList()
            val sid = (w?.meta?.get("store_id") as? Number)?.toInt()
            if (sid != null && shopId == null) shopId = sid
        }
    }

    fun pick(code: String) {
        val clean = code.filter { it.isDigit() }
        if (clean.length !in 6..14) { status = S2.t("barcode", lang) + "?"; return }
        currentBarcode = clean; currentName = ""; hereText = ""; herePrice = null; priceInput = ""; promo = false
        scope.launch {
            val p = withContext(Dispatchers.IO) { runCatching { api.product(ValueDashApi.productRoute(clean), lang.code).body()?.data }.getOrNull() }
            val pr = withContext(Dispatchers.IO) { runCatching { api.productPrices(ValueDashApi.pricesRoute(clean), shopLat, shopLng, shopLat?.let { 15.0 }).body()?.data }.getOrNull() }
            if (currentBarcode != clean) return@launch
            currentName = listOfNotNull(p?.takeIf { it.found }?.name, p?.takeIf { it.found }?.quantity).joinToString(" ").ifBlank { pr?.stores?.firstOrNull()?.productName ?: "" }
            status = if (currentName.isBlank()) S2.t("new_product", lang) else ""
            val here = pr?.stores?.firstOrNull { (shopId != null && it.store.id == shopId) || it.store.name.equals(shopName, ignoreCase = true) }
            herePrice = here
            hereText = when {
                here != null -> S2.f("last_here", lang, S2.money(here.price, here.currency), S2.age(here.ageDays, lang))
                pr?.cheapest != null -> S2.f("elsewhere", lang, S2.money(pr.cheapest.price, pr.cheapest.currency), pr.cheapest.store.name)
                else -> ""
            }
        }
    }

    fun addCurrent() {
        val code = currentBarcode ?: return
        val price = priceInput.replace(',', '.').trim()
        val v = price.toDoubleOrNull()
        if (v == null || v <= 0.0 || v >= 10000.0) { status = S2.t("price", lang) + "?"; return }
        if (currentName.isBlank()) { status = S2.t("new_product", lang); return }
        items.removeAll { it.barcode == code && it.status != "sent" }
        items.add(SessionItem(code, currentName.trim(), String.format(java.util.Locale.US, "%.2f", v), promo))
        status = "✓ ${currentName.trim()} — ${S2.money(v)}"
        currentBarcode = null
    }

    fun sendAll() {
        val open = items.withIndex().filter { it.value.status == "new" || it.value.status == "error" }
        if (open.isEmpty() || shopName.isBlank()) return
        sending = true
        scope.launch {
            val body = BatchRequest(
                storeName = shopName, storeLat = shopLat, storeLng = shopLng, username = userAlias,
                teamCode = teamCode.ifBlank { null },
                items = open.map { BatchItem(it.value.barcode, it.value.name, it.value.price, if (it.value.promo) 1 else 0, if (it.value.confirmOutlier) 1 else 0) }
            )
            val res = withContext(Dispatchers.IO) { runCatching { api.postPriceBatch(body = body) }.getOrNull() }
            sending = false
            val data = res?.body()
            if (res == null || !res.isSuccessful || data == null) { status = S2.t("offline_kept", lang); return@launch }
            data.results.forEachIndexed { k, r ->
                val idx = open.getOrNull(k)?.index ?: return@forEachIndexed
                val cur = items[idx]
                items[idx] = when {
                    r.success -> cur.copy(status = "sent")
                    r.needsConfirm == true -> cur.copy(status = "check", message = S2.f("check_price", lang, S2.money(r.median ?: 0.0)))
                    else -> cur.copy(status = "error", message = r.message ?: "")
                }
                if (r.storeId != null && shopId == null) shopId = r.storeId
            }
            status = S2.f("sent_n", lang, data.saved)
            val impact = withContext(Dispatchers.IO) { runCatching { api.impact(username = userAlias).body()?.data }.getOrNull() }
            if (impact != null && impact.views7d > 0) status += " " + S2.f("impact", lang, impact.views7d)
            loadWanted()
        }
    }

    LaunchedEffect(shopName) { if (shopName.isNotBlank()) loadWanted() }

    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { TextButton(onClick = onBack) { Text("← " + S2.t("back", lang)) } }

        if (shopName.isBlank()) {
            item {
                Text(S2.t("which_shop", lang), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Button(onClick = {
                    findingShops = true
                    scope.launch {
                        nearby = withContext(Dispatchers.IO) { runCatching { locator.findNearbyStores(userLat, userLon) }.getOrDefault(emptyList()) }
                        findingShops = false
                    }
                }, enabled = !findingShops && userLat != 0.0) { Text(S2.t("find_shops", lang)) }
                if (findingShops) CircularProgressIndicator()
            }
            itemsIndexed(nearby.take(8)) { _, s ->
                OutlinedButton(onClick = { shopName = s.name; shopLat = s.latitude; shopLng = s.longitude; shopId = null }, modifier = Modifier.fillMaxWidth()) {
                    Text("${s.name} · ${String.format(java.util.Locale.US, "%.1f km", s.distanceKm)}")
                }
            }
            item {
                OutlinedTextField(value = typedShop, onValueChange = { typedShop = it.take(120) }, label = { Text(S2.t("type_shop", lang)) },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
                Button(onClick = { if (typedShop.isNotBlank()) { shopName = typedShop.trim(); shopLat = null; shopLng = null; shopId = null } }) { Text(S2.t("use", lang)) }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = teamInput, onValueChange = { teamInput = it.uppercase().take(12) }, label = { Text(S2.t("team", lang)) },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
                Text(S2.t("team_help", lang), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                TextButton(onClick = onOpenLeaderboard) { Text(LB.t("title", lang) + " →") }
                TextButton(onClick = {
                    scope.launch {
                        val t = if (teamInput.isBlank()) null else withContext(Dispatchers.IO) {
                            runCatching { api.team(ValueDashApi.teamRoute(teamInput)).body()?.data }.getOrNull()
                        }
                        if (teamInput.isBlank()) onSetTeamCode("")
                        else if (t != null) { onSetTeamCode(t.code); onShowToast(S2.f("team_ok", lang, t.name)) }
                        else onShowToast(S2.t("team_unknown", lang))
                    }
                }) { Text(S2.t("save", lang)) }
            }
        } else {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF8F1)), modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(S2.f("in_shop", lang, shopName), Modifier.weight(1f), fontWeight = FontWeight.Bold)
                        TextButton(onClick = { shopName = ""; shopId = null; wanted = emptyList() }) { Text(S2.t("change_shop", lang)) }
                    }
                }
            }
            item {
                if (!hasCamera) {
                    Button(onClick = { permission.launch(Manifest.permission.CAMERA) }) { Text(S2.t("scan_next", lang)) }
                } else {
                    var lastCode by remember { mutableStateOf("") }
                    var lastAt by remember { mutableStateOf(0L) }
                    val executor = remember { Executors.newSingleThreadExecutor() }
                    DisposableEffect(Unit) { onDispose { executor.shutdown() } }
                    AndroidView(
                        // Clip to its own box so the picture never spills over the fields below.
                        modifier = Modifier.fillMaxWidth().height(220.dp).clipToBounds(),
                        factory = { ctx ->
                            val previewView = PreviewView(ctx).apply {
                                scaleType = PreviewView.ScaleType.FILL_CENTER
                                // Inside a scrolling list the default SurfaceView keeps drawing at its old place and
                                // covers the rest of the screen; TextureView moves and clips with the list.
                                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                            }
                            val providerFuture = ProcessCameraProvider.getInstance(ctx)
                            val barcodes = BarcodeScanning.getClient()
                            val textReader = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
                            providerFuture.addListener({
                                val provider = providerFuture.get()
                                val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
                                val analysis = ImageAnalysis.Builder().setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST).build()
                                analysis.setAnalyzer(executor) { proxy ->
                                    val media = proxy.image
                                    if (media == null) { proxy.close(); return@setAnalyzer }
                                    val image = InputImage.fromMediaImage(media, proxy.imageInfo.rotationDegrees)
                                    if (readLabelRequested) {
                                        readLabelRequested = false
                                        textReader.process(image)
                                            .addOnSuccessListener { text ->
                                                val label = ShelfLabelParser.parse(text)
                                                if (label.price != null) {
                                                    priceInput = String.format(java.util.Locale.US, "%.2f", label.price)
                                                    if (label.isPromotional) promo = true
                                                    status = S2.t("label_read", lang)
                                                } else status = S2.t("label_failed", lang)
                                            }
                                            .addOnFailureListener { status = S2.t("label_failed", lang) }
                                            .addOnCompleteListener { proxy.close() }
                                        return@setAnalyzer
                                    }
                                    barcodes.process(image)
                                        .addOnSuccessListener { list ->
                                            val raw = list.firstOrNull { b -> !b.rawValue.isNullOrBlank() && b.rawValue!!.all { c -> c.isDigit() } }?.rawValue
                                            val now = System.currentTimeMillis()
                                            if (raw != null && (raw != lastCode || now - lastAt > 4000) && raw != currentBarcode) {
                                                lastCode = raw; lastAt = now
                                                pick(raw)
                                            }
                                        }
                                        .addOnCompleteListener { proxy.close() }
                                }
                                runCatching {
                                    provider.unbindAll()
                                    provider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, analysis)
                                }
                            }, ContextCompat.getMainExecutor(ctx))
                            previewView
                        },
                        onRelease = { runCatching { ProcessCameraProvider.getInstance(context).get().unbindAll() } }
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(value = manualBarcode, onValueChange = { manualBarcode = it.filter { c -> c.isDigit() }.take(14) },
                        label = { Text(S2.t("barcode", lang)) }, singleLine = true, modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    TextButton(onClick = { pick(manualBarcode); manualBarcode = "" }) { Text(S2.t("go", lang)) }
                }
                if (status.isNotBlank()) Text(status, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
            }
            if (currentBarcode != null) {
                item {
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedTextField(value = currentName, onValueChange = { currentName = it.take(200) }, label = { Text(S2.t("name", lang)) },
                                singleLine = true, modifier = Modifier.fillMaxWidth())
                            Text(currentBarcode ?: "", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            if (hereText.isNotBlank()) Text(hereText, style = MaterialTheme.typography.bodySmall)
                            herePrice?.let { hp ->
                                if ((hp.ageDays ?: 0) > 0) OutlinedButton(onClick = {
                                    scope.launch {
                                        val ok = withContext(Dispatchers.IO) { runCatching { api.confirmPrice(ValueDashApi.confirmRoute(hp.id), mapOf("username" to userAlias)).body()?.success == true }.getOrDefault(false) }
                                        if (ok) { status = S2.t("thanks_confirm", lang); currentBarcode = null }
                                    }
                                }) { Text(S2.f("still", lang, S2.money(hp.price, hp.currency))) }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(value = priceInput, onValueChange = { priceInput = it.take(8) }, label = { Text(S2.t("price", lang)) },
                                    singleLine = true, modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                                Button(onClick = { addCurrent() }, modifier = Modifier.padding(start = 8.dp)) { Text(S2.t("add", lang)) }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = promo, onCheckedChange = { promo = it })
                                Text(S2.t("offer", lang))
                            }
                            if (hasCamera) TextButton(onClick = { readLabelRequested = true }) { Text(S2.t("read_label", lang)) }
                        }
                    }
                }
            }
            if (items.isNotEmpty()) {
                item { Text(S2.t("to_send", lang), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
                itemsIndexed(items) { idx, entry ->
                    Column(Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(entry.name, Modifier.weight(1f))
                            Text(S2.money(entry.price.toDoubleOrNull() ?: 0.0), fontWeight = FontWeight.Bold)
                            if (entry.status == "sent") Text("  ✓", color = Color(0xFF1D5E2C))
                            else TextButton(onClick = { items.removeAt(idx) }) { Text("×") }
                        }
                        if (entry.message.isNotBlank()) Text(entry.message, style = MaterialTheme.typography.bodySmall, color = Color(0xFF8A5A00))
                        if (entry.status == "check") TextButton(onClick = { items[idx] = entry.copy(status = "new", confirmOutlier = true, message = ""); sendAll() }) { Text(S2.t("yes_right", lang)) }
                        HorizontalDivider()
                    }
                }
                item {
                    val n = items.count { it.status == "new" || it.status == "error" }
                    Button(onClick = { sendAll() }, enabled = n > 0 && !sending, modifier = Modifier.fillMaxWidth()) { Text(S2.f("send_n", lang, n)) }
                }
            }
            if (wanted.isNotEmpty()) {
                item { Text(S2.t("wanted", lang), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
                itemsIndexed(wanted) { _, w ->
                    val why = when (w.reason) {
                        "old_here" -> S2.t("want_old", lang)
                        "missing_here" -> S2.f("want_missing", lang, w.otherShops)
                        else -> S2.f("want_only", lang, w.onlyShop ?: "")
                    }
                    TextButton(onClick = { pick(w.barcode) }) { Text("${w.name} · $why") }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}
