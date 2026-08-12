package com.example.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R

class NotificationHelper(private val context: Context) {

    companion object {
        const val CHANNEL_GOV_MILESTONE = "gov_milestone_channel"
        const val CHANNEL_DOCUMENT_ALERTS = "document_alerts_channel"
        const val NOTIF_ID_MILESTONE = 2001
        const val NOTIF_ID_DOCUMENT = 2002
    }

    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    init {
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val milestoneChannel = NotificationChannel(
                CHANNEL_GOV_MILESTONE,
                "Government Milestone Updates",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Real-time step completion and action-required alerts for Qiwa, Absher, and MHRSD requests"
            }

            val docChannel = NotificationChannel(
                CHANNEL_DOCUMENT_ALERTS,
                "Prerequisite Document Alerts",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Reminders for missing or required prerequisite documents"
            }

            notificationManager.createNotificationChannel(milestoneChannel)
            notificationManager.createNotificationChannel(docChannel)
        }
    }

    fun sendMilestoneUpdateNotification(serviceName: String, trackingNumber: String, stepTitle: String, statusText: String) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_GOV_MILESTONE)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("🏛️ GovMilestone: $serviceName")
            .setContentText("Step '$stepTitle' updated to $statusText")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("Tracking #: $trackingNumber\nStep: $stepTitle\nStatus: $statusText\n\nTap to open step-by-step milestone timeline.")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        try {
            notificationManager.notify(NOTIF_ID_MILESTONE, builder.build())
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun sendPrerequisiteAlertNotification(title: String, message: String) {
        val intent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context,
            1,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_DOCUMENT_ALERTS)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("📋 Prerequisite Document Needed: $title")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        try {
            notificationManager.notify(NOTIF_ID_DOCUMENT, builder.build())
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

