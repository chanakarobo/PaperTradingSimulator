package com.example.papertradingsimulator.data.remote

import com.example.papertradingsimulator.data.model.Candle
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.io.IOException

// Live candle updates over one WebSocket. The flow fails when the connection ends.
class BinanceStream(
    private val client: OkHttpClient,
    private val url: String
) {
    fun candles(): Flow<Candle> = callbackFlow {
        val listener = object : WebSocketListener() {
            override fun onMessage(webSocket: WebSocket, text: String) {
                try {
                    KlineParser.fromStream(text)?.let { trySend(it) }
                } catch (e: IllegalArgumentException) {
                    close(IOException("Unreadable stream message", e))
                } catch (e: NoSuchElementException) {
                    close(IOException("Unreadable stream message", e))
                }
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                close(IOException("Stream closed by server: $code"))
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                close(IOException("Stream failed", t))
            }
        }
        val webSocket = client.newWebSocket(Request.Builder().url(url).build(), listener)
        awaitClose { webSocket.cancel() }
    }.conflate()
}
