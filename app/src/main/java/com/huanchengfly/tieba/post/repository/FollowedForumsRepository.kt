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
 */
object FollowedForumsRepository {
    private const val TAG = "FollowedForums"
    private val prefs = App.INSTANCE.appPreferences
    private val scope = CoroutineScope(Dispatchers.IO)

    private val cacheFlow = MutableStateFlow<Set<Long>?>(null)
    private val forumsCacheFlow = MutableStateFlow<List<FollowedForumInfo>?>(null)
    private val mutex = Mutex()

    /** 当前缓存（可能为 null = 尚未加载） */
    val current: Set<Long>?
        get() = cacheFlow.value

    /** 关注/取关后调用：置脏，下次 ensureLoaded 重新拉全量 */
    fun invalidate() {
        cacheFlow.value = null
        forumsCacheFlow.value = null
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
        prefs.followedForumIds = ids
        ids
    }

    /**
     * 获取已关注贴吧完整信息列表（按贴吧等级倒序排列，便于优先聚合高频/常逛贴吧）。
     */
    suspend fun ensureLoadedForums(forceRefresh: Boolean = false): List<FollowedForumInfo> = mutex.withLock {
        if (!forceRefresh) {
            forumsCacheFlow.value?.let { return it }
        }
        val forums = fetchAllForums()
        val ids = forums.map { it.id }.toSet()
        forumsCacheFlow.value = forums
        cacheFlow.value = ids
        if (ids.isNotEmpty()) {
            prefs.followedForumIds = ids
        }
        forums
    }

    /** 后台刷新缓存；失败静默（保留旧缓存） */
    private fun refreshAsync() {
        scope.launch {
            runCatching {
                val forums = fetchAllForums()
                val ids = forums.map { it.id }.toSet()
                forumsCacheFlow.value = forums
                cacheFlow.value = ids
                prefs.followedForumIds = ids
            }.onFailure { Log.w(TAG, "refresh followed forums failed", it) }
        }
    }

    /** 分页拉全关注吧完整列表 */
    private suspend fun fetchAllForums(): List<FollowedForumInfo> {
        val uid = AccountUtil.getUid() ?: return emptyList()
        val byId = LinkedHashMap<Long, FollowedForumInfo>()
        var page = 1
        while (true) {
            val bean = TiebaApi.getInstance().userLikeForumFlow(uid, page).first()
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
