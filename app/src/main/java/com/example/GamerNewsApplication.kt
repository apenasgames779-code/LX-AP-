package com.example

import android.app.Application
import com.example.ai.TranslationService
import com.example.auth.SecureAccountStore
import com.example.community.CommunityStore
import com.example.data.local.AppDatabase
import com.example.data.local.PreferencesManager
import com.example.data.repository.GamerNewsRepository
import com.example.notifications.NotificationHelper
import com.example.notifications.SyncJobService
import com.example.support.LivePixBackendClient
import com.example.support.SupportStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class GamerNewsApplication : Application() {

    lateinit var database: AppDatabase
        private set

    lateinit var preferencesManager: PreferencesManager
        private set

    lateinit var translationService: TranslationService
        private set

    lateinit var repository: GamerNewsRepository
        private set

    lateinit var notificationHelper: NotificationHelper
        private set

    val accountStore: SecureAccountStore by lazy { SecureAccountStore(this) }

    val supportStore: SupportStore by lazy { SupportStore(this) }

    val communityStore: CommunityStore by lazy { CommunityStore(this) }

    val livePixBackendClient: LivePixBackendClient by lazy { LivePixBackendClient() }

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        database = AppDatabase.getInstance(this)
        preferencesManager = PreferencesManager(this)
        translationService = TranslationService()
        repository = GamerNewsRepository(database.gamerNewsDao(), preferencesManager, translationService)
        notificationHelper = NotificationHelper(this)

        appScope.launch {
            val interval = preferencesManager.getPreferencesSnapshot().syncIntervalHours
            val lang = preferencesManager.getLanguageSnapshot().resolvedLanguage
            notificationHelper.ensureChannels(lang)
            SyncJobService.schedulePeriodicSync(this@GamerNewsApplication, interval)
        }
    }
}
