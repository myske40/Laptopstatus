package com.example.laptopstatus

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

internal object DeviceHistoryStore {
    private val lock = Any()

    fun append(context: Context, title: String, subtitle: String, iconRes: Int) {
        synchronized(lock) {
            val prefs = context.getSharedPreferences("connection", Context.MODE_PRIVATE)
            val existing = runCatching { JSONArray(prefs.getString("history", "[]")) }.getOrElse { JSONArray() }
            val updated = JSONArray().put(JSONObject().apply {
                put("title", title)
                put("subtitle", subtitle)
                put("time", SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()))
                put("iconRes", iconRes)
            })
            for (index in 0 until minOf(existing.length(), 19)) {
                existing.optJSONObject(index)?.let(updated::put)
            }
            prefs.edit().putString("history", updated.toString()).apply()
        }
    }
}
