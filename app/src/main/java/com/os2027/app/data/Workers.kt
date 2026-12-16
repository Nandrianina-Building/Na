package com.os2027.app.data

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.os2027.app.MainActivity
import com.os2027.app.R
import com.os2027.app.util.D
import kotlinx.coroutines.flow.first
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

class ReminderWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    @SuppressLint("MissingPermission")
    override suspend fun doWork(): Result {
        val c = applicationContext
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(c, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return Result.success()
        val dao = AppDatabase.get(c).dao()
        val lines = computeBrief(
            D.today(), dao.observeTasks().first(), dao.observeEvents().first(), dao.observeGoals().first(),
            dao.observeItems().first(), dao.observeDocs().first(), dao.observeHabitLogs().first()
        ).filter { it.kind != "Objectif" }
        if (lines.isEmpty()) return Result.success()

        val nm = c.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(NotificationChannel("reminders", "Rappels du jour", NotificationManager.IMPORTANCE_DEFAULT))
        val open = PendingIntent.getActivity(
            c, 0, android.content.Intent(c, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val style = NotificationCompat.InboxStyle()
        lines.take(6).forEach { style.addLine(it.kind + " · " + it.text) }
        val n = NotificationCompat.Builder(c, "reminders")
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("NahLife · " + lines.size + (if (lines.size > 1) " points du jour" else " point du jour"))
            .setContentText(lines.first().kind + " · " + lines.first().text)
            .setStyle(style)
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(c).notify(2027, n)
        return Result.success()
    }
}

class AutoBackupWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result =
        try {
            BackupManager.createAuto(applicationContext)
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
}

object Scheduler {
    fun apply(ctx: Context, s: AppSettings) {
        val wm = WorkManager.getInstance(ctx)
        if (s.reminders) {
            val now = LocalDateTime.now()
            var next = now.withHour(s.reminderHour).withMinute(0).withSecond(0).withNano(0)
            if (!next.isAfter(now)) next = next.plusDays(1)
            val delay = Duration.between(now, next).toMillis()
            wm.enqueueUniquePeriodicWork(
                "reminders", ExistingPeriodicWorkPolicy.UPDATE,
                PeriodicWorkRequestBuilder<ReminderWorker>(24, TimeUnit.HOURS)
                    .setInitialDelay(delay, TimeUnit.MILLISECONDS).build()
            )
        } else {
            wm.cancelUniqueWork("reminders")
        }
        if (s.autoBackupDays > 0) {
            wm.enqueueUniquePeriodicWork(
                "autobackup", ExistingPeriodicWorkPolicy.UPDATE,
                PeriodicWorkRequestBuilder<AutoBackupWorker>(s.autoBackupDays.toLong(), TimeUnit.DAYS).build()
            )
        } else {
            wm.cancelUniqueWork("autobackup")
        }
    }
}
