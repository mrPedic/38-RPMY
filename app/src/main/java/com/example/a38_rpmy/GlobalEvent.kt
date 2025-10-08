package com.example.a38_rpmy

import android.content.Context
import android.content.Intent
import android.util.Log

sealed class GlobalEvent {

    object MegaSuperDuperIvent : GlobalEvent()
}

fun sendEvent(context: Context, event: GlobalEvent) {
    val action = "global.event.${event::class.simpleName}"
    Log.d("SendEvent", "Sending broadcast with action: $action")

    val intent = Intent(action).apply {
        // Вместо Parcelable передаем простые данные
        putExtra("event_type", event::class.simpleName)

    }

    intent.addFlags(Intent.FLAG_INCLUDE_STOPPED_PACKAGES)
    context.sendBroadcast(intent)
    Log.d("SendEvent", "Broadcast sent successfully")
}