package com.example.exam.data.network

import android.util.Log
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener

class WebSocketManager(private val client: OkHttpClient) {

    private val _socketEvents = MutableSharedFlow<String>()
    val socketEvents: SharedFlow<String> = _socketEvents.asSharedFlow()

    private var webSocket: WebSocket? = null
    private val json = Json { ignoreUnknownKeys = true }

    companion object {
        private const val WS_URL = "ws://10.0.2.2:2621/ws"
    }

    fun connect() {
        val request = Request.Builder().url(WS_URL).build()

        client.newWebSocket(request, object : WebSocketListener() {

            override fun onOpen(webSocket: WebSocket, response: Response) {
                Log.d("WS", "Connected")
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                Log.d("WS", "Message: $text")
                try {
                    val logEntry = json.decodeFromString(SocketLog.serializer(), text)
                    val message =
                        "New log: ${logEntry.type} ${logEntry.amount} kcal (${logEntry.category}) on ${logEntry.date}"
                    MainScope().launch { _socketEvents.emit(message) }
                } catch (e: Exception) {
                    Log.e("WS", "Parse error", e)
                }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                Log.e("WS", "Failure", t)
            }
        }).also { webSocket = it }
    }

    fun close() {
        webSocket?.close(1000, "App closed")
    }
}
