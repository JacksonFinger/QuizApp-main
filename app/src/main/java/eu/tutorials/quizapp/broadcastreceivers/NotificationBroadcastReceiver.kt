// NotificationBroadcastReceiver.kt
package eu.tutorials.quizapp.broadcastreceivers

import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import eu.tutorials.quizapp.R
import eu.tutorials.quizapp.utils.NotificationHelper

class NotificationBroadcastReceiver : BroadcastReceiver() {

    @SuppressLint("MissingPermission")
    override fun onReceive(context: Context, intent: Intent) {
        val studySetTitle = intent.getStringExtra("STUDY_SET_TITLE") ?: "Study Set"
        val studySetId = intent.getIntExtra("STUDY_SET_ID", 0)

        // Create the notification
        val builder = NotificationCompat.Builder(context, NotificationHelper.CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher) // Replace with your notification icon
            .setContentTitle("Study Set Due")
            .setContentText("Time to study: $studySetTitle")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        // Show the notification
        with(NotificationManagerCompat.from(context)) {
            notify(studySetId, builder.build())
        }
    }
}
