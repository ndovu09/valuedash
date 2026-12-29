package uk.org.ndovu.valuedash.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.material3.Surface
import androidx.compose.foundation.layout.navigationBarsPadding
import android.widget.Toast
import uk.org.ndovu.valuedash.ui.util.Basket
import uk.org.ndovu.valuedash.ui.util.S2
import uk.org.ndovu.valuedash.ui.util.S3
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OmniSearchScreen(
    currentCity: String,
    currentLanguage: uk.org.ndovu.valuedash.ui.util.AppLanguage = uk.org.ndovu.valuedash.ui.util.AppLanguage.EN,
    selectedItems: MutableList<String>,
    savedLists: List<String>,
    onLaunchBarcodeScanner: () -> Unit,
    onLaunchShopSession: () -> Unit = {},
    onOpenLeaderboard: () -> Unit = {},
    onOpenSuggestions: () -> Unit,
    onShareApp: () -> Unit,
    onSaveCurrentList: (name: String, items: List<String>) -> Unit,
    onLoadSavedList: (items: List<String>) -> Unit,
    onDeleteSavedList: (entry: String) -> Unit,
    onBasketItemsChanged: (List<String>) -> Unit,
    onExecuteRadarSearch: (items: List<String>, radiusKm: Double, fuelConsumption: Double) -> Unit
) {
    val context = LocalContext.current
    var searchInput by remember { mutableStateOf("") }
    var radiusKm by remember { mutableFloatStateOf(15f) }
    var fuelConsumption by remember { mutableFloatStateOf(7.5f) }
    var showSaveListDialog by remember { mutableStateOf(false) }
    var showPrivacy by remember { mutableStateOf(false) }
    var saveListNameInput by remember { mutableStateOf("") }

    val popularSuggestions = listOf("Greek Yogurt", "Beef Mince", "Rice", "Broccoli", "Tuna", "Pasta")

    // Adds the typed item unless it is already in the basket in any spelling of upper/lower case (PrimeTestLab M-02).
    val addTypedItem: () -> Unit = {
        val typed = searchInput.trim()
        if (typed.isNotBlank()) {
            if (Basket.contains(selectedItems, typed)) {
                Toast.makeText(context, S3.f("dup_item", currentLanguage, typed), Toast.LENGTH_SHORT).show()
            } else {
                selectedItems.add(typed)
                onBasketItemsChanged(selectedItems.toList())
            }
            searchInput = ""
        }
    }

    Scaffold(
        // A fixed bar instead of floating buttons, so nothing on the page is hidden behind them (PrimeTestLab M-04).
        bottomBar = {
            Surface(tonalElevation = 3.dp, shadowElevation = 6.dp) {
            Row(
                modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onLaunchShopSession,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Icon(imageVector = androidx.compose.material.icons.Icons.Default.Store, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(S2.t("shop_session", currentLanguage), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                FloatingActionButton(
                    onClick = onLaunchBarcodeScanner,
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = Color.Black
                ) {
                    Icon(
                        imageVector = Icons.Default.QrCodeScanner,
                        contentDescription = "Scan Barcode in Aisle"
                    )
                }
            }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Location Header & App Suggestion / Share Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${uk.org.ndovu.valuedash.ui.util.Strings.get("basket", currentLanguage)} (${selectedItems.size})",
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Location: $currentCity • Multi-barcode scan",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = onShareApp) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share ValueDash App",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    IconButton(onClick = onOpenLeaderboard) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = uk.org.ndovu.valuedash.ui.screens.LB.t("title", currentLanguage),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    IconButton(onClick = { showPrivacy = true }) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = uk.org.ndovu.valuedash.ui.dialogs.PrivacyText.t("link", currentLanguage),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    IconButton(onClick = onOpenSuggestions) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Suggest Feature / Improvement",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Saved Shopping Lists Section (Quick-Load)
            if (savedLists.isNotEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Bookmark, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                            Text(uk.org.ndovu.valuedash.ui.util.Strings.get("saved_lists_header", currentLanguage), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        }

                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            savedLists.forEach { entry ->
                                val parts = entry.split(":::")
                                val name = parts.getOrNull(0) ?: "Saved List"
                                val items = parts.getOrNull(1)?.split(",")?.map { it.trim() } ?: emptyList()

                                FilterChip(
                                    selected = false,
                                    onClick = { onLoadSavedList(items) },
                                    label = { Text("⚡ $name (${items.size})") },
                                    trailingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete list",
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clickable { onDeleteSavedList(entry) },
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Omni-Search Text Field with Barcode Scanning Button
            OutlinedTextField(
                value = searchInput,
                onValueChange = { searchInput = it },
                label = { Text(uk.org.ndovu.valuedash.ui.util.Strings.get("add_staple", currentLanguage)) },
                leadingIcon = {
                    IconButton(
                        onClick = onLaunchBarcodeScanner,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = "Scan Barcode To Add To Basket",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                trailingIcon = {
                    IconButton(onClick = addTypedItem) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add Item")
                    }
                },
                singleLine = true,
                // The keyboard's Done key adds the item too (PrimeTestLab S-01).
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { addTypedItem() }),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            // Shopping Items Header & Save List Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${uk.org.ndovu.valuedash.ui.util.Strings.get("basket", currentLanguage)} (${selectedItems.size}):",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )

                if (selectedItems.isNotEmpty()) {
                    OutlinedButton(
                        onClick = { showSaveListDialog = true },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(imageVector = Icons.Default.BookmarkBorder, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(uk.org.ndovu.valuedash.ui.util.Strings.get("save_list_btn", currentLanguage), fontSize = 12.sp)
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                for (item in selectedItems) {
                    FilterChip(
                        selected = true,
                        onClick = {
                            selectedItems.remove(item)
                            onBasketItemsChanged(selectedItems.toList())
                        },
                        label = { Text(item) },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Remove $item",
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White,
                            selectedTrailingIconColor = Color.White
                        )
                    )
                }
            }

            // Quick add suggestions
            if (popularSuggestions.any { !Basket.contains(selectedItems, it) }) {
                Text(
                    text = uk.org.ndovu.valuedash.ui.util.Strings.get("quick_add", currentLanguage),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    for (suggestion in popularSuggestions.filter { !Basket.contains(selectedItems, it) }) {
                        FilterChip(
                            selected = false,
                            onClick = {
                                selectedItems.add(suggestion)
                                onBasketItemsChanged(selectedItems.toList())
                            },
                            label = { Text("+ $suggestion") }
                        )
                    }
                }
            }

            // Tuning Sliders: Radius & Vehicle Fuel Rate
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${uk.org.ndovu.valuedash.ui.util.Strings.get("search_radius", currentLanguage)} ${radiusKm.toInt()} km",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Slider(
                        value = radiusKm,
                        onValueChange = { radiusKm = it },
                        valueRange = 2f..30f,
                        steps = 28
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "${uk.org.ndovu.valuedash.ui.util.Strings.get("fuel_economy", currentLanguage)} ${String.format(Locale.US, "%.1f", fuelConsumption)} L/100km",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Slider(
                        value = fuelConsumption,
                        onValueChange = { fuelConsumption = it },
                        valueRange = 4f..15f,
                        steps = 22
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Action CTA: Ping Local Radar
            Button(
                onClick = {
                    if (selectedItems.isNotEmpty()) {
                        onExecuteRadarSearch(selectedItems.toList(), radiusKm.toDouble(), fuelConsumption.toDouble())
                    }
                },
                enabled = selectedItems.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(imageVector = Icons.Default.Search, contentDescription = null)
                    Text(
                        text = uk.org.ndovu.valuedash.ui.util.Strings.get("ping_radar", currentLanguage),
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp)
                    )
                }
            }

            // Vendor & Developer API Portal Link
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .clickable {
                        val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://ndovu.org.uk/grocery/"))
                        context.startActivity(browserIntent)
                    },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = uk.org.ndovu.valuedash.ui.util.Strings.get("vendor_link", currentLanguage),
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.primary,
                    textDecoration = TextDecoration.Underline
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(imageVector = Icons.Default.OpenInNew, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }

    if (showPrivacy) {
        uk.org.ndovu.valuedash.ui.dialogs.PrivacyNotesDialog(lang = currentLanguage, onDismiss = { showPrivacy = false })
    }

    // Save List Dialog
    if (showSaveListDialog) {
        AlertDialog(
            onDismissRequest = { showSaveListDialog = false },
            title = { Text(S3.t("save_title", currentLanguage)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(S3.t("save_text", currentLanguage))
                    OutlinedTextField(
                        value = saveListNameInput,
                        onValueChange = { saveListNameInput = it.take(40) },
                        label = { Text(S3.t("save_label", currentLanguage)) },
                        placeholder = { Text(S3.f("save_default", currentLanguage, selectedItems.size)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val name = saveListNameInput.trim().replace(":::", " ").ifBlank { S3.f("save_default", currentLanguage, selectedItems.size) }
                        onSaveCurrentList(name, selectedItems.toList())
                        saveListNameInput = ""
                        showSaveListDialog = false
                    }
                ) {
                    Text(S3.t("save_btn", currentLanguage))
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveListDialog = false }) {
                    Text(S3.t("cancel", currentLanguage))
                }
            }
        )
    }
}
