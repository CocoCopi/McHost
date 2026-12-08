package com.cococopi.mchost.service

import android.app.Notification
import android.app.NotificationManager
import androidx.core.app.NotificationCompat
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import com.cococopi.mchost.MainActivity
import com.cococopi.mchost.R
import com.cococopi.mchost.data.Repo
import com.cococopi.mchost.model.ServerStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class HostService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun onCreate() {
        super.onCreate()
        startForeground(NOTIF_ID, buildNotification(0))
        scope.launch {
            Repo.state.collectLatest { st ->
                val online = st.servers.count { it.isOnline }
                val manager = getSystemService(NotificationManager::class.java)
                manager.notify(NOTIF_ID, buildNotification(online))
                if (online == 0 && st.servers.none { it.status == ServerStatus.STARTING || it.status == ServerStatus.STOPPING }) {
                    stopSelf()
                }
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun buildNotification(online: Int): Notification {
        val open = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val text = if (online > 0) {
            "$online server${if (online == 1) "" else "s"} online · your world is running"
        } else {
            "Keeping your server ready in the background"
        }
        return NotificationCompat.Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("McHost is hosting")
            .setContentText(text)
            .setOngoing(true)
            .setContentIntent(open)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .build()
    }

    companion object {
        const val CHANNEL = "mchost_hosting"
        const val NOTIF_ID = 42
        const val ACTION_START = "com.cococopi.mchost.START"
        const val ACTION_STOP = "com.cococopi.mchost.STOP"

        fun startHosting(context: Context?) {
            val ctx = context ?: return
            val intent = Intent(ctx, HostService::class.java).setAction(ACTION_START)
            if (Build.VERSION.SDK_INT >= 26) ctx.startForegroundService(intent) else ctx.startService(intent)
        }

        fun stopHosting(context: Context?) {
            val ctx = context ?: return
            ctx.stopService(Intent(ctx, HostService::class.java))
        }
    }
}
