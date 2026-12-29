package uk.org.ndovu.valuedash.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.launch
import uk.org.ndovu.valuedash.data.remote.LocationGeocoder
import uk.org.ndovu.valuedash.ui.util.AppLanguage
import uk.org.ndovu.valuedash.ui.util.Strings
import uk.org.ndovu.valuedash.ui.dialogs.PrivacyText
import uk.org.ndovu.valuedash.ui.util.S3
import uk.org.ndovu.valuedash.data.remote.GeocodeOutcome
import uk.org.ndovu.valuedash.data.remote.geocode
import java.util.Locale

data class PendingLocation(
    val lat: Double,
    val lon: Double,
    val cityName: String
)

@Composable
fun LocationPromptScreen(
    currentLanguage: AppLanguage = AppLanguage.EN,
    onLocationResolved: (latitude: Double, longitude: Double, cityName: String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var manualCity by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var pendingLocation by remember { mutableStateOf<PendingLocation?>(null) }
    var isGeocoding by remember { mutableStateOf(false) }
    var showProminentDisclosure by remember { mutableStateOf(false) }

    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    val geocoder = remember { LocationGeocoder() }

    val requestPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

        if (fineGranted || coarseGranted) {
            try {
                fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                    if (location != null) {
                        pendingLocation = PendingLocation(location.latitude, location.longitude, "GPS (${String.format(Locale.US, "%.4f", location.latitude)}, ${String.format(Locale.US, "%.4f", location.longitude)})")
                    } else {
                        errorMessage = S3.t("gps_none", currentLanguage)
                    }
                }.addOnFailureListener {
                    errorMessage = S3.t("gps_none", currentLanguage)
                }
            } catch (e: SecurityException) {
                errorMessage = "Security exception: ${e.message}"
            }
        } else {
            errorMessage = "Permission denied."
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 40.dp)
        ) {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = "Location Pin",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(72.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = Strings.get("set_location", currentLanguage),
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = Strings.get("location_desc", currentLanguage),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.75f)
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Option 1: Device GPS
            Button(
                onClick = {
                                        val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                    val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                    if (hasFine || hasCoarse) {
                        try {
                            fusedLocationClient.lastLocation.addOnSuccessListener { loc ->
                                if (loc != null) {
                                    pendingLocation = PendingLocation(loc.latitude, loc.longitude, "GPS (${String.format(Locale.US, "%.4f", loc.latitude)}, ${String.format(Locale.US, "%.4f", loc.longitude)})")
                                } else {
                                    errorMessage = S3.t("gps_none", currentLanguage)
                                }
                            }
                        } catch (e: SecurityException) {
                            errorMessage = e.localizedMessage
                        }
                    } else {
                        showProminentDisclosure = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(imageVector = Icons.Default.Navigation, contentDescription = null)
                    Text(Strings.get("gps_btn", currentLanguage))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = Strings.get("or_manual", currentLanguage),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    OutlinedTextField(
                        value = manualCity,
                        onValueChange = { manualCity = it; errorMessage = null },
                        label = { Text(Strings.get("manual_label", currentLanguage)) },
                        placeholder = { Text(Strings.get("manual_placeholder", currentLanguage)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = {
                            if (manualCity.isNotBlank()) {
                                isGeocoding = true
                                scope.launch {
                                    errorMessage = null
                                    // Only a place that OpenStreetMap actually knows is accepted (PrimeTestLab M-01).
                                    when (val outcome = geocoder.geocode(manualCity)) {
                                        is GeocodeOutcome.Found -> pendingLocation = PendingLocation(
                                            lat = outcome.result.latitude,
                                            lon = outcome.result.longitude,
                                            cityName = outcome.result.displayName.ifBlank { manualCity.trim() }
                                        )
                                        GeocodeOutcome.NotFound -> errorMessage = S3.f("loc_not_found", currentLanguage, manualCity.trim())
                                        GeocodeOutcome.Failed -> {
                                            // Offline: still allow a few well-known places, otherwise explain.
                                            val known = when {
                                                manualCity.contains("london", true) -> Pair(51.5074, -0.1278)
                                                manualCity.contains("paris", true) -> Pair(48.8566, 2.3522)
                                                manualCity.contains("luxembourg", true) || manualCity.contains("lëtzebuerg", true) -> Pair(49.6116, 6.1319)
                                                manualCity.contains("tallinn", true) -> Pair(59.4370, 24.7536)
                                                manualCity.contains("berlin", true) -> Pair(52.5200, 13.4050)
                                                else -> null
                                            }
                                            if (known != null) pendingLocation = PendingLocation(known.first, known.second, manualCity.trim())
                                            else errorMessage = S3.t("loc_offline", currentLanguage)
                                        }
                                    }
                                    isGeocoding = false
                                }
                            }
                        },
                        enabled = !isGeocoding && manualCity.isNotBlank(),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        if (isGeocoding) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp))
                                Text("Locating...")
                            }
                        } else {
                            Text(Strings.get("confirm_manual", currentLanguage))
                        }
                    }
                }
            }

            errorMessage?.let { msg ->
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = msg,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }

    // Confirmation Dialog
    pendingLocation?.let { loc ->
        AlertDialog(
            onDismissRequest = { pendingLocation = null },
            title = { Text(Strings.get("confirm_location", currentLanguage)) },
            text = {
                Text("${Strings.get("confirm_location_text", currentLanguage)}\n${loc.cityName}\n\nCoordinates: ${String.format(Locale.US, "%.4f", loc.lat)}, ${String.format(Locale.US, "%.4f", loc.lon)}")
            },
            confirmButton = {
                Button(
                    onClick = {
                        val confirmed = loc
                        pendingLocation = null
                        onLocationResolved(confirmed.lat, confirmed.lon, confirmed.cityName)
                    }
                ) {
                    Text(Strings.get("confirm_btn", currentLanguage))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingLocation = null }
                ) {
                    Text(Strings.get("change_btn", currentLanguage))
                }
            }
        )
    }

    // Prominent In-App Disclosure Dialog for Play Policy Compliance
    if (showProminentDisclosure) {
        AlertDialog(
            onDismissRequest = { showProminentDisclosure = false },
            title = { Text(PrivacyText.t("loc_title", currentLanguage)) },
            text = {
                Text(PrivacyText.t("loc_body", currentLanguage))
            },
            confirmButton = {
                Button(
                    onClick = {
                        showProminentDisclosure = false
                        requestPermissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }
                ) {
                    Text(PrivacyText.t("loc_ok", currentLanguage))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showProminentDisclosure = false }
                ) {
                    Text(PrivacyText.t("loc_no", currentLanguage))
                }
            }
        )
    }
}
