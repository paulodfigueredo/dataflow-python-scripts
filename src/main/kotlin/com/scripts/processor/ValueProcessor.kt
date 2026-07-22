package com.scripts.processor

import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Instant

object ValueProcessor {

    fun process(rawValue: String): Any {
        val cleanValue = rawValue.trim()

        return when {
            cleanValue.startsWith("S-") -> cleanValue.substring(2)

            cleanValue.startsWith("N-") -> {
                val normalized = cleanValue.substring(2).replace(",", ".")
                BigDecimal(normalized)
                    .setScale(2, RoundingMode.HALF_UP)
                    .toPlainString()
            }

            cleanValue.startsWith("D-") -> {
                val rawDate = cleanValue.substring(2)
                Instant.parse(rawDate).toEpochMilli()
            }

            else -> cleanValue
        }
    }
}
