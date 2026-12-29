package uk.org.ndovu.valuedash.ui.scanner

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
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import uk.org.ndovu.valuedash.data.remote.NearbyStore
import uk.org.ndovu.valuedash.data.remote.getCurrencySymbol
import java.util.Locale
import java.util.concurrent.Executors

@SuppressLint("UnsafeOptInUsageError")
@Composable
fun BarcodeScannerOverlay(
    onDismiss: () -> Unit,
    onBarcodeScanned: (barcode: String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasScanned by remember { mutableStateOf(false) }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            if (hasCameraPermission) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        val previewView = PreviewView(ctx).apply {
                            scaleType = PreviewView.ScaleType.FILL_CENTER
                            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                        }
                        val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                        val cameraExecutor = Executors.newSingleThreadExecutor()
                        val scanner = BarcodeScanning.getClient()

                        cameraProviderFuture.addListener({
                            val cameraProvider = cameraProviderFuture.get()
                            val preview = Preview.Builder().build().also {
                                it.setSurfaceProvider(previewView.surfaceProvider)
                            }

                            val imageAnalysis = ImageAnalysis.Builder()
                                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                .build()

                            imageAnalysis.setAnalyzer(cameraExecutor) { imageProxy ->
                                val mediaImage = imageProxy.image
                                if (mediaImage != null && !hasScanned) {
                                    val image = InputImage.fromMediaImage(
                                        mediaImage,
                                        imageProxy.imageInfo.rotationDegrees
                                    )
                                    scanner.process(image)
                                        .addOnSuccessListener { barcodes ->
                                            for (barcode in barcodes) {
                                                val rawValue = barcode.rawValue
                                                if (!rawValue.isNullOrBlank() && !hasScanned) {
                                                    hasScanned = true
                                                    onBarcodeScanned(rawValue)
                                                    break
                                                }
                                            }
                                        }
                                        .addOnFailureListener {
                                            // Silently handle scan frame error
                                        }
                                        .addOnCompleteListener {
                                            imageProxy.close()
                                        }
                                } else {
                                    imageProxy.close()
                                }
                            }

                            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                            try {
                                cameraProvider.unbindAll()
                                cameraProvider.bindToLifecycle(
                                    lifecycleOwner,
                                    cameraSelector,
                                    preview,
                                    imageAnalysis
                                )
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }, ContextCompat.getMainExecutor(ctx))

                        previewView
                    },
                    onRelease = {
                        runCatching {
                            ProcessCameraProvider.getInstance(context).get().unbindAll()
                        }
                    }
                )

                // --- Animated Moving Laser Scanner Line & Reticle Box Overlay ---
                val infiniteTransition = rememberInfiniteTransition(label = "scanner_laser")
                val laserProgress by infiniteTransition.animateFloat(
                    initialValue = 0.05f,
                    targetValue = 0.95f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 1600, easing = LinearEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "laser_pos"
                )

                Box(
                    modifier = Modifier
                        .size(280.dp)
                        .align(Alignment.Center)
                        .border(2.5.dp, Color(0xFF00FF88), RoundedCornerShape(16.dp))
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val laserY = size.height * laserProgress
                        drawLine(
                            color = Color(0xFF00FF88),
                            start = androidx.compose.ui.geometry.Offset(12f, laserY),
                            end = androidx.compose.ui.geometry.Offset(size.width - 12f, laserY),
                            strokeWidth = 5f
                        )
                    }
                }

                Text(
                    text = "Align barcode within target frame",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(top = 340.dp)
                        .background(Color.Black.copy(alpha = 0.65f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Camera Permission Required",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                        Text("Grant Camera Permission")
                    }
                }
            }

            // Top Close Button
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .padding(24.dp)
                    .align(Alignment.TopEnd)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close Camera",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}

@Composable
fun BarcodeActionDialog(
    barcode: String,
    detectedName: String,
    onDismiss: () -> Unit,
    onAddProductToBasket: (String) -> Unit,
    onAddPriceContribution: () -> Unit,
    onViewPrices: (() -> Unit)? = null
) {
    val queryName = detectedName.ifBlank { barcode }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Barcode Scanned!") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (detectedName.isNotBlank()) "Found product: $detectedName" else "Barcode: $barcode",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "What would you like to do?",
                    style = MaterialTheme.typography.bodySmall
                )
                if (onViewPrices != null) {
                    androidx.compose.material3.TextButton(onClick = onViewPrices) {
                        Text("See prices, nutrition and healthier options")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onAddProductToBasket(queryName) }
            ) {
                Text("Add to Shopping Basket")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onAddPriceContribution
            ) {
                Text("Log Aisle Price")
            }
        }
    )
}

@Composable
fun PriceContributionDialog(
    scannedBarcode: String,
    initialName: String = "",
    initialBrand: String = "",
    detectedSource: String = "",
    defaultCurrency: String = "EUR",
    nearbyStores: List<NearbyStore> = emptyList(),
    isLoadingStores: Boolean = false,
    onDismiss: () -> Unit,
    onSubmit: (barcode: String, name: String, brand: String, store: String, storeLat: Double, storeLng: Double, price: Double, currency: String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var brand by remember { mutableStateOf(initialBrand) }
    var selectedStore by remember { mutableStateOf<NearbyStore?>(nearbyStores.firstOrNull()) }
    var manualStoreName by remember { mutableStateOf("") }
    var priceStr by remember { mutableStateOf("") }
    var selectedCurrency by remember { mutableStateOf(defaultCurrency) }

    val availableCurrencies = listOf("EUR", "GBP", "USD", "CHF", "CAD", "AUD", "SEK", "NOK", "DKK", "PLN", "CZK", "HUF", "RON", "TRY", "ZAR", "QAR", "AED", "INR", "JPY")

    // If nearbyStores load asynchronously, default to the closest one
    LaunchedEffect(nearbyStores) {
        if (selectedStore == null && nearbyStores.isNotEmpty()) {
            selectedStore = nearbyStores.first()
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Log Aisle Price",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Barcode: $scannedBarcode",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                if (detectedSource.isNotBlank()) {
                    Text(
                        text = "Auto-detected via $detectedSource",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Product Name") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = brand,
                    onValueChange = { brand = it },
                    label = { Text("Brand (Optional)") },
                    modifier = Modifier.fillMaxWidth()
                )

                // --- OpenStreetMap Local Supermarkets & Convenience Stores Picker ---
                Text(
                    text = "Select Local Store (from OpenStreetMap):",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (isLoadingStores) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp))
                        Text("Finding nearby supermarkets...", style = MaterialTheme.typography.bodySmall)
                    }
                } else if (nearbyStores.isNotEmpty()) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(nearbyStores) { store ->
                            val isSelected = selectedStore?.name == store.name
                            SuggestionChip(
                                onClick = { selectedStore = store },
                                label = {
                                    Text("${store.name} (${String.format(Locale.US, "%.1f", store.distanceKm)}km)")
                                },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                },
                                colors = SuggestionChipDefaults.suggestionChipColors(
                                    containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                    labelColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    iconContentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.primary
                                )
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = if (selectedStore != null) selectedStore!!.name else manualStoreName,
                    onValueChange = {
                        manualStoreName = it
                        selectedStore = null // User is manually typing
                    },
                    label = { Text("Store Name") },
                    trailingIcon = {
                        if (selectedStore != null) {
                            Text(
                                text = "OSM Verified",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(end = 8.dp)
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                // --- Currency Selector Chips ---
                Text(
                    text = "Currency: ${getCurrencySymbol(selectedCurrency)} ($selectedCurrency)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(availableCurrencies) { curr ->
                        val isSelected = selectedCurrency == curr
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedCurrency = curr },
                            label = { Text("$curr (${getCurrencySymbol(curr).trim()})", fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = priceStr,
                    onValueChange = { priceStr = it },
                    label = { Text("Price (${getCurrencySymbol(selectedCurrency).trim()})") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(onClick = onDismiss, modifier = Modifier.padding(end = 8.dp)) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            val priceVal = priceStr.toDoubleOrNull() ?: 0.0
                            val finalStoreName = selectedStore?.name ?: manualStoreName
                            val finalLat = selectedStore?.latitude ?: 0.0
                            val finalLng = selectedStore?.longitude ?: 0.0

                            if (name.isNotBlank() && priceVal > 0.0 && finalStoreName.isNotBlank()) {
                                onSubmit(scannedBarcode, name, brand, finalStoreName, finalLat, finalLng, priceVal, selectedCurrency)
                            }
                        }
                    ) {
                        Text("Submit Price")
                    }
                }
            }
        }
    }
}
