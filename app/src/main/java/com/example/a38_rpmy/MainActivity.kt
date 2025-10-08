package com.example.a38_rpmy

import android.Manifest
import android.annotation.SuppressLint
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.a38_rpmy.ui.theme._38RPMYTheme

class MainActivity : ComponentActivity() {
    private val receiver = MyBroadcastReceiver()

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Регистрируем Receiver программно
        val filter = IntentFilter().apply {
            addAction("global.event.MegaSuperDuperIvent")
            addAction("global.event.AppInitialized")
            addAction("global.event.FirstScreenStarted")
            addAction("global.event.Logout")
        }
        registerReceiver(receiver, filter)

        setContent {
            _38RPMYTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen()
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(receiver)
    }
}

@Composable
fun MainScreen() {
    val context = LocalContext.current
    var notificationText by remember { mutableStateOf("Нажмите кнопку для отправки события") }

    // Запрос разрешения на уведомления
    RequestNotificationPermission()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Главное меню",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(32.dp))

        // В функции MainScreen, в onClick кнопки:
        Button(
            onClick = {
                Log.d("MainActivity", "Button clicked - sending MegaSuperDuperIvent")
                val megaEvent = GlobalEvent.MegaSuperDuperIvent
                sendEvent(context, megaEvent)
                notificationText = "Событие MegaSuperDuperIvent отправлено!"
                Log.d("MainActivity", "Event sent: $megaEvent")
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Отправить MegaSuperDuper событие")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = notificationText,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
}

@Composable
fun RequestNotificationPermission() {
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            // Разрешение получено
            android.util.Log.d("Permission", "Notification permission granted")
        } else {
            // Разрешение не получено
            android.util.Log.d("Permission", "Notification permission denied")
        }
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    _38RPMYTheme {
        MainScreen()
    }
}