package com.example.data

import kotlinx.coroutines.delay

data class SupportReply(
    val text: String,
    val isPlaceholder: Boolean = true
)

interface SupportAiRepository {
    suspend fun generateReply(userMessage: String): SupportReply
}

/**
 * Placeholder implementation used when Firebase AI Logic is not enabled.
 * All replies are clearly labeled as sample responses.
 */
class SampleSupportAiRepository : SupportAiRepository {
    override suspend fun generateReply(userMessage: String): SupportReply {
        delay(350)
        val normalized = userMessage.trim()
        val response = when {
            normalized.contains("price", ignoreCase = true) ||
                normalized.contains("cost", ignoreCase = true) ||
                normalized.contains("rate", ignoreCase = true) -> {
                "[Sample Response] Typical AC repair starts at Rs. 2,500, gas charging at Rs. 3,500, and chemical jet wash at Rs. 2,000. Use the Pricing Estimator section for an instant Karachi rate quote."
            }
            normalized.contains("gas", ignoreCase = true) ||
                normalized.contains("cooling", ignoreCase = true) ||
                normalized.contains("ac", ignoreCase = true) -> {
                "[Sample Response] For weak cooling or AC faults, our engineers perform leak testing, vacuuming, and pure R32/R410 refrigerant charging with anti-corrosive coastal coil protection. Tap 'Book Now' to schedule a visit."
            }
            normalized.contains("fridge", ignoreCase = true) ||
                normalized.contains("refrigerator", ignoreCase = true) -> {
                "[Sample Response] Our refrigerator team handles inverter compressor relays, thermostat swaps, defrost sensors, and seal replacements starting from Rs. 2,000."
            }
            normalized.contains("dispenser", ignoreCase = true) ||
                normalized.contains("water", ignoreCase = true) -> {
                "[Sample Response] Water dispenser servicing covers cold compressor relays, heating coils, tap replacement, and tank sanitization starting from Rs. 1,500."
            }
            normalized.contains("track", ignoreCase = true) ||
                normalized.contains("order", ignoreCase = true) ||
                normalized.contains("status", ignoreCase = true) -> {
                "[Sample Response] Open the Tracker tab and enter your AYAN-XXXX code with your registered phone number (for example AYAN-7492 / 03001234567) to check live progress."
            }
            else -> {
                "[Sample Response] Thanks for contacting Ayan Cooling Solutions! We service ACs, refrigerators, and water dispensers across Karachi. Tap 'Book Now' to reserve a time slot or ask about pricing, gas charging, or tracking."
            }
        }
        return SupportReply(text = response, isPlaceholder = true)
    }
}
