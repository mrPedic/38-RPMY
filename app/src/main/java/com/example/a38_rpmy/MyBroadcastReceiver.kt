package com.example.a38_rpmy

import android.app.Application
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import kotlin.random.Random

class MyBroadcastReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        Log.d("MyBroadcastReceiver", "=== RECEIVER TRIGGERED ===")
        Log.d("MyBroadcastReceiver", "Action: ${intent.action}")
        Log.d("MyBroadcastReceiver", "Extras: ${intent.extras}")

        val eventType = intent.getStringExtra("event_type")
        Log.d("MyBroadcastReceiver", "Event type: $eventType")

        when (intent.action) {
            "global.event.MegaSuperDuperIvent" -> {
                Log.d("MyBroadcastReceiver", "Processing MegaSuperDuperIvent")
                showNotification(context, "Mega Event", "Произошло мега-супер-дупер событие!")
            }
            "global.event.AppInitialized" -> {
                Log.d("MyBroadcastReceiver", "Processing AppInitialized")
                showNotification(context, "AppInit", "Приложение инициализировано")
            }
            else -> {
                Log.d("MyBroadcastReceiver", "Unknown action: ${intent.action}")
            }
        }
    }

    private fun showNotification(context: Context, title: String, message: String) {
        Log.d("MyBroadcastReceiver", "Attempting to show notification: $title")

        try {
            val notificationService = WaterNotificationService(context)
            notificationService.showBasicNotification(title, message)
            Log.d("MyBroadcastReceiver", "Notification shown: $title")
        } catch (e: Exception) {
            Log.e("MyBroadcastReceiver", "Failed to show notification: ${e.message}", e)
        }
    }
}

class NotificationApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)

            // Проверим не создан ли уже канал
            val existingChannel = manager.getNotificationChannel("water_reminder")
            if (existingChannel != null) {
                Log.d("NotificationApplication", "Notification channel already exists")
                return
            }

            val channel = NotificationChannel(
                "water_reminder",
                "Water Reminder Channel",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "A notification channel for water reminders"
                enableVibration(true)
                setShowBadge(true)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }

            manager.createNotificationChannel(channel)
            Log.d("NotificationApplication", "Notification channel created")
        }
    }
}

class WaterNotificationService(
    private val context: Context
) {
    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    fun showBasicNotification(title: String, message: String) {
        try {
            val notificationId = Random.nextInt(1000, 9999)

            // Используем системные иконки
            val notification = NotificationCompat.Builder(context, "water_reminder")
                .setSmallIcon(android.R.drawable.ic_dialog_info) // Системная иконка
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .build()

            notificationManager.notify(notificationId, notification)
            Log.d("WaterNotificationService", "Notification displayed: $title")

        } catch (e: Exception) {
            Log.e("WaterNotificationService", "Notification error: ${e.message}", e)
            // Покажем Toast если уведомление не работает
            android.widget.Toast.makeText(context, "$title: $message", android.widget.Toast.LENGTH_LONG).show()
        }
    }
}