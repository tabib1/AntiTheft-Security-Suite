package com.example.funprime_antitheftapplication_tabiburrehman.util


import android.content.BroadcastReceiver
import android.content.Context
import android.widget.Toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext

fun Context.toast(message: String, duration: Int = Toast.LENGTH_SHORT) {
    Toast.makeText(this, message, duration).show()
}
/**
 * Safely runs suspending code in a BroadcastReceiver.
 * Uses SupervisorJob to ensure crashes don't propagate unexpectedly.
 */
fun BroadcastReceiver.goAsync(
    context: CoroutineContext = EmptyCoroutineContext,
    block: suspend CoroutineScope.() -> Unit
) {
    val pendingResult = goAsync()
    // Using  SupervisorJob so one failure doesn't crash the scope
    CoroutineScope(Dispatchers.IO + SupervisorJob() + context).launch {
        try {
            block()
        } finally {
            pendingResult.finish()
        }
    }
}