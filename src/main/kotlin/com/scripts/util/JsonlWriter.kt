package com.scripts.util

import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject

object JsonlWriter {

    fun toJsonLine(record: Map<String, Any>): String {
        val jsonObject = buildJsonObject {
            record.forEach { (key, value) ->
                put(key, toJsonElement(value))
            }
        }
        return jsonObject.toString()
    }

    private fun toJsonElement(value: Any): JsonElement = when (value) {
        is String -> JsonPrimitive(value)
        is Long -> JsonPrimitive(value)
        is Int -> JsonPrimitive(value)
        is Number -> JsonPrimitive(value)
        is Boolean -> JsonPrimitive(value)
        else -> JsonPrimitive(value.toString())
    }
}
