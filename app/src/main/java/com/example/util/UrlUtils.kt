package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.webkit.URLUtil

object UrlUtils {

    private val SUSPICIOUS_EXTENSIONS = listOf(".apk", ".exe", ".msi", ".bat", ".scr", ".zip", ".rar", ".torrent")

    fun sanitizeHttpsUrl(rawUrl: String?): String? {
        if (rawUrl.isNullOrBlank()) return null
        val trimmed = rawUrl.trim()
        val upgraded = if (trimmed.startsWith("http://", ignoreCase = true)) {
            "https://" + trimmed.removePrefix("http://").removePrefix("HTTP://")
        } else {
            trimmed
        }
        if (!upgraded.startsWith("https://", ignoreCase = true)) return null
        if (!URLUtil.isHttpsUrl(upgraded)) return null
        val parsed = runCatching { Uri.parse(upgraded) }.getOrNull() ?: return null
        val host = parsed.host?.lowercase() ?: return null
        if (host.isBlank() || !host.contains('.')) return null
        val pathLower = (parsed.path ?: "").lowercase()
        if (SUSPICIOUS_EXTENSIONS.any { pathLower.endsWith(it) }) return null
        return upgraded
    }

    fun openOfficialUrl(context: Context, rawUrl: String): Boolean {
        val safeUrl = sanitizeHttpsUrl(rawUrl) ?: return false
        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)).apply {
                addCategory(Intent.CATEGORY_BROWSABLE)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: Exception) {
            false
        }
    }

    fun shareLink(context: Context, title: String, rawUrl: String): Boolean {
        val safeUrl = sanitizeHttpsUrl(rawUrl) ?: return false
        return try {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, title)
                putExtra(Intent.EXTRA_TEXT, "$title\n$safeUrl")
            }
            val chooser = Intent.createChooser(shareIntent, context.getString(com.example.R.string.share_via)).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(chooser)
            true
        } catch (_: Exception) {
            false
        }
    }
}
