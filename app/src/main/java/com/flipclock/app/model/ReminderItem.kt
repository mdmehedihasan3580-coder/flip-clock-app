package com.flipclock.app.model

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

data class ReminderItem(
    val id: String,
    val title: String,
    val triggerAtMs: Long,
    val enabled: Boolean = true,
    val createdAtMs: Long = System.currentTimeMillis()
)

class ReminderRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("flip_clock_reminders", Context.MODE_PRIVATE)

    fun load(): List<ReminderItem> {
        val raw = prefs.getString("items", null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val id = obj.optString("id", "")
                    val title = obj.optString("title", "")
                    val triggerAtMs = obj.optLong("triggerAtMs", -1L)
                    if (id.isNotBlank() && triggerAtMs > 0L) {
                        add(
                            ReminderItem(
                                id = id,
                                title = title.ifBlank { "Reminder" },
                                triggerAtMs = triggerAtMs,
                                enabled = obj.optBoolean("enabled", true),
                                createdAtMs = obj.optLong("createdAtMs", triggerAtMs)
                            )
                        )
                    }
                }
            }.sortedBy { it.triggerAtMs }
        }.getOrDefault(emptyList())
    }

    fun save(items: List<ReminderItem>) {
        val array = JSONArray()
        items.forEach { item ->
            array.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("title", item.title)
                    put("triggerAtMs", item.triggerAtMs)
                    put("enabled", item.enabled)
                    put("createdAtMs", item.createdAtMs)
                }
            )
        }
        prefs.edit().putString("items", array.toString()).apply()
    }
}
