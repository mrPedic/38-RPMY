package com.example.a38_rpmy

import android.util.Log

class SecondGlobalEventReceiver  {
     suspend fun onEvent(globalEvent: GlobalEvent) {
        when (globalEvent) {
            is GlobalEvent.MegaSuperDuperIvent -> {
                Log.d("SecondReceiver", "Приложение инициализировано - настраиваем мониторинг")
            }
            else -> {

            }
        }
    }
}