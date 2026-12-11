package com.example.laptopstatus

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat

class CallForegroundService : Service(), SensorEventListener {
    private var audioManager: AudioManager? = null
    private var oldMode = AudioManager.MODE_NORMAL
    private var sensorManager: SensorManager? = null
    private var proximityWakeLock: PowerManager.WakeLock? = null

    override fun onCreate() {
        super.onCreate()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Panggilan aktif", NotificationManager.IMPORTANCE_LOW).apply {
                    description = "Mempertahankan audio panggilan Laptop Status saat aplikasi berada di latar belakang"
                }
            )
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf(startId)
            return START_NOT_STICKY
        }
        val name = intent?.getStringExtra(EXTRA_PEER_NAME).orEmpty().ifBlank { "Laptop" }
        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        oldMode = audioManager?.mode ?: AudioManager.MODE_NORMAL
        audioManager?.mode = AudioManager.MODE_IN_COMMUNICATION
        routeToEarpiece()
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        sensorManager?.getDefaultSensor(Sensor.TYPE_PROXIMITY)?.let {
            sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
            val power = getSystemService(Context.POWER_SERVICE) as PowerManager
            if (power.isWakeLockLevelSupported(PowerManager.PROXIMITY_SCREEN_OFF_WAKE_LOCK))
                proximityWakeLock = power.newWakeLock(PowerManager.PROXIMITY_SCREEN_OFF_WAKE_LOCK, "$packageName:call-proximity")
        }
        val notification: Notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_laptop)
            .setContentTitle("Panggilan Laptop Status aktif")
            .setContentText("Berbicara dengan $name")
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
        val type = if (Build.VERSION.SDK_INT >= 29) ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE else 0
        ServiceCompat.startForeground(this, NOTIFICATION_ID, notification, type)
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        sensorManager?.unregisterListener(this)
        proximityWakeLock?.let { if (it.isHeld) it.release() }
        proximityWakeLock = null
        if (Build.VERSION.SDK_INT >= 31) audioManager?.clearCommunicationDevice()
        audioManager?.mode = oldMode
        audioManager = null
        sensorManager = null
        super.onDestroy()
    }

    override fun onSensorChanged(event: SensorEvent?) {
        val sensor = event?.sensor ?: return
        if (sensor.type != Sensor.TYPE_PROXIMITY || event.values.isEmpty()) return
        val near = event.values[0] < sensor.maximumRange
        if (near) proximityWakeLock?.let { if (!it.isHeld) runCatching { it.acquire() } }
        else proximityWakeLock?.let { if (it.isHeld) it.release() }
        // Keep voice routed to the private earpiece; never switch to loudspeaker on proximity changes.
        routeToEarpiece()
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private fun routeToEarpiece() {
        val manager = audioManager ?: return
        if (Build.VERSION.SDK_INT >= 31) {
            val earpiece = manager.availableCommunicationDevices.firstOrNull { it.type == AudioDeviceInfo.TYPE_BUILTIN_EARPIECE }
            if (earpiece != null) manager.setCommunicationDevice(earpiece)
        } else {
            @Suppress("DEPRECATION")
            run { manager.isSpeakerphoneOn = false }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_STOP = "com.example.laptopstatus.action.STOP_CALL_SERVICE"
        const val EXTRA_PEER_NAME = "call_peer_name"
        private const val CHANNEL_ID = "laptop_status_call_active"
        private const val NOTIFICATION_ID = 4212
    }
}
