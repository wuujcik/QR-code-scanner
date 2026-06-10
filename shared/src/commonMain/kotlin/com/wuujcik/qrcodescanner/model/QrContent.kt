package com.wuujcik.qrcodescanner.model

sealed interface QrContent {
    val rawValue: String
    val typeLabel: String

    data class Link(override val rawValue: String) : QrContent {
        override val typeLabel: String get() = "Link"
    }

    data class Location(
        override val rawValue: String,
        val latitude: Double,
        val longitude: Double,
    ) : QrContent {
        override val typeLabel: String get() = "Location"
        val coordinates: String get() = "$latitude, $longitude"
    }

    data class PlainText(override val rawValue: String) : QrContent {
        override val typeLabel: String get() = "Text"
    }

    companion object {
        fun parse(raw: String): QrContent {
            val value = raw.trim()
            return when {
                value.startsWith("http://", ignoreCase = true) ||
                    value.startsWith("https://", ignoreCase = true) -> Link(value)

                value.startsWith("geo:", ignoreCase = true) ->
                    parseGeo(value) ?: PlainText(value)

                else -> PlainText(value)
            }
        }

        // geo URI scheme: "geo:lat,lon[,altitude][?query]"
        private fun parseGeo(value: String): Location? {
            val coordinates = value.substring("geo:".length).substringBefore('?').split(',')
            if (coordinates.size < 2) return null
            val latitude = coordinates[0].toDoubleOrNull() ?: return null
            val longitude = coordinates[1].toDoubleOrNull() ?: return null
            return Location(value, latitude, longitude)
        }
    }
}
