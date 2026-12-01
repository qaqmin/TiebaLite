package com.huanchengfly.tieba.post.ui.page

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RoutesTest {

    @Test
    fun `route placeholders match canonical Routes Args constants`() {
        val validArgs = setOf(
            Routes.Args.THREAD_ID,
            Routes.Args.FORUM_ID,
            Routes.Args.FORUM_NAME,
            Routes.Args.POST_ID,
            Routes.Args.SUB_POST_ID,
            Routes.Args.SEE_LZ,
            Routes.Args.SORT_TYPE,
            Routes.Args.FROM,
            Routes.Args.THREAD_INFO,
            Routes.Args.SCROLL_TO_REPLY,
            Routes.Args.INITIAL_TAB,
            Routes.Args.UID,
            Routes.Args.TEXT,
            Routes.Args.INITIAL_URL,
            Routes.Args.REPLY_USER_ID,
            Routes.Args.REPLY_USER_NAME,
            Routes.Args.REPLY_USER_PORTRAIT,
            Routes.Args.ANCHOR,
            Routes.Args.TBS,
            "query",
            "tab",
        )
        val parameterizedRoutes = listOf(
            Routes.THREAD,
            Routes.FORUM,
            Routes.NOTIFICATIONS,
            Routes.SEARCH,
            Routes.FORUM_DETAIL,
            Routes.FORUM_RULE,
            Routes.FORUM_SEARCH_POST,
            Routes.USER_PROFILE,
            Routes.SUB_POSTS,
            Routes.SUB_POSTS_SHEET,
            Routes.REPLY,
            Routes.WEBVIEW,
            Routes.COPY_DIALOG,
        )
        val placeholderRegex = Regex("""\{([^}]+)\}""")
        parameterizedRoutes.forEach { route ->
            val names = placeholderRegex.findAll(route).map { it.groupValues[1] }.toList()
            assertTrue("Expected placeholders in $route", names.isNotEmpty())
            names.forEach { arg ->
                assertTrue("Unknown placeholder '$arg' in route '$route'", arg in validArgs)
            }
        }
    }

    @Test
    fun `static route prefixes are unique`() {
        val allRoutes = listOf(
            Routes.MAIN, Routes.THREAD, Routes.FORUM, Routes.NOTIFICATIONS, Routes.HISTORY,
            Routes.SEARCH, Routes.THREAD_STORE, Routes.FORUM_DETAIL, Routes.FORUM_RULE,
            Routes.FORUM_SEARCH_POST, Routes.USER_PROFILE, Routes.SUB_POSTS, Routes.SUB_POSTS_SHEET,
            Routes.REPLY, Routes.SETTINGS, Routes.BLOCK_SETTINGS, Routes.BLOCK_LIST, Routes.ABOUT,
            Routes.DRAFT, Routes.LOG, Routes.HABIT, Routes.MORE_SETTINGS, Routes.APP_THEME,
            Routes.ACCOUNT, Routes.OKSIGN, Routes.CUSTOM, Routes.WEBVIEW, Routes.LOGIN,
            Routes.HOT_TOPIC_LIST, Routes.HOT_PAGE, Routes.MONET_TEST, Routes.COPY_DIALOG,
        )
        val basePaths = allRoutes.map { it.substringBefore("?").substringBefore("/{") }
        assertEquals(allRoutes.size, basePaths.toSet().size)
    }
}
