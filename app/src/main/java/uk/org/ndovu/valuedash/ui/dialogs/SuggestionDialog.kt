package uk.org.ndovu.valuedash.ui.dialogs

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog

@Composable
fun SuggestionDialog(
    userAlias: String,
    currentCity: String,
    currentLanguage: uk.org.ndovu.valuedash.ui.util.AppLanguage = uk.org.ndovu.valuedash.ui.util.AppLanguage.EN,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var suggestionText by remember { mutableStateOf("") }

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
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = uk.org.ndovu.valuedash.ui.util.Strings.get("feedback_title", currentLanguage),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = uk.org.ndovu.valuedash.ui.util.Strings.get("feedback_desc", currentLanguage),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )

                OutlinedTextField(
                    value = suggestionText,
                    onValueChange = { suggestionText = it },
                    label = { Text(uk.org.ndovu.valuedash.ui.util.Strings.get("feedback_label", currentLanguage)) },
                    placeholder = { Text(uk.org.ndovu.valuedash.ui.util.Strings.get("feedback_placeholder", currentLanguage)) },
                    minLines = 4,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = uk.org.ndovu.valuedash.ui.util.Strings.get("feedback_diag", currentLanguage),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.padding(end = 8.dp)) {
                        Text(uk.org.ndovu.valuedash.ui.util.Strings.get("cancel", currentLanguage))
                    }
                    Button(
                        onClick = {
                            if (suggestionText.isNotBlank()) {
                                sendSuggestionEmail(
                                    context = context,
                                    suggestion = suggestionText.trim(),
                                    userAlias = userAlias,
                                    currentCity = currentCity
                                )
                                onDismiss()
                            }
                        },
                        enabled = suggestionText.isNotBlank()
                    ) {
                        Text(uk.org.ndovu.valuedash.ui.util.Strings.get("send_email", currentLanguage))
                    }
                }
            }
        }
    }
}

private fun sendSuggestionEmail(
    context: Context,
    suggestion: String,
    userAlias: String,
    currentCity: String
) {
    val body = buildString {
        appendLine("--- ValueDash App Suggestion ---")
        appendLine()
        appendLine("User Suggestion:")
        appendLine(suggestion)
        appendLine()
        appendLine("--- App & Device Diagnostic Data ---")
        appendLine("App Name: ValueDash (CheapMaxing)")
        appendLine("App Version: ${runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: "?"}")
        appendLine("User Alias: $userAlias")
        // Only a typed town is included — never GPS coordinates.
        if (currentCity.isNotBlank() && !currentCity.startsWith("GPS")) appendLine("Town: $currentCity")
        appendLine("Device Manufacturer: ${Build.MANUFACTURER}")
        appendLine("Device Model: ${Build.MODEL}")
        appendLine("Device Product: ${Build.PRODUCT}")
        appendLine("Android OS Version: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
        appendLine("Screen Density: ${context.resources.displayMetrics.densityDpi} dpi")
        appendLine("Language / Locale: ${java.util.Locale.getDefault().toLanguageTag()}")
    }

    val intent = Intent(Intent.ACTION_SENDTO).apply {
        data = Uri.parse("mailto:j.dyson@orange.fr")
        putExtra(Intent.EXTRA_EMAIL, arrayOf("j.dyson@orange.fr"))
        putExtra(Intent.EXTRA_SUBJECT, "ValueDash App Suggestion - $userAlias")
        putExtra(Intent.EXTRA_TEXT, body)
    }

    runCatching {
        context.startActivity(Intent.createChooser(intent, "Send suggestion with..."))
    }
}
