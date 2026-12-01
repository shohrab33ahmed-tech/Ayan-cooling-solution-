package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

fun sanitizePhoneForWhatsApp(rawPhone: String): String {
    val digits = rawPhone.filter { it.isDigit() }
    return when {
        digits.startsWith("00") -> digits.drop(2)
        digits.startsWith("0") && digits.length >= 10 -> "92" + digits.drop(1)
        else -> digits
    }
}

fun openWhatsAppChat(context: Context, phone: String, message: String) {
    val waNumber = sanitizePhoneForWhatsApp(phone)
    val encodedMessage = Uri.encode(message)
    val url = if (waNumber.isNotEmpty()) {
        "https://wa.me/$waNumber?text=$encodedMessage"
    } else {
        "https://wa.me/?text=$encodedMessage"
    }
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    try {
        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(
            context,
            "WhatsApp is unavailable. Call $phone or use the share option.",
            Toast.LENGTH_LONG
        ).show()
    }
}

fun dialPhoneNumber(context: Context, phone: String) {
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
    try {
        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(context, "Phone: $phone", Toast.LENGTH_LONG).show()
    }
}

fun sharePlainText(context: Context, title: String, subject: String, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    try {
        context.startActivity(Intent.createChooser(intent, title))
    } catch (_: Exception) {
        Toast.makeText(context, "No sharing app found.", Toast.LENGTH_SHORT).show()
    }
}

fun copyToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(context, "Copied $text", Toast.LENGTH_SHORT).show()
}

fun openWebsiteUrl(context: Context, rawUrl: String) {
    val trimmed = rawUrl.trim()
    if (trimmed.isEmpty()) return
    val normalized = if (trimmed.startsWith("http://", ignoreCase = true) || trimmed.startsWith("https://", ignoreCase = true)) {
        trimmed
    } else {
        "https://$trimmed"
    }
    val uri = Uri.parse(normalized)
    if (uri.scheme != "http" && uri.scheme != "https") {
        Toast.makeText(context, "Invalid website URL.", Toast.LENGTH_SHORT).show()
        return
    }
    val intent = Intent(Intent.ACTION_VIEW, uri)
    try {
        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(context, "No browser available to open $normalized", Toast.LENGTH_LONG).show()
    }
}
