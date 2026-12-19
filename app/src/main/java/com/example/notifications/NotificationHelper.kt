package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.NewItemsSummary
import com.example.data.model.NotificationPreferences
import com.example.i18n.AppLanguage
import com.example.i18n.createLocalizedContext

class NotificationHelper(private val context: Context) {

    companion object {
        const val CHANNEL_NEWS = "channel_new_news"
        const val CHANNEL_FREE = "channel_free_games"
        const val CHANNEL_EXPIRING = "channel_expiring_offers"
        const val CHANNEL_UPDATES = "channel_important_updates"
        const val CHANNEL_PAYMENTS = "channel_support_payments"

        private const val NOTIF_ID_NEWS = 1001
        private const val NOTIF_ID_FREE = 1002
        private const val NOTIF_ID_EXPIRING = 1003
        private const val NOTIF_ID_UPDATES = 1004
        private const val NOTIF_ID_WISHLIST = 1005
        private const val NOTIF_ID_PAYMENT_BASE = 2000
        private const val NOTIF_ID_TEST = 1099
    }

    fun ensureChannels(language: AppLanguage = AppLanguage.PT_BR) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val localized = createLocalizedContext(context, language)
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channels = listOf(
                NotificationChannel(
                    CHANNEL_NEWS,
                    localized.getString(R.string.notif_channel_news_name),
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply { description = localized.getString(R.string.notif_channel_news_desc) },
                NotificationChannel(
                    CHANNEL_FREE,
                    localized.getString(R.string.notif_channel_free_name),
                    NotificationManager.IMPORTANCE_HIGH
                ).apply { description = localized.getString(R.string.notif_channel_free_desc) },
                NotificationChannel(
                    CHANNEL_EXPIRING,
                    localized.getString(R.string.notif_channel_expiring_name),
                    NotificationManager.IMPORTANCE_HIGH
                ).apply { description = localized.getString(R.string.notif_channel_expiring_desc) },
                NotificationChannel(
                    CHANNEL_UPDATES,
                    localized.getString(R.string.notif_channel_updates_name),
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply { description = localized.getString(R.string.notif_channel_updates_desc) },
                NotificationChannel(
                    CHANNEL_PAYMENTS,
                    localized.getString(R.string.notif_channel_payments_name),
                    NotificationManager.IMPORTANCE_HIGH
                ).apply { description = localized.getString(R.string.notif_channel_payments_desc) }
            )
            channels.forEach { manager.createNotificationChannel(it) }
        }
    }

    fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun dispatchForNewItems(
        summary: NewItemsSummary,
        prefs: NotificationPreferences,
        language: AppLanguage = AppLanguage.PT_BR
    ) {
        if (!hasNotificationPermission()) return
        ensureChannels(language)
        val localized = createLocalizedContext(context, language)

        if (prefs.notifyFreeGames && summary.newFreeGamesCount > 0) {
            val title = if (summary.newFreeGamesCount == 1) {
                localized.getString(R.string.notif_msg_free_single)
            } else {
                localized.getString(R.string.notif_msg_free_multi, summary.newFreeGamesCount)
            }
            val body = summary.topFreeGameTitle ?: localized.getString(R.string.notif_msg_free_body)
            postNotification(CHANNEL_FREE, NOTIF_ID_FREE, title, body, "free")
        }

        if (prefs.notifyExpiringOffers && summary.expiringOffersCount > 0) {
            val title = localized.getString(R.string.notif_msg_expiring_title)
            val body = summary.topExpiringTitle?.let { localized.getString(R.string.notif_msg_expiring_body, it) }
                ?: localized.getString(R.string.notif_msg_expiring_multi, summary.expiringOffersCount)
            postNotification(CHANNEL_EXPIRING, NOTIF_ID_EXPIRING, title, body, "free")
        }

        if (prefs.notifyWishlistDeals && summary.wishlistMatchesCount > 0) {
            val title = localized.getString(R.string.notif_msg_wishlist_title)
            val body = summary.topWishlistTitle?.let { localized.getString(R.string.notif_msg_wishlist_body, it) }
                ?: localized.getString(R.string.notif_msg_free_body)
            postNotification(CHANNEL_FREE, NOTIF_ID_WISHLIST, title, body, "free")
        }

        if (prefs.notifyImportantUpdates && summary.importantUpdatesCount > 0) {
            val title = localized.getString(R.string.notif_msg_updates_title)
            val body = summary.topUpdateTitle ?: localized.getString(R.string.notif_msg_updates_body, summary.importantUpdatesCount)
            postNotification(CHANNEL_UPDATES, NOTIF_ID_UPDATES, title, body, "news")
        } else if (prefs.notifyNewNews && summary.newNewsCount > 0) {
            val title = localized.getString(R.string.notif_msg_news_title, summary.newNewsCount)
            val body = summary.topNewsTitle ?: localized.getString(R.string.notif_msg_news_body)
            postNotification(CHANNEL_NEWS, NOTIF_ID_NEWS, title, body, "news")
        }
    }

    /**
     * Dispatched EXCLUSIVELY when the creator's HTTPS backend confirms a LivePix payment
     * via official API v2.0.0 webhooks — never on browser redirects or user clicks.
     */
    fun sendPaymentConfirmedNotification(
        paymentId: String,
        planName: String,
        language: AppLanguage = AppLanguage.PT_BR
    ): Boolean {
        if (!hasNotificationPermission()) return false
        ensureChannels(language)
        val localized = createLocalizedContext(context, language)
        val notifId = NOTIF_ID_PAYMENT_BASE + (paymentId.hashCode() and 0x0FFF)
        postNotification(
            channelId = CHANNEL_PAYMENTS,
            id = notifId,
            title = localized.getString(R.string.notif_msg_payment_title),
            body = localized.getString(R.string.notif_msg_payment_body, planName),
            targetTab = "support"
        )
        return true
    }

    fun sendTestNotification(language: AppLanguage = AppLanguage.PT_BR): Boolean {
        if (!hasNotificationPermission()) return false
        ensureChannels(language)
        val localized = createLocalizedContext(context, language)
        postNotification(
            channelId = CHANNEL_FREE,
            id = NOTIF_ID_TEST,
            title = localized.getString(R.string.notif_msg_test_title),
            body = localized.getString(R.string.notif_msg_test_body),
            targetTab = "free"
        )
        return true
    }

    private fun postNotification(channelId: String, id: Int, title: String, body: String, targetTab: String) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("target_tab", targetTab)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(id, notification)
        }
    }
}
