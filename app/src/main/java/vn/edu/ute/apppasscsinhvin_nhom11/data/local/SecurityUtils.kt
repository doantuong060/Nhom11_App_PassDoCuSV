package vn.edu.ute.apppasscsinhvin_nhom11.data.local

import java.security.MessageDigest
import java.text.DecimalFormat
import java.text.Normalizer
import java.util.regex.Pattern

object SecurityUtils {
    private val priceFormatter = DecimalFormat("#,###")

    fun hashPassword(raw: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun normalizeText(input: String): String {
        val nfd = Normalizer.normalize(input, Normalizer.Form.NFD)
        return Pattern.compile("\\p{InCombiningDiacriticalMarks}+")
            .matcher(nfd)
            .replaceAll("")
            .replace('đ', 'd')
            .replace('Đ', 'D')
            .lowercase()
            .trim()
    }

    fun formatVnd(amount: Long, isFree: Boolean = false): String {
        return if (isFree || amount <= 0L) "0 ₫ (Miễn phí)" else "${priceFormatter.format(amount).replace(',', '.')} ₫"
    }

    fun formatVndCompact(amount: Long): String {
        return "${priceFormatter.format(amount)}đ"
    }

    fun parseVnd(text: String): Long {
        val digits = text.replace(Regex("[^0-9]"), "")
        return digits.toLongOrNull() ?: 0L
    }

    fun formatRelativeTime(timestampMs: Long, fallback: String = "Vừa xong"): String {
        if (timestampMs <= 0L) return fallback
        val diff = System.currentTimeMillis() - timestampMs
        if (diff < 0) return fallback
        val minutes = diff / 60_000L
        val hours = minutes / 60L
        val days = hours / 24L
        return when {
            minutes < 1 -> "Vừa xong"
            minutes < 60 -> "${minutes}p trước"
            hours < 24 -> "${hours}h trước"
            days == 1L -> "Hôm qua"
            days < 7 -> "$days ngày trước"
            else -> fallback
        }
    }
}
