package com.huanchengfly.tieba.post.receivers

import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.huanchengfly.tieba.post.utils.TiebaUtil
import com.huanchengfly.tieba.post.utils.Util
import com.huanchengfly.tieba.post.utils.appPreferences
import java.util.Calendar

class BootCompleteSignReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (!context.appPreferences.autoSign) return

        when (action) {
            Intent.ACTION_BOOT_COMPLETED -> {
                val autoSignTimeStr = context.appPreferences.autoSignTime
                if (Util.getTimeInMillis(autoSignTimeStr) <= System.currentTimeMillis()) {
                    val signDay = context.appPreferences.signDay
                    if (signDay != Calendar.getInstance()[Calendar.DAY_OF_MONTH]) {
                        TiebaUtil.startSign(context)
                    }
                }
                TiebaUtil.initAutoSign(context)
            }
            Intent.ACTION_MY_PACKAGE_REPLACED,
            AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED -> {
                TiebaUtil.initAutoSign(context)
            }
        }
    }
}
