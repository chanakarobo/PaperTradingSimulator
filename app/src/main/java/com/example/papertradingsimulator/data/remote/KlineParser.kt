package com.example.papertradingsimulator.data.remote

import com.example.papertradingsimulator.data.model.Candle
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long

object KlineParser {

    fun fromRest(row: JsonArray): Candle = Candle(
        openTime = row[0].jsonPrimitive.long,
        open = row[1].jsonPrimitive.content.toBigDecimal(),
        high = row[2].jsonPrimitive.content.toBigDecimal(),
        low = row[3].jsonPrimitive.content.toBigDecimal(),
        close = row[4].jsonPrimitive.content.toBigDecimal()
    )

    fun fromStream(message: String): Candle? {
        val kline = Json.parseToJsonElement(message).jsonObject["k"] as? JsonObject ?: return null
        fun text(key: String) = kline.getValue(key).jsonPrimitive.content
        return Candle(
            openTime = kline.getValue("t").jsonPrimitive.long,
            open = text("o").toBigDecimal(),
            high = text("h").toBigDecimal(),
            low = text("l").toBigDecimal(),
            close = text("c").toBigDecimal()
        )
    }
}
