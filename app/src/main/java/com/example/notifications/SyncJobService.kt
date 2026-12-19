package com.example.notifications

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import com.example.GamerNewsApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class SyncJobService : JobService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onStartJob(params: JobParameters?): Boolean {
        val app = application as? GamerNewsApplication ?: return false
        scope.launch {
            try {
                val prefs = app.preferencesManager.getPreferencesSnapshot()
                val langPrefs = app.preferencesManager.getLanguageSnapshot()
                val result = app.repository.refreshAll(force = true)
                result.getOrNull()?.let { summary ->
                    app.notificationHelper.dispatchForNewItems(summary, prefs, langPrefs.resolvedLanguage)
                }
            } finally {
                jobFinished(params, false)
            }
        }
        return true
    }

    override fun onStopJob(params: JobParameters?): Boolean {
        scope.cancel()
        return true
    }

    companion object {
        private const val JOB_ID = 42001

        fun schedulePeriodicSync(context: Context, intervalHours: Int) {
            val scheduler = context.getSystemService(Context.JOB_SCHEDULER_SERVICE) as? JobScheduler ?: return
            val component = ComponentName(context, SyncJobService::class.java)
            val safeHours = intervalHours.coerceIn(1, 24).toLong()
            val periodMillis = TimeUnit.HOURS.toMillis(safeHours)

            val jobInfo = JobInfo.Builder(JOB_ID, component)
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                .setPeriodic(periodMillis)
                .setPersisted(true)
                .build()

            runCatching { scheduler.schedule(jobInfo) }
        }
    }
}
