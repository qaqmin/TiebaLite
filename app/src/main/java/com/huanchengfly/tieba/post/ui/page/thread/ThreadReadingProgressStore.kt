package com.huanchengfly.tieba.post.ui.page.thread

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class ReadingProgress(
    val threadId: Long,
    val floor: Int,
    val postId: Long,
    val updatedAt: Long,
)

/**
 * 长帖阅读进度本地记忆（轻量 SharedPreferences + LRU 最多保留 120 贴）。
 */
object ThreadReadingProgressStore {
    private const val PREF_NAME = "tiebalite_reading_progress"
    private const val KEY_RECORDS = "records_json"
    const val MIN_FLOOR_TO_SAVE = 3
    const val MAX_ENTRIES = 120

    internal fun serialize(records: List<ReadingProgress>): String {
        val arr = JSONArray()
        records.forEach { r ->
            arr.put(
                JSONObject().apply {
                    put("tid", r.threadId)
                    put("floor", r.floor)
                    put("pid", r.postId)
                    put("ts", r.updatedAt)
                }
            )
        }
        return arr.toString()
    }

    internal fun deserialize(raw: String?): List<ReadingProgress> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val tid = obj.optLong("tid", 0L)
                    val floor = obj.optInt("floor", 0)
                    val pid = obj.optLong("pid", 0L)
                    val ts = obj.optLong("ts", 0L)
                    if (tid > 0L && floor >= MIN_FLOOR_TO_SAVE) {
                        add(ReadingProgress(tid, floor, pid, ts))
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    internal fun upsert(
        existing: List<ReadingProgress>,
        entry: ReadingProgress,
        maxEntries: Int = MAX_ENTRIES,
    ): List<ReadingProgress> {
        if (entry.threadId <= 0L || entry.floor < MIN_FLOOR_TO_SAVE) return existing
        val filtered = existing.filterNot { it.threadId == entry.threadId }
        return (listOf(entry) + filtered)
            .sortedByDescending { it.updatedAt }
            .take(maxEntries)
    }

    fun save(context: Context, threadId: Long, floor: Int, postId: Long) {
        if (threadId <= 0L || floor < MIN_FLOOR_TO_SAVE) return
        val sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val current = deserialize(sp.getString(KEY_RECORDS, null))
        val updated = upsert(
            current,
            ReadingProgress(threadId, floor, postId, System.currentTimeMillis()),
        )
        sp.edit().putString(KEY_RECORDS, serialize(updated)).apply()
    }

    fun get(context: Context, threadId: Long): ReadingProgress? {
        if (threadId <= 0L) return null
        val sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return deserialize(sp.getString(KEY_RECORDS, null)).firstOrNull { it.threadId == threadId }
    }
}
