package com.mmushtaq04.coupoop.data.notification

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class InactivityNotificationWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    data class NotificationMessage(val title: String, val body: String)

    override suspend fun doWork(): Result {
        val selectedMessage = REMINDER_MESSAGES.random()
        NotificationHelper.showNotification(
            context = applicationContext,
            channelId = NotificationHelper.CHANNEL_REMINDERS,
            notificationId = NOTIFICATION_ID,
            title = selectedMessage.title,
            body = selectedMessage.body
        )
        return Result.success()
    }

    companion object {
        const val NOTIFICATION_ID = 2001

        val REMINDER_MESSAGES = listOf(
            NotificationMessage(
                title = "Haven't pooped in 24 hours? 💩",
                body = "Don't forget to log your moment and keep your streak going!"
            ),
            NotificationMessage(
                title = "Your partner is waiting! ⏳",
                body = "Logged a moment today? Drop a log and keep the sync alive!"
            ),
            NotificationMessage(
                title = "Fiber champion check-in! 🏆",
                body = "Has it been a while? Log your latest masterpiece!"
            ),
            NotificationMessage(
                title = "Don't break the streak! 🔥",
                body = "Your daily log keeps your pair streak glowing. Tap to log now!"
            ),
            NotificationMessage(
                title = "Poop update needed! 🐍",
                body = "Nature calls! Don't let your partner log solo today."
            ),
            NotificationMessage(
                title = "It's quiet in here... 🚽",
                body = "Haven't seen a log from you in 24 hours. Everything coming along smoothly?"
            ),
            NotificationMessage(
                title = "Time for a throne break! 👑",
                body = "Take a minute, log your poop, and flex on your partner!"
            )
        )
    }
}
