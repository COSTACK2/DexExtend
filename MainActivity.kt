package com.dexextend.app

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.dexextend.app.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var displayConnected = false
    private var displayName: String? = null

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* resultado ignorado: opcional */ }

    private val stateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                DexExtendApp.ACTION_STATE_CHANGED -> refreshUi()
                DexExtendApp.ACTION_DISPLAY_CHANGED -> {
                    displayConnected = intent.getBooleanExtra(DexExtendApp.EXTRA_DISPLAY_CONNECTED, false)
                    displayName = intent.getStringExtra(DexExtendApp.EXTRA_DISPLAY_NAME)
                    refreshUi()
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnToggle.setOnClickListener { onToggleClicked() }
        binding.btnSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
        binding.btnRestore.setOnClickListener { confirmRestore() }

        refreshUi()
        requestNotificationPermissionIfNeeded()

        // Se o usuário já deixou o monitoramento ligado, garante que o
        // serviço esteja de pé assim que o app é aberto.
        if (with(Prefs) { keepRunningInBackground }) {
            startMonitorServiceIfNeeded()
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        val filter = IntentFilter().apply {
            addAction(DexExtendApp.ACTION_STATE_CHANGED)
            addAction(DexExtendApp.ACTION_DISPLAY_CHANGED)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(stateReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(stateReceiver, filter)
        }
    }

    override fun onStop() {
        super.onStop()
        unregisterReceiver(stateReceiver)
    }

    private fun onToggleClicked() {
        val active = with(Prefs) { isActive }
        val newState = !active
        with(Prefs) { isActive = newState }

        val intent = Intent(this, DisplayMonitorService::class.java).setAction(
            if (newState) DisplayMonitorService.ACTION_START else DisplayMonitorService.ACTION_STOP
        )
        if (newState) startForegroundService(intent) else startService(intent)

        DexExtendTileService.requestTileUpdate(this)
        refreshUi()
    }

    private fun startMonitorServiceIfNeeded() {
        val intent = Intent(this, DisplayMonitorService::class.java).setAction(DisplayMonitorService.ACTION_START)
        startForegroundService(intent)
    }

    private fun confirmRestore() {
        AlertDialog.Builder(this)
            .setTitle(R.string.btn_restore_confirm_title)
            .setMessage(R.string.btn_restore_confirm_msg)
            .setNegativeButton(R.string.btn_cancel, null)
            .setPositiveButton(R.string.btn_confirm) { _, _ ->
                Prefs.restoreDefaults(this)
                DexExtendTileService.requestTileUpdate(this)
                refreshUi()
            }
            .show()
    }

    private fun refreshUi() {
        val active = with(Prefs) { isActive }

        binding.btnToggle.setBackgroundResource(
            if (active) R.drawable.bg_toggle_circle_active else R.drawable.bg_toggle_circle_inactive
        )
        binding.textToggleState.setText(
            if (active) R.string.toggle_label_on else R.string.toggle_label_off
        )

        binding.textDisplayStatus.text = when {
            active && displayConnected -> getString(
                R.string.status_display_active,
                with(Prefs) { displayMode.name.lowercase().replaceFirstChar { it.uppercase() } },
                displayName ?: ""
            )
            displayConnected -> getString(R.string.status_display_connected, displayName ?: "")
            else -> getString(R.string.status_no_display)
        }
    }
}
