package com.huanchengfly.tieba.post.repository

import android.util.Log
import com.huanchengfly.tieba.post.App
import com.huanchengfly.tieba.post.api.TiebaApi
import com.huanchengfly.tieba.post.utils.AccountUtil
import com.huanchengfly.tieba.post.utils.appPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull

data class FollowedForumInfo(
    val id: Long,
    val name: String,
    val level: Int = 0,
)

/**
 * 已关注吧列表仓库。
 *
 * 数据来源：userLikeForum 分页接口（官方「关注的吧」列表）。
 * 同时提供 forumId 集合（供推荐流过滤）与按等级排序的吧信息列表（供「动态 → 关注」聚合流）。
 * 带 10 分钟内存 TTL，下拉刷新时优先秒返缓存并在后台静默更新，避免每次下拉串行翻页卡顿。
 */
object FollowedForumsRepository {
    private const val TAG = "FollowedForums"
    private const val CACHE_TTL_MS = 10 * 60 * 1000L
    private const val PAGE_TIMEOUT_MS = 4_000L

    private val prefs = App.INSTANCE.appPreferences
    private val scope = CoroutineScope(Dispatchers.IO)

    private val cacheFlow = MutableStateFlow<Set<Long>?>(null)
    private val forumsCacheFlow = MutableStateFlow<List<FollowedForumInfo>?>(null)
    @Volatile
    private var lastFetchTimeMs: Long = 0L
    private val mutex = Mutex()

    /** 当前缓存（可能为 null = 尚未加载） */
    val current: Set<Long>?
        get() = cacheFlow.value

    /** 关注/取关后调用：置脏，下次 ensureLoaded 重新拉全量 */
    fun invalidate() {
        cacheFlow.value = null
        forumsCacheFlow.value = null
        lastFetchTimeMs = 0L
    }

    /**
     * 确保拿到关注吧 ID 集合。缓存有效直接返回；否则先读 DataStore 落底，
     * 再异步刷新（首次无缓存时挂起等待网络结果）。
     */
    suspend fun ensureLoaded(): Set<Long> = mutex.withLock {
        cacheFlow.value?.let { return it }

        val persisted = prefs.followedForumIds
        if (persisted != null) {
            cacheFlow.value = persisted
            refreshAsync()
            return persisted
        }
        val forums = fetchAllForums()
        val ids = forums.map { it.id }.toSet()
        forumsCacheFlow.value = forums
        cacheFlow.value = ids
        lastFetchTimeMs = System.currentTimeMillis()
        if (ids.isNotEmpty()) {
            prefs.followedForumIds = ids
        }
        ids
    }

    /**
     * 获取已关注贴吧完整信息列表（按贴吧等级倒序排列，便于优先聚合高频/常逛贴吧）。
     * 命中缓存时直接秒返；若 forceRefresh 且距上次同步超过 30 秒，则在后台静默刷新不阻塞当前 UI。
     */
    suspend fun ensureLoadedForums(forceRefresh: Boolean = false): List<FollowedForumInfo> {
        val cached = forumsCacheFlow.value
        val now = System.currentTimeMillis()
        if (!cached.isNullOrEmpty()) {
            val expired = (now - lastFetchTimeMs) >= CACHE_TTL_MS
            if (expired || (forceRefresh && (now - lastFetchTimeMs) >= 30_000L)) {
                refreshAsync()
            }
            return cached
        }
        return mutex.withLock {
            forumsCacheFlow.value?.takeIf { it.isNotEmpty() }?.let { return it }
            val forums = fetchAllForums()
            val ids = forums.map { it.id }.toSet()
            forumsCacheFlow.value = forums
            cacheFlow.value = ids
            lastFetchTimeMs = System.currentTimeMillis()
            if (ids.isNotEmpty()) {
                prefs.followedForumIds = ids
            }
            forums
        }
    }

    /** 后台刷新缓存；失败静默（保留旧缓存） */
    private fun refreshAsync() {
        scope.launch {
            runCatching {
                val forums = fetchAllForums()
                if (forums.isNotEmpty()) {
                    val ids = forums.map { it.id }.toSet()
                    forumsCacheFlow.value = forums
                    cacheFlow.value = ids
                    lastFetchTimeMs = System.currentTimeMillis()
                    prefs.followedForumIds = ids
                }
            }.onFailure { Log.w(TAG, "refresh followed forums failed", it) }
        }
    }

    /** 分页拉全关注吧完整列表（带单页超时保护） */
    private suspend fun fetchAllForums(): List<FollowedForumInfo> {
        val uid = AccountUtil.getUid() ?: return emptyList()
        val byId = LinkedHashMap<Long, FollowedForumInfo>()
        var page = 1
        while (true) {
            val bean = withTimeoutOrNull(PAGE_TIMEOUT_MS) {
                TiebaApi.getInstance().userLikeForumFlow(uid, page).first()
            } ?: break
            val allItems = bean.forumList.forumList + bean.commonForumList.forumList
            allItems.forEach { item ->
                val id = item.id.toLongOrNull() ?: return@forEach
                val name = item.name?.takeIf { it.isNotBlank() } ?: return@forEach
                val level = item.levelId?.toIntOrNull() ?: 0
                val existing = byId[id]
                if (existing == null || level > existing.level) {
                    byId[id] = FollowedForumInfo(id = id, name = name, level = level)
                }
            }
            if (bean.hasMore == "1" && page < 50) page++ else break
        }
        val sorted = byId.values.sortedByDescending { it.level }
        Log.i(TAG, "fetched followed forums: ${sorted.size} forums")
        return sorted
    }
}
