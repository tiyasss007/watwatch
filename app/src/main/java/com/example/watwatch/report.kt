package com.example.watwatch

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

// 1. PASTE YOUR COPIED APPS SCRIPT /exec URL INSIDE THESE QUOTES:
const val GOOGLE_SHEET_WEBHOOK_URL = "https://script.google.com/macros/s/AKfycbze_VSnsK4iMTiV4aKjIo7tsopFFoymEzLoxmPkt3j_4dIiDlq5ulzOuycCePX_Cfhf/exec"

data class ReportItem(
    val title: String,
    val name: String,
    val location: String,
    val description: String,
    val isResolved: Boolean = false,
    val time: String = "Just now"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(
    onSubmit: (ReportItem) -> Unit,
    onCancel: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("bh1-bblock-404") }
    var description by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(onClick = onCancel) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = "Report an issue",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E1E1E)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Name (Optional)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            enabled = !isSubmitting
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = location,
            onValueChange = { location = it },
            label = { Text("Location") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            enabled = !isSubmitting
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Report Description") },
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            maxLines = 5,
            enabled = !isSubmitting
        )

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {
                val finalName = if (name.isNotBlank()) name else "Anonymous"
                val finalTitle = if (description.length > 20) description.take(20) + "..." else description
                isSubmitting = true

                coroutineScope.launch {
                    val isSent = sendReportToGoogleSheet(
                        name = finalName,
                        location = location,
                        description = description
                    )
                    isSubmitting = false

                    if (isSent) {
                        Toast.makeText(context, "Report logged to Google Sheet!", Toast.LENGTH_SHORT).show()
                        onSubmit(
                            ReportItem(
                                title = finalTitle.ifBlank { "New Report" },
                                name = finalName,
                                location = location,
                                description = description,
                                isResolved = false
                            )
                        )
                    } else {
                        Toast.makeText(context, "Failed to send. Check internet & URL.", Toast.LENGTH_LONG).show()
                    }
                }
            },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B4D3E)),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            enabled = !isSubmitting && description.isNotBlank() && location.isNotBlank()
        ) {
            Text(
                text = if (isSubmitting) "Submitting..." else "Submit Report",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
        }
    }
}

private suspend fun sendReportToGoogleSheet(
    name: String,
    location: String,
    description: String
): Boolean = withContext(Dispatchers.IO) {
    try {
        val jsonPayload = JSONObject().apply {
            put("name", name)
            put("location", location)
            put("description", description)
        }.toString()

        val connection = (URL(GOOGLE_SHEET_WEBHOOK_URL).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            instanceFollowRedirects = true
            doOutput = true
        }

        connection.outputStream.use { output ->
            output.write(jsonPayload.toByteArray(Charsets.UTF_8))
        }

        connection.responseCode in 200..399
    } catch (e: Exception) {
        e.printStackTrace()
        false
    }
}

suspend fun fetchReportsFromGoogleSheet(): List<ReportItem> = withContext(Dispatchers.IO) {
    try {
        val connection = URL(GOOGLE_SHEET_WEBHOOK_URL).openConnection() as HttpURLConnection
        connection.apply {
            requestMethod = "GET"
            instanceFollowRedirects = true
        }

        if (connection.responseCode in 200..399) {
            val response = connection.inputStream.bufferedReader().use { it.readText() }
            val jsonArray = org.json.JSONArray(response)
            val resultList = mutableListOf<ReportItem>()

            for (i in 0 until jsonArray.length()) {
                val jsonObject = jsonArray.getJSONObject(i)
                val rawTime = jsonObject.optString("time", "Just now")
                
                // Parse "Sat Nov 28 2026 13:23:26 GMT+0530..." into "Nov 28 13:23"
                val timeStr = if (rawTime.length > 20) {
                    val parts = rawTime.split(" ")
                    if (parts.size >= 5) {
                        "${parts[1]} ${parts[2]} ${parts[4].take(5)}"
                    } else rawTime.take(16)
                } else rawTime.take(16)
                
                val desc = jsonObject.optString("description", "")
                val title = jsonObject.optString("title", if (desc.length > 20) desc.take(20) + "..." else desc)

                // Force parsing isResolved properly
                val isResolvedRaw = jsonObject.opt("isResolved")
                val isResolved = when (isResolvedRaw) {
                    is Boolean -> isResolvedRaw
                    is String -> isResolvedRaw.equals("true", ignoreCase = true)
                    else -> false
                }

                resultList.add(
                    ReportItem(
                        title = title.ifBlank { "New Report" },
                        name = jsonObject.optString("name", "Anonymous"),
                        location = jsonObject.optString("location", "Unknown"),
                        description = desc,
                        isResolved = isResolved,
                        time = timeStr
                    )
                )
            }
            resultList.reversed() // Show newest first
        } else {
            emptyList()
        }
    } catch (e: Exception) {
        e.printStackTrace()
        emptyList()
    }
}
