package uk.org.ndovu.valuedash.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import uk.org.ndovu.valuedash.data.remote.AlternativeDto
import uk.org.ndovu.valuedash.data.remote.LabelNutrition
import uk.org.ndovu.valuedash.data.remote.NutritionLabelParser
import uk.org.ndovu.valuedash.data.remote.PriceDto
import uk.org.ndovu.valuedash.data.remote.ProductDto
import uk.org.ndovu.valuedash.data.remote.ProductPricesDto
import uk.org.ndovu.valuedash.data.remote.ValueDashApi
import uk.org.ndovu.valuedash.ui.util.AppLanguage
import uk.org.ndovu.valuedash.ui.util.S2

/** Shared formatting for a price row: "€0.99 · €0.99 / litre". */
fun unitPriceText(p: PriceDto, lang: AppLanguage): String {
    val u = p.unitPrice ?: return ""
    val per = when (u.per) { "kg" -> S2.t("per_kg", lang); "l" -> S2.t("per_l", lang); else -> S2.t("per_item", lang) }
    return S2.money(u.value, p.currency) + " " + per
}

fun freshnessColor(p: PriceDto): Color = when (p.freshness) {
    "recent" -> Color(0xFF1D5E2C)
    "older" -> Color(0xFF8A5A00)
    "stale" -> Color(0xFFA4161A)
    else -> Color.Gray
}

/**
 * One product: cheapest price near you, every shop's newest price with its age, "still this price" and report buttons,
 * the full EU nutrition label (or a way to add it from a photo of the label), and healthier options.
 */
@Composable
fun ProductScreen(
    barcode: String,
    userLat: Double,
    userLon: Double,
    userAlias: String,
    currentLanguage: AppLanguage,
    onBack: () -> Unit,
    onShowToast: (String) -> Unit
) {
    val lang = currentLanguage
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val api = remember { ValueDashApi.create() }
    var product by remember { mutableStateOf<ProductDto?>(null) }
    var prices by remember { mutableStateOf<ProductPricesDto?>(null) }
    var alts by remember { mutableStateOf<List<AlternativeDto>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var reloadKey by remember { mutableStateOf(0) }
    val confirmed = remember { mutableStateMapOf<Int, Boolean>() }
    var reportFor by remember { mutableStateOf<PriceDto?>(null) }
    var labelValues by remember { mutableStateOf<LabelNutrition?>(null) }
    var readingLabel by remember { mutableStateOf(false) }

    LaunchedEffect(barcode, reloadKey) {
        loading = true
        withContext(Dispatchers.IO) {
            val lat = userLat.takeIf { it != 0.0 }
            val lng = userLon.takeIf { it != 0.0 }
            product = runCatching { api.product(ValueDashApi.productRoute(barcode), lang.code).body()?.data }.getOrNull()
            prices = runCatching { api.productPrices(ValueDashApi.pricesRoute(barcode), lat, lng, if (lat != null) 25.0 else null).body()?.data }.getOrNull()
            alts = runCatching { api.alternatives(ValueDashApi.alternativesRoute(barcode)).body()?.data }.getOrNull() ?: emptyList()
        }
        loading = false
    }

    // Nutrition label: photo -> on-device text recognition -> parsed values the user checks.
    val takeLabelPhoto = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp: Bitmap? ->
        if (bmp == null) return@rememberLauncherForActivityResult
        readingLabel = true
        scope.launch {
            val parsed = runCatching {
                val text = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS).process(InputImage.fromBitmap(bmp, 0)).await()
                NutritionLabelParser.parse(text.text)
            }.getOrNull()
            readingLabel = false
            if (parsed == null || parsed.found < 3) onShowToast(S2.t("label_none", lang)) else labelValues = parsed
        }
    }
    val cameraPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) takeLabelPhoto.launch(null)
    }
    fun photographLabel() {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        if (granted) takeLabelPhoto.launch(null) else cameraPermission.launch(Manifest.permission.CAMERA)
    }

    val name = product?.name?.takeIf { product?.found == true } ?: prices?.stores?.firstOrNull()?.productName ?: barcode

    LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            TextButton(onClick = onBack) { Text("← " + S2.t("back", lang)) }
            Text(name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            val meta = listOfNotNull(product?.brand, product?.quantity, barcode, product?.nutriscoreGrade?.let { "Nutri-Score " + it.uppercase() })
            Text(meta.joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        }
        if (loading) {
            item { Row(Modifier.fillMaxWidth().padding(24.dp), horizontalArrangement = Arrangement.Center) { CircularProgressIndicator() } }
        } else {
            item {
                val c = prices?.cheapest
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF8F1)), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        if (c == null) {
                            Text(S2.t("no_current", lang), fontWeight = FontWeight.Bold)
                        } else {
                            Text(S2.t(if (userLat != 0.0) "cheapest_near" else "cheapest_now", lang), style = MaterialTheme.typography.labelMedium)
                            Text("${S2.money(c.price, c.currency)} ${S2.t("at", lang)} ${c.store.name}", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1D5E2C))
                            val line = listOf(unitPriceText(c, lang), S2.age(c.ageDays, lang), c.distanceKm?.let { String.format(java.util.Locale.US, "%.1f km", it) } ?: "")
                                .filter { it.isNotBlank() }.joinToString(" · ")
                            Text(line, style = MaterialTheme.typography.bodySmall)
                            val protein = product?.nutrition?.protein
                            val unit = c.unitPrice
                            if (protein != null && protein >= 3.0 && unit != null && unit.per == "kg") {
                                Text("Protein: " + S2.money(unit.value * 10 / protein, c.currency) + " / 100 g protein", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
            item { Text(S2.t("shops", lang), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
            items(prices?.stores ?: emptyList(), key = { it.id }) { p ->
                Column(Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(p.store.name, fontWeight = FontWeight.SemiBold, color = if (p.freshness == "stale") Color.Gray else Color.Unspecified)
                            val sub = listOfNotNull(
                                S2.age(p.ageDays, lang).takeIf { it.isNotBlank() },
                                if (p.freshness == "stale") S2.t("stale", lang) else null,
                                if (p.confirmations > 0) S2.f("confirmed", lang, p.confirmations) else null,
                                p.distanceKm?.let { String.format(java.util.Locale.US, "%.1f km", it) }
                            ).joinToString(" · ")
                            Text(sub, style = MaterialTheme.typography.bodySmall, color = freshnessColor(p))
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(S2.money(p.price, p.currency), fontWeight = FontWeight.Bold)
                            Text(unitPriceText(p, lang), style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (confirmed[p.id] == true) {
                            Text(S2.t("thanks_confirm", lang), style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 12.dp))
                        } else if ((p.ageDays ?: 0) > 3) {
                            OutlinedButton(onClick = {
                                scope.launch {
                                    val ok = withContext(Dispatchers.IO) {
                                        runCatching { api.confirmPrice(ValueDashApi.confirmRoute(p.id), mapOf("username" to userAlias)).body()?.success == true }.getOrDefault(false)
                                    }
                                    if (ok) { confirmed[p.id] = true; reloadKey++ }
                                }
                            }) { Text(S2.f("still", lang, S2.money(p.price, p.currency))) }
                        }
                        TextButton(onClick = { reportFor = p }) { Text(S2.t("report", lang)) }
                    }
                    HorizontalDivider()
                }
            }
            item {
                Spacer(Modifier.height(6.dp))
                Text(S2.t("nutrition", lang), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                val n = product?.nutrition
                if (n == null || n.isEmpty) {
                    Text(S2.t("no_nutrition", lang))
                } else {
                    listOf("energy_kj" to n.energyKj, "energy_kcal" to n.energyKcal, "fat" to n.fat, "sat_fat" to n.saturatedFat, "carbs" to n.carbohydrates,
                        "sugars" to n.sugars, "fibre" to n.fibre, "protein" to n.protein, "salt" to n.salt).forEach { (k, v) ->
                        if (v != null) Row(Modifier.fillMaxWidth()) {
                            Text(S2.t(k, lang), Modifier.weight(1f))
                            Text(String.format(java.util.Locale.US, "%.1f", v) + if (k.startsWith("energy")) "" else " g")
                        }
                    }
                    product?.allergens?.takeIf { it.isNotEmpty() }?.let { Text("Allergens: " + it.joinToString(", "), style = MaterialTheme.typography.bodySmall) }
                }
                Spacer(Modifier.height(8.dp))
                if (n == null || n.isEmpty || n.salt == null || n.sugars == null) {
                    Button(onClick = { photographLabel() }, enabled = !readingLabel) {
                        if (readingLabel) CircularProgressIndicator(Modifier.width(18.dp).height(18.dp), strokeWidth = 2.dp) else Text(S2.t("photo_label", lang))
                    }
                }
            }
            if (alts.isNotEmpty()) {
                item { Text(S2.t("healthier", lang), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
                items(alts, key = { "alt" + it.barcode }) { a ->
                    val c = a.cheapest
                    Text("${a.name ?: a.barcode} · Nutri-Score ${a.nutriscoreGrade?.uppercase() ?: "?"}" +
                        (if (c != null) " · ${S2.money(c.price, c.currency)} ${S2.t("at", lang)} ${c.store.name}" else ""), style = MaterialTheme.typography.bodyMedium)
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }

    reportFor?.let { p ->
        AlertDialog(
            onDismissRequest = { reportFor = null },
            title = { Text(S2.t("report_title", lang)) },
            text = {
                Column {
                    listOf("wrong_price", "wrong_product", "wrong_shop", "other").forEach { r ->
                        TextButton(onClick = {
                            reportFor = null
                            scope.launch {
                                withContext(Dispatchers.IO) { runCatching { api.reportPrice(ValueDashApi.reportRoute(p.id), mapOf("reason" to r)) } }
                                onShowToast(S2.t("thanks_report", lang))
                            }
                        }) { Text(S2.t("rep_$r", lang)) }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { reportFor = null }) { Text(S2.t("cancel", lang)) } }
        )
    }

    labelValues?.let { start ->
        NutritionLabelDialog(
            barcode = barcode, productName = name, initial = start, userAlias = userAlias, lang = lang, api = api,
            onDone = { saved -> labelValues = null; if (saved) { onShowToast(S2.t("saved", lang)); reloadKey++ } }
        )
    }
}

/** Lets the user check and correct the values read from the label before they are saved. */
@Composable
fun NutritionLabelDialog(
    barcode: String,
    productName: String,
    initial: LabelNutrition,
    userAlias: String,
    lang: AppLanguage,
    api: ValueDashApi,
    onDone: (saved: Boolean) -> Unit
) {
    val scope = rememberCoroutineScope()
    fun fmt(v: Double?) = v?.let { if (it == Math.floor(it)) it.toLong().toString() else it.toString() } ?: ""
    val fields = remember {
        mutableStateMapOf(
            "energy_kj_100g" to fmt(initial.energyKj), "calories_100g" to fmt(initial.energyKcal), "fats_100g" to fmt(initial.fat),
            "saturated_fat_100g" to fmt(initial.saturatedFat), "carbohydrates_100g" to fmt(initial.carbohydrates), "sugars_100g" to fmt(initial.sugars),
            "fibre_100g" to fmt(initial.fibre), "protein_100g" to fmt(initial.protein), "salt_100g" to fmt(initial.salt)
        )
    }
    val labels = listOf("energy_kj_100g" to "energy_kj", "calories_100g" to "energy_kcal", "fats_100g" to "fat", "saturated_fat_100g" to "sat_fat",
        "carbohydrates_100g" to "carbs", "sugars_100g" to "sugars", "fibre_100g" to "fibre", "protein_100g" to "protein", "salt_100g" to "salt")
    var message by remember { mutableStateOf<String?>(null) }
    var needsConfirm by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }

    fun save(confirm: Boolean) {
        busy = true
        scope.launch {
            val body = mutableMapOf<String, Any?>("barcode" to barcode, "product_name" to productName, "username" to userAlias)
            fields.forEach { (k, v) -> v.replace(',', '.').trim().toDoubleOrNull()?.let { body[k] = it } }
            if (confirm) body["confirm_values"] = 1
            val res = withContext(Dispatchers.IO) { runCatching { api.postProduct(body = body).body() }.getOrNull() }
            busy = false
            when {
                res?.success == true -> onDone(true)
                res?.needsConfirm == true -> { message = res?.message; needsConfirm = true }
                else -> message = res?.message ?: "?"
            }
        }
    }

    AlertDialog(
        onDismissRequest = { onDone(false) },
        title = { Text(S2.t("check_label", lang)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(S2.t("check_label_help", lang), style = MaterialTheme.typography.bodySmall)
                labels.forEach { (k, l) ->
                    OutlinedTextField(
                        value = fields[k] ?: "", onValueChange = { fields[k] = it.take(8) },
                        label = { Text(S2.t(l, lang)) }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                message?.let { Text(it, color = Color(0xFFA4161A), style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = {
            Button(onClick = { save(needsConfirm) }, enabled = !busy) { Text(if (needsConfirm) S2.t("confirm_values", lang) else S2.t("save", lang)) }
        },
        dismissButton = { TextButton(onClick = { onDone(false) }) { Text(S2.t("cancel", lang)) } }
    )
}
