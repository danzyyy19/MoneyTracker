package com.danzyyy.moneytracker.domain

import java.net.URLEncoder

enum class WhatsAppAttachmentMode {
    IMAGE,
    PDF,
    TEXT_ONLY
}

/**
 * Helper murni untuk normalisasi nomor HP Indonesia & membuat tautan/JID kirim WhatsApp langsung.
 */
object WhatsAppShareHelper {

    fun normalizePhoneForWhatsApp(rawPhone: String?): String? {
        if (rawPhone.isNullOrBlank()) return null
        val cleaned = rawPhone.trim().replace(Regex("[^0-9+]"), "")
        val digitsOnly = cleaned.removePrefix("+").filter { it.isDigit() }
        if (digitsOnly.isEmpty()) return null

        val normalized = when {
            digitsOnly.startsWith("00") -> digitsOnly.drop(2)
            digitsOnly.startsWith("0") -> "62${digitsOnly.drop(1)}"
            digitsOnly.startsWith("8") && digitsOnly.length in 9..13 -> "62$digitsOnly"
            else -> digitsOnly
        }
        return normalized.takeIf { it.length in 9..15 }
    }

    fun buildWhatsAppDirectUrl(rawPhone: String?, message: String): String? {
        val digits = normalizePhoneForWhatsApp(rawPhone) ?: return null
        val encoded = URLEncoder.encode(message, "UTF-8").replace("+", "%20")
        return "https://wa.me/$digits?text=$encoded"
    }

    fun buildWhatsAppJid(rawPhone: String?): String? {
        val digits = normalizePhoneForWhatsApp(rawPhone) ?: return null
        return "$digits@s.whatsapp.net"
    }
}
