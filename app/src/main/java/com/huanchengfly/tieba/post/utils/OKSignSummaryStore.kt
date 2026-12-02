package com.huanchengfly.tieba.post.utils

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class OKSignSummary(
    val total: Int,
    val newlySigned: Int,
    val alreadySigned: Int,
    val retriedSuccess: Int,
    val failedForums: List<String>,
    val finishedAt: Long,
) {
    val failedCount: Int get() = failedForums.size

    fun formatBrief(): String {
        val base = "新签 $newlySigned · 已签 $alreadySigned · 失败 $failedCount"
        val retryNote = if (retriedSuccess > 0) "（重试挽回 $retriedSuccess 个）" else ""
        return if (failedForums.isNotEmpty()) {
            val preview = failedForums.take(3).joinToString("、")
            val more = if (failedForums.size > 3) " 等${failedForums.size}个" else ""
            "$base$retryNote\n失败贴吧：$preview$more"
        } else {
            "$base$retryNote"
        }
    }
}

/**
 * 持久化最近一次一键签到汇总。
 * 使用应用私有目录独立 JSON 文件（原子写入），避免 OKSignService 独立进程 (:oksign)
 * 与主进程之间 SharedPreferences 内存缓存不同步的问题。
 */
object OKSignSummaryStore {
    private const val FILE_NAME = "oksign_last_summary.json"
    private const val LEGACY_PREF_NAME = "tiebalite_oksign_summary"
    private const val KEY_LAST_SUMMARY = "last_summary_json"

    internal fun serialize(summary: OKSignSummary): String {
        val failedArr = JSONArray()
        summary.failedForums.forEach { failedArr.put(it) }
        return JSONObject().apply {
            put("total", summary.total)
            put("newlySigned", summary.newlySigned)
            put("alreadySigned", summary.alreadySigned)
            put("retriedSuccess", summary.retriedSuccess)
            put("failedForums", failedArr)
            put("finishedAt", summary.finishedAt)
        }.toString()
    }

    internal fun deserialize(raw: String?): OKSignSummary? {
        if (raw.isNullOrBlank()) return null
        return runCatching {
            val obj = JSONObject(raw)
            val arr = obj.optJSONArray("failedForums") ?: JSONArray()
            val failed = buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val item = arr.optString(i).trim()
                    if (item.isNotEmpty()) add(item)
                }
            }
            OKSignSummary(
                total = obj.optInt("total", 0),
                newlySigned = obj.optInt("newlySigned", 0),
                alreadySigned = obj.optInt("alreadySigned", 0),
                retriedSuccess = obj.optInt("retriedSuccess", 0),
                failedForums = failed,
                finishedAt = obj.optLong("finishedAt", 0L),
            )
        }.getOrNull()
    }

    fun save(context: Context, summary: OKSignSummary) {
        val json = serialize(summary)
        runCatching {
            val target = File(context.filesDir, FILE_NAME)
            val tmp = File(context.filesDir, "$FILE_NAME.tmp")
            tmp.writeText(json, Charsets.UTF_8)
            if (!tmp.renameTo(target)) {
                target.writeText(json, Charsets.UTF_8)
                tmp.delete()
            }
        }
    }

    fun get(context: Context): OKSignSummary? {
        val fileRaw = runCatching {
            val target = File(context.filesDir, FILE_NAME)
            if (target.exists()) target.readText(Charsets.UTF_8) else null
        }.getOrNull()
        if (!fileRaw.isNullOrBlank()) {
            return deserialize(fileRaw)
        }
        val sp = context.getSharedPreferences(LEGACY_PREF_NAME, Context.MODE_PRIVATE)
        return deserialize(sp.getString(KEY_LAST_SUMMARY, null))
    }
}
