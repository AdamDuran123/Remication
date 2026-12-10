
package com.example.remication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.remication.ui.theme.RemicationTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            RemicationTheme {
                RemicationPocScreen()
            }
        }
    }
}

@Composable
fun RemicationPocScreen() {
    var result by remember {
        mutableStateOf("Tap the button to load a medication.")
    }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Remication POC",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            enabled = !loading,
            onClick = {
                scope.launch {
                    loading = true
                    result = "Loading..."

                    try {
                        val name = withContext(Dispatchers.IO) {
                            val connection = URL(
                                "http://127.0.0.1:8080/api/poc/medication"
                            ).openConnection() as HttpURLConnection

                            connection.connectTimeout = 5000
                            connection.readTimeout = 5000

                            try {
                                if (connection.responseCode != 200) {
                                    error("HTTP ${connection.responseCode}")
                                }

                                val json = connection.inputStream
                                    .bufferedReader()
                                    .use { it.readText() }

                                JSONObject(json).getString("name")
                            } finally {
                                connection.disconnect()
                            }
                        }

                        result = "From MySQL: $name"
                    } catch (e: Exception) {
                        result = "Connection error: ${e.message}"
                    } finally {
                        loading = false
                    }
                }
            }
        ) {
            Text(
                if (loading) "Loading..." else "Load Test Medication"
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(text = result)
    }
}
