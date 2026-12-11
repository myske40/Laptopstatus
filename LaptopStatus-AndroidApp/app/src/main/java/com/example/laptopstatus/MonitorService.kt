package com.example.laptopstatus

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.Context
import android.content.pm.ServiceInfo
import android.content.pm.PackageManager
import android.net.wifi.WifiManager
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.media.AudioAttributes
import android.media.Ringtone
import android.media.RingtoneManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import androidx.core.app.Person
import org.json.JSONObject
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetSocketAddress
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

class MonitorService : Service() {
    private val scheduler = Executors.newSingleThreadScheduledExecutor()
    @Volatile private var lastMonitorNotificationText = ""
    @Volatile private var incomingCallRingtone: Ringtone? = null
    private var fullStatusCycle = 0
    private var lastDeviceStatus: JSONObject? = null
    private var lastDiscoveryAtMillis = 0L

    override fun onCreate() {
        super.onCreate()
        val prefs = getSharedPreferences("connection", MODE_PRIVATE)
        prefs.edit()
            .remove("appJokeMonitorAllowed")
            .remove("appJokeEnabled")
            .remove("pendingJokeEnable")
            .remove("jokeNotificationRequested")
            .remove("jokeApps")
            .remove("remoteJokeEnabled")
            .apply()
        NotificationManagerCompat.from(this).cancel(JOKE_NOTIFICATION_ID)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            getSystemService(NotificationManager::class.java).deleteNotificationChannel("laptop_app_jokes")
        createNotificationChannel()
        val serviceTypes = if (Build.VERSION.SDK_INT >= 34)
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        else ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE
        val monitorEnabled = prefs.getBoolean("backgroundMonitor", false)
        ServiceCompat.startForeground(this, MONITOR_NOTIFICATION_ID,
            monitoringNotification(if (monitorEnabled) "Menghubungkan ke laptop" else "Siaga untuk panggilan laptop",
                if (monitorEnabled) "Pemantauan laptop di latar belakang aktif." else "Panggilan masuk tetap dipantau saat perangkat terpasang."), serviceTypes)
        // Fetch lightweight call state every second; device metrics refresh less often.
        scheduler.scheduleWithFixedDelay(::checkLaptop, 0, 1, TimeUnit.SECONDS)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val prefs = getSharedPreferences("connection", MODE_PRIVATE)
        if (prefs.getString("address", "").isNullOrBlank() || prefs.getString("key", "").isNullOrBlank()) {
            stopSelf(startId)
            return START_NOT_STICKY
        }
        if (prefs.getBoolean("backgroundMonitor", false)) NotificationManagerCompat.from(this).notify(MONITOR_NOTIFICATION_ID,
            monitoringNotification("Menghubungkan ke laptop", "Pemantauan laptop di latar belakang aktif."))
        return START_STICKY
    }

    private fun checkLaptop() {
        val prefs = getSharedPreferences("connection", MODE_PRIVATE)
        val address = prefs.getString("address", "").orEmpty()
        val key = prefs.getString("key", "").orEmpty()
        if (address.isBlank() || key.isBlank()) return

        var online = false
        var name = prefs.getString("deviceName", "Laptop").orEmpty().ifBlank { "Laptop" }
        var status: JSONObject? = null
        try {
            val fingerprint = prefs.getString("fingerprint", "").orEmpty()
            var host = address
            val callState = try {
                requestCallState(host, key, fingerprint)
            } catch (_: Exception) {
                val now = android.os.SystemClock.elapsedRealtime()
                if (now - lastDiscoveryAtMillis < 30_000L) throw IllegalStateException("Laptop belum terjangkau.")
                lastDiscoveryAtMillis = now
                val lan = discoverPairedLaptopOnLan(prefs.getString("activeDeviceId", "").orEmpty(), fingerprint)
                    ?: throw IllegalStateException("Laptop belum terjangkau melalui jaringan saat ini.")
                val recovered = requestCallState(lan, key, fingerprint)
                host = lan
                prefs.edit().putString("address", lan).apply()
                recovered
            }
            online = true
            val callId = callState.optString("id")
            val currentCallState = callState.optString("state", "idle")
            val caller = callState.optString("caller")
            recordCallHistoryTransition(prefs, callId, currentCallState, caller)
            if (++fullStatusCycle >= 5) {
                fullStatusCycle = 0
                if (!prefs.getBoolean("mainActivityVisible", false)) {
                    runCatching { requestStatus(host, key, fingerprint).second }.getOrNull()?.let { metrics ->
                        lastDeviceStatus = metrics
                        LaptopBatteryAlerts.checkAndNotify(this, metrics)
                    }
                }
            }
            status = lastDeviceStatus?.let { JSONObject(it.toString()) }
            status?.let { metrics ->
                    name = metrics.optString("deviceName", name)
                    updateAndroidJokeOverlay(prefs, metrics)
            }
            status = (status ?: JSONObject()).put("callId", callId)
                .put("callState", currentCallState).put("callCaller", caller).put("online", online)
            if (online && currentCallState == "ringing" && caller == "windows") {
                // Keep the native ringtone running from this foreground service
                // while the app is backgrounded too; the notification alone can
                // degrade to vibration on devices with customized call channels.
                startIncomingCallRingtone()
                postIncomingCall(callId, name)
            } else {
                stopIncomingCallRingtone()
                NotificationManagerCompat.from(this).cancel(INCOMING_CALL_NOTIFICATION_ID)
            }
        } catch (_: Exception) {
            online = false
            stopIncomingCallRingtone()
            NotificationManagerCompat.from(this).cancel(INCOMING_CALL_NOTIFICATION_ID)
        }

        if (prefs.getBoolean("backgroundMonitor", false))
            postMonitoringStatus(name, online, status)

        val hadSample = prefs.getBoolean("monitorHasSample", false)
        val wasOnline = prefs.getBoolean("monitorWasOnline", false)
        prefs.edit().putBoolean("monitorWasOnline", online).putBoolean("monitorHasSample", true).apply()
        if (hadSample && online && !wasOnline) postLaptopOnline(name)
    }

    private fun requestStatus(host: String, token: String, fingerprint: String): Pair<String, JSONObject> {
        val result = PinnedTls.withConnection(host, 8765, "/api/status", "GET", token, fingerprint) { connection ->
            if (connection.responseCode != 200) throw IllegalStateException("Laptop menolak koneksi (${connection.responseCode}).")
            JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
        }
        return host to result
    }

    private fun recordCallHistoryTransition(prefs: android.content.SharedPreferences, callId: String, state: String, caller: String) {
        val previousState = prefs.getString("historyCallState", "idle").orEmpty()
        val previousId = prefs.getString("historyCallId", "").orEmpty()
        val previousCaller = prefs.getString("historyCallCaller", "").orEmpty()
        if (state == "ringing" && callId.isNotBlank() && (previousState != "ringing" || previousId != callId)) {
            if (caller == "windows") {
                DeviceHistoryStore.append(this, "Panggilan masuk dari laptop", "Panggilan suara masuk ke Android.", R.drawable.ic_clock)
            }
        } else if (previousState == "ringing" && state == "idle" && previousCaller == "android" && previousId.isNotBlank()) {
            val localAction = prefs.getString("localCallClosingAction", "").orEmpty()
            val localActionId = prefs.getString("localCallClosingId", "").orEmpty()
            val localActionAt = prefs.getLong("localCallClosingAt", 0L)
            val closedLocally = localActionId == previousId && localAction in setOf("decline", "end") &&
                System.currentTimeMillis() - localActionAt < 30_000L
            if (!closedLocally) {
                DeviceHistoryStore.append(this, "Panggilan keluar tidak terjawab", "Panggilan Android ke laptop ditolak atau tidak dijawab.", R.drawable.ic_error)
            }
        }
        val retainedCaller = caller.ifBlank { previousCaller }
        if (state != previousState || callId != previousId || retainedCaller != previousCaller) {
            prefs.edit()
                .putString("historyCallState", state)
                .putString("historyCallId", callId)
                .putString("historyCallCaller", retainedCaller)
                .putString("lastObservedCallCaller", retainedCaller)
                .apply()
        }
    }

    private fun requestCallState(host: String, token: String, fingerprint: String): JSONObject =
        PinnedTls.withConnection(host, 8765, "/api/call?action=state", "GET", token, fingerprint) { connection ->
            if (connection.responseCode != 200) throw IllegalStateException("Laptop belum merespons status panggilan.")
            JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
        }

    private fun updateAndroidJokeOverlay(prefs: android.content.SharedPreferences, status: JSONObject) {
        val active = status.optBoolean("jokeActive", false)
        val remoteEnabled = status.optBoolean("androidJokeNotificationEnabled", false)
        if (!active) {
            prefs.edit()
                .putBoolean("androidJokeOverlayHandledForActive", false)
                .putBoolean("androidJokeOverlayPermissionNotified", false)
                .apply()
            AndroidJokeOverlay.dismiss()
            NotificationManagerCompat.from(this).cancel(JOKE_OVERLAY_PERMISSION_NOTIFICATION_ID)
            return
        }
        if (!remoteEnabled || !prefs.getBoolean("androidJokeOverlayEnabled", false)) {
            AndroidJokeOverlay.dismiss()
            return
        }
        if (prefs.getBoolean("mainActivityVisible", false) ||
            prefs.getBoolean("androidJokeOverlayHandledForActive", false)) return

        if (!Settings.canDrawOverlays(this)) {
            if (!prefs.getBoolean("androidJokeOverlayPermissionNotified", false)) {
                postOverlayPermissionNotification()
                prefs.edit().putBoolean("androidJokeOverlayPermissionNotified", true).apply()
            }
            prefs.edit().putBoolean("androidJokeOverlayHandledForActive", true).apply()
            return
        }

        prefs.edit()
            .putBoolean("androidJokeOverlayHandledForActive", true)
            .putBoolean("androidJokeOverlayPermissionNotified", false)
            .apply()
        AndroidJokeOverlay.show(this, status)
    }

    private fun postOverlayPermissionNotification() {
        val manager = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            manager.getNotificationChannel(JOKE_OVERLAY_CHANNEL_ID) == null) {
            manager.createNotificationChannel(NotificationChannel(
                JOKE_OVERLAY_CHANNEL_ID,
                "Izin Mode Joke Android",
                NotificationManager.IMPORTANCE_HIGH
            ).apply { description = "Petunjuk izin untuk menampilkan Mode Joke di atas aplikasi lain." })
        }
        val intent = Intent(this, MainActivity::class.java)
            .putExtra(EXTRA_OPEN_JOKE_OVERLAY_PERMISSION, true)
            .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val pendingIntent = PendingIntent.getActivity(
            this,
            JOKE_OVERLAY_PERMISSION_NOTIFICATION_ID,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(this, JOKE_OVERLAY_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_laptop)
            .setContentTitle("Mode Joke perlu izin overlay")
            .setContentText("Ketuk untuk mengizinkan simulasi tampil di atas aplikasi lain.")
            .setStyle(NotificationCompat.BigTextStyle().bigText(
                "Android meminta izin khusus agar simulasi singkat dapat tampil saat aplikasi lain dibuka."
            ))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
        runCatching { NotificationManagerCompat.from(this).notify(JOKE_OVERLAY_PERMISSION_NOTIFICATION_ID, notification) }
    }

    private fun discoverPairedLaptopOnLan(deviceId: String, fingerprint: String): String? {
        val wifi = applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager ?: return null
        val lock = wifi.createMulticastLock("LaptopStatusBackgroundDiscovery").apply { setReferenceCounted(false); acquire() }
        try {
            DatagramSocket(null).use { socket ->
                socket.reuseAddress = true
                socket.bind(InetSocketAddress(8766))
                socket.soTimeout = 900
                val dataBuffer = ByteArray(2048)
                val deadline = System.nanoTime() + 4_000_000_000L
                while (System.nanoTime() < deadline) {
                    try {
                        val packet = DatagramPacket(dataBuffer, dataBuffer.size)
                        socket.receive(packet)
                        val announcement = JSONObject(String(packet.data, packet.offset, packet.length, StandardCharsets.UTF_8))
                        if (announcement.optString("service") != "LaptopStatus") continue
                        if (deviceId.isNotBlank() && announcement.optString("deviceId") != deviceId) continue
                        val candidateFingerprint = announcement.optString("fingerprint").filter(Char::isLetterOrDigit).uppercase(Locale.ROOT)
                        if (candidateFingerprint != fingerprint.filter(Char::isLetterOrDigit).uppercase(Locale.ROOT)) continue
                        val candidate = packet.address.hostAddress?.substringBefore('%') ?: continue
                        if (candidate != prefsAddress()) return candidate
                    } catch (_: java.net.SocketTimeoutException) { }
                    catch (_: org.json.JSONException) { }
                }
            }
        } catch (_: Exception) { }
        finally { if (lock.isHeld) lock.release() }
        return null
    }

    private fun prefsAddress(): String = getSharedPreferences("connection", MODE_PRIVATE).getString("address", "").orEmpty()

    private fun postLaptopOnline(name: String) {
        val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        val notification = NotificationCompat.Builder(this, EVENT_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_laptop)
            .setContentTitle("Laptop menyala")
            .setContentText("$name terhubung kembali • $time")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        try { NotificationManagerCompat.from(this).notify(4102, notification) }
        catch (_: SecurityException) { }
    }

    private fun postIncomingCall(callId: String, name: String) {
        if (callId.isBlank() || (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)) return
        val prefs = getSharedPreferences("connection", MODE_PRIVATE)
        if (prefs.getBoolean("mainActivityVisible", false)) {
            NotificationManagerCompat.from(this).cancel(INCOMING_CALL_NOTIFICATION_ID)
            return
        }
        val show = Intent(this, MainActivity::class.java).setAction(ACTION_SHOW_CALL).putExtra(EXTRA_CALL_ID, callId)
            .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val answer = Intent(this, MainActivity::class.java).setAction(ACTION_ANSWER_CALL).putExtra(EXTRA_CALL_ID, callId)
            .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val decline = Intent(this, MainActivity::class.java).setAction(ACTION_DECLINE_CALL).putExtra(EXTRA_CALL_ID, callId)
            .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val showIntent = PendingIntent.getActivity(this, 4209, show, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val answerIntent = PendingIntent.getActivity(this, 4210, answer, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val declineIntent = PendingIntent.getActivity(this, 4211, decline, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val person = Person.Builder().setName(name).setImportant(true).build()
        val builder = NotificationCompat.Builder(this, CALL_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_laptop)
            .setContentTitle("Panggilan masuk")
            .setContentText("$name ingin berbicara")
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setAutoCancel(false)
            .setOnlyAlertOnce(true)
            .setContentIntent(showIntent)
            .setFullScreenIntent(showIntent, true)
        if (Build.VERSION.SDK_INT >= 31) builder.setStyle(NotificationCompat.CallStyle.forIncomingCall(person, declineIntent, answerIntent))
        runCatching { NotificationManagerCompat.from(this).notify(INCOMING_CALL_NOTIFICATION_ID, builder.build()) }
    }

    private fun startIncomingCallRingtone() {
        val current = incomingCallRingtone
        if (current?.isPlaying == true) return
        stopIncomingCallRingtone()
        val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE) ?: return
        runCatching {
            RingtoneManager.getRingtone(this, uri)?.also { ringtone ->
                ringtone.audioAttributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                if (Build.VERSION.SDK_INT >= 28) ringtone.isLooping = true
                incomingCallRingtone = ringtone
                ringtone.play()
            }
        }
    }

    private fun stopIncomingCallRingtone() {
        runCatching { incomingCallRingtone?.stop() }
        incomingCallRingtone = null
    }

    private fun postMonitoringStatus(name: String, online: Boolean, status: JSONObject?) {
        val metrics = buildList {
            status?.optDouble("cpuPercent", Double.NaN)?.takeIf { it.isFinite() && it in 0.0..100.0 }
                ?.let { add("CPU ${it.toInt()}%") }
            status?.optDouble("ramPercent", Double.NaN)?.takeIf { it.isFinite() && it in 0.0..100.0 }
                ?.let { add("RAM ${it.toInt()}%") }
            if (status != null && !status.isNull("batteryPercent")) {
                val battery = status.optInt("batteryPercent", -1)
                if (battery in 0..100) add("Baterai $battery%")
            }
        }
        val title = if (online) "$name terhubung" else "$name tidak terjangkau"
        val details = if (online && metrics.isNotEmpty()) metrics.joinToString("  ·  ")
            else if (online) "Laptop aktif · menunggu data sensor"
            else "Pemeriksaan otomatis berjalan di latar belakang"
        val signature = "$title\n$details"
        if (signature == lastMonitorNotificationText) return
        lastMonitorNotificationText = signature
        runCatching {
            NotificationManagerCompat.from(this).notify(MONITOR_NOTIFICATION_ID, monitoringNotification(title, details))
        }
    }

    private fun monitoringNotification(title: String, details: String): Notification {
        val openAppIntent = Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val contentIntent = PendingIntent.getActivity(
            this,
            MONITOR_NOTIFICATION_ID,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, MONITOR_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_laptop)
            .setContentTitle(title)
            .setContentText(details)
            .setStyle(NotificationCompat.BigTextStyle().bigText(details))
            .setContentIntent(contentIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(NotificationChannel(MONITOR_CHANNEL_ID, "Pemantauan laptop", NotificationManager.IMPORTANCE_LOW).apply {
                description = "Pemberitahuan layanan pemantauan koneksi laptop"
            })
            manager.createNotificationChannel(NotificationChannel(EVENT_CHANNEL_ID, "Status laptop", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Status koneksi, pemantauan, dan peringatan baterai laptop"
            })
            manager.createNotificationChannel(NotificationChannel(CALL_CHANNEL_ID, "Panggilan Laptop Status", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Panggilan suara masuk dari Laptop Status"
                // RingtoneManager is played directly by the foreground service,
                // so keep the notification channel silent and avoid double ringing.
                setSound(null, null)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            })
        }
    }

    override fun onDestroy() {
        scheduler.shutdownNow()
        stopIncomingCallRingtone()
        AndroidJokeOverlay.dismiss()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val MONITOR_NOTIFICATION_ID = 4100
        private const val MONITOR_CHANNEL_ID = "laptop_monitor"
        private const val EVENT_CHANNEL_ID = "laptop_status_events"
        private const val JOKE_NOTIFICATION_ID = 4201
        private const val JOKE_OVERLAY_CHANNEL_ID = "android_joke_overlay_permission"
        private const val JOKE_OVERLAY_PERMISSION_NOTIFICATION_ID = 4204
        private const val CALL_CHANNEL_ID = "laptop_status_calls_v4"
        private const val INCOMING_CALL_NOTIFICATION_ID = 4210
        const val EXTRA_CALL_ID = "call_id"
        const val ACTION_ANSWER_CALL = "com.example.laptopstatus.action.ANSWER_CALL"
        const val ACTION_DECLINE_CALL = "com.example.laptopstatus.action.DECLINE_CALL"
        const val ACTION_SHOW_CALL = "com.example.laptopstatus.action.SHOW_CALL"
        const val EXTRA_OPEN_JOKE_OVERLAY_PERMISSION = "open_joke_overlay_permission"
    }
}
