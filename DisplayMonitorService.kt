package com.dexextend.app

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import android.view.Display
import androidx.core.app.NotificationCompat

/**
 * Os eventos de estado (ativo/inativo, display conectado/desconectado) são
 * propagados via sendBroadcast() comum (implicit broadcast dentro do próprio
 * app, filtrado pelo package no receiver), sem necessidade de dependências
 * extras como LocalBroadcastManager.
 */
class DisplayMonitorService : Service() {

    companion object {
        private const val TAG = "DexExtendService"
        private const val NOTIFICATION_ID = 1001

        const val ACTION_START = "com.dexextend.app.action.START"
        const val ACTION_STOP = "com.dexextend.app.action.STOP"
    }

    private lateinit var externalDisplayManager: ExternalDisplayManager
    private var presentation: DexExtendPresentation? = null

    override fun onCreate() {
        super.onCreate()
        externalDisplayManager = ExternalDisplayManager(this)
        externalDisplayManager.start(object : ExternalDisplayManager.Listener {
            override fun onExternalDisplayConnected(display: Display) {
                Log.i(TAG, "Display externo conectado: ${display.name}")
                broadcastDisplayState(connected = true, displayName = display.name)

                if (isActive) {
                    // Se DexExtend já estava ligado esperando o monitor, inicia agora
                    startPresentationOn(display)
                } else if (autoActivateOnHdmi) {
                    isActive = true
                    startPresentationOn(display)
                    broadcastActiveState(true)
                }
                updateNotification()
            }

            override fun onExternalDisplayDisconnected() {
                Log.i(TAG, "Display externo desconectado")
                stopPresentation()
                broadcastDisplayState(connected = false, displayName = null)
                updateNotification()
            }
        })
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                isActive = false
                stopPresentation()
                broadcastActiveState(false)
                stopForegroundCompat()
                stopSelf()
                return START_NOT_STICKY
            }
            else -> {
                startForeground(NOTIFICATION_ID, buildNotification())
                // Se já havia display conectado e o modo está ativo, exibe a Presentation
                if (isActive) {
                    externalDisplayManager.getConnectedDisplay()?.let { startPresentationOn(it) }
                }
            }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        stopPresentation()
        externalDisplayManager.stop()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    // ---- Lógica principal --------------------------------------------------

    private fun startPresentationOn(display: Display) {
        if (presentation?.display?.displayId == display.displayId) return
        stopPresentation()

        with(Prefs) {
            val preferHighRefresh = useHighRefreshRatePref()
            val mode = externalDisplayManager.pickBestDisplayMode(display, preferHighRefresh)
            presentation = DexExtendPresentation(this@DisplayMonitorService, display, mode).also {
                it.show()
            }
        }
    }

    private fun stopPresentation() {
        presentation?.dismiss()
        presentation = null
    }

    // Pequenos wrappers para acessar as extensions de Prefs.kt sem import ambíguo
    private var isActive: Boolean
        get() = with(Prefs) { this@DisplayMonitorService.isActive }
        set(value) = with(Prefs) { this@DisplayMonitorService.isActive = value }

    private val autoActivateOnHdmi: Boolean
        get() = with(Prefs) { this@DisplayMonitorService.autoActivateOnHdmi }

    private fun useHighRefreshRatePref(): Boolean =
        with(Prefs) { this@DisplayMonitorService.useHighestRefreshRate }

    // ---- Notificação --------------------------------------------------------

    private fun buildNotification(): Notification {
        val connected = externalDisplayManager.getConnectedDisplay() != null
        val title = if (connected && isActive)
            getString(R.string.notif_title_active) else getString(R.string.notif_title_waiting)
        val text = if (connected && isActive)
            getString(R.string.notif_text_active) else getString(R.string.notif_text_waiting)

        val stopIntent = Intent(this, DisplayMonitorService::class.java).apply { action = ACTION_STOP }
        val stopPendingIntent = PendingIntent.getService(
            this, 0, stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val openAppIntent = Intent(this, MainActivity::class.java)
        val openAppPendingIntent = PendingIntent.getActivity(
            this, 0, openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, DexExtendApp.NOTIFICATION_CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(text)
            .setSmallIcon(R.drawable.ic_tile_dexextend)
            .setContentIntent(openAppPendingIntent)
            .addAction(0, getString(R.string.notif_action_stop), stopPendingIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .build()
    }

    private fun updateNotification() {
        val manager = getSystemService(NOTIFICATION_SERVICE) as android.app.NotificationManager
        manager.notify(NOTIFICATION_ID, buildNotification())
    }

    private fun stopForegroundCompat() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }
    }

    // ---- Broadcasts internos (Tile / Activity ficam sincronizados) ---------

    private fun broadcastActiveState(active: Boolean) {
        val intent = Intent(DexExtendApp.ACTION_STATE_CHANGED)
            .putExtra(DexExtendApp.EXTRA_ACTIVE, active)
            .setPackage(packageName)
        sendBroadcast(intent)
        DexExtendTileService.requestTileUpdate(this)
    }

    private fun broadcastDisplayState(connected: Boolean, displayName: String?) {
        val intent = Intent(DexExtendApp.ACTION_DISPLAY_CHANGED)
            .putExtra(DexExtendApp.EXTRA_DISPLAY_CONNECTED, connected)
            .putExtra(DexExtendApp.EXTRA_DISPLAY_NAME, displayName)
            .setPackage(packageName)
        sendBroadcast(intent)
    }
}
