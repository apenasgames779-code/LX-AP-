package com.example.util

import android.content.Context
import com.example.R
import com.example.i18n.AppLanguage
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

object DateUtils {

    private val rssDatePatterns = listOf(
        "EEE, dd MMM yyyy HH:mm:ss Z",
        "EEE, dd MMM yyyy HH:mm:ss zzz",
        "EEE, dd MMM yyyy HH:mm:ss 'GMT'",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd'T'HH:mm:ssXXX",
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        "yyyy-MM-dd HH:mm:ss",
        "yyyy-MM-dd"
    )

    fun parseToMillis(rawDate: String?): Long {
        if (rawDate.isNullOrBlank()) return 0L
        val trimmed = rawDate.trim()
        if (trimmed.equals("N/A", ignoreCase = true)) return 0L

        for (pattern in rssDatePatterns) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.US)
                if (pattern.contains("'Z'") || pattern.contains("'GMT'") || pattern == "yyyy-MM-dd HH:mm:ss") {
                    sdf.timeZone = TimeZone.getTimeZone("UTC")
                }
                val parsed = sdf.parse(trimmed)
                if (parsed != null) return parsed.time
            } catch (_: Exception) {
                // try next pattern
            }
        }
        return 0L
    }

    fun formatLastUpdated(context: Context, language: AppLanguage, timestampMillis: Long): String {
        if (timestampMillis <= 0L) return context.getString(R.string.last_updated_never)
        val now = System.currentTimeMillis()
        val diffMin = TimeUnit.MILLISECONDS.toMinutes(now - timestampMillis)
        val locale = language.javaLocale
        val timeFmt = DateFormat.getTimeInstance(DateFormat.SHORT, locale)
        val dateTimeFmt = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT, locale)
        return when {
            diffMin < 1 -> context.getString(R.string.date_just_now)
            diffMin < 60 -> "${context.getString(R.string.date_min_ago, diffMin.toInt())} (${timeFmt.format(Date(timestampMillis))})"
            else -> dateTimeFmt.format(Date(timestampMillis))
        }
    }

    fun formatRelativeDate(context: Context, language: AppLanguage, timestampMillis: Long): String {
        if (timestampMillis <= 0L) return context.getString(R.string.date_recent)
        val now = System.currentTimeMillis()
        val diffMs = now - timestampMillis
        val dateFmt = DateFormat.getDateInstance(DateFormat.SHORT, language.javaLocale)
        if (diffMs < 0L) return dateFmt.format(Date(timestampMillis))
        val minutes = TimeUnit.MILLISECONDS.toMinutes(diffMs)
        val hours = TimeUnit.MILLISECONDS.toHours(diffMs)
        val days = TimeUnit.MILLISECONDS.toDays(diffMs)
        return when {
            minutes < 2 -> context.getString(R.string.date_now)
            minutes < 60 -> context.getString(R.string.date_min_ago, minutes.toInt())
            hours < 24 -> context.getString(R.string.date_hours_ago, hours.toInt())
            days == 1L -> context.getString(R.string.date_yesterday)
            days < 7L -> context.getString(R.string.date_days_ago, days.toInt())
            else -> dateFmt.format(Date(timestampMillis))
        }
    }

    fun formatExpiryLabel(context: Context, language: AppLanguage, endDateMillis: Long, rawEndDate: String): String {
        if (endDateMillis <= 0L) {
            return if (rawEndDate.isBlank() || rawEndDate.equals("N/A", ignoreCase = true)) {
                context.getString(R.string.expiry_limited)
            } else {
                context.getString(R.string.expiry_until, rawEndDate)
            }
        }
        val now = System.currentTimeMillis()
        val remainingMs = endDateMillis - now
        if (remainingMs <= 0L) return context.getString(R.string.expiry_ending)
        val hours = TimeUnit.MILLISECONDS.toHours(remainingMs)
        val days = TimeUnit.MILLISECONDS.toDays(remainingMs)
        val shortDateFmt = SimpleDateFormat("dd/MM", language.javaLocale)
        return when {
            hours < 1 -> context.getString(R.string.expiry_less_hour)
            hours < 24 -> context.getString(R.string.expiry_hours, hours.toInt())
            days == 1L -> context.getString(R.string.expiry_tomorrow)
            days <= 3L -> context.getString(R.string.expiry_days, days.toInt())
            else -> context.getString(R.string.expiry_until, shortDateFmt.format(Date(endDateMillis)))
        }
    }

    fun isExpiringSoon(endDateMillis: Long): Boolean {
        if (endDateMillis <= 0L) return false
        val remainingMs = endDateMillis - System.currentTimeMillis()
        return remainingMs in 1L..TimeUnit.HOURS.toMillis(72)
    }

    fun isRecent(publishedAtMillis: Long, windowHours: Long = 6L): Boolean {
        if (publishedAtMillis <= 0L) return false
        val diff = System.currentTimeMillis() - publishedAtMillis
        return diff in 0L..TimeUnit.HOURS.toMillis(windowHours)
    }

    fun formatPublishedDateTime(context: Context, language: AppLanguage, timestampMillis: Long): String {
        if (timestampMillis <= 0L) return context.getString(R.string.date_recent)
        val locale = language.javaLocale
        val timeFmt = DateFormat.getTimeInstance(DateFormat.SHORT, locale)
        val dateFmt = DateFormat.getDateInstance(DateFormat.SHORT, locale)
        val relative = formatRelativeDate(context, language, timestampMillis)
        val diffDays = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis() - timestampMillis)
        return if (diffDays < 7L) {
            "$relative • ${timeFmt.format(Date(timestampMillis))}"
        } else {
            "${dateFmt.format(Date(timestampMillis))} ${timeFmt.format(Date(timestampMillis))}"
        }
    }

    fun formatCountdown(context: Context, endDateMillis: Long, nowMillis: Long = System.currentTimeMillis()): String? {
        if (endDateMillis <= 0L) return null
        val remainingMs = endDateMillis - nowMillis
        if (remainingMs <= 0L) return context.getString(R.string.expiry_ending)
        val totalMinutes = TimeUnit.MILLISECONDS.toMinutes(remainingMs)
        val days = totalMinutes / (60 * 24)
        val hours = (totalMinutes % (60 * 24)) / 60
        val minutes = totalMinutes % 60
        return when {
            days > 0L -> String.format(Locale.US, "%dd %02dh %02dm", days, hours, minutes)
            hours > 0L -> String.format(Locale.US, "%02dh %02dm", hours, minutes)
            else -> String.format(Locale.US, "%02dm", minutes.coerceAtLeast(1L))
        }
    }
}
