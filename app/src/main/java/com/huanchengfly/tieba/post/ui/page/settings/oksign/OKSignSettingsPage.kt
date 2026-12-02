package com.huanchengfly.tieba.post.ui.page.settings.oksign

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.AlertDialog
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.BatteryAlert
import androidx.compose.material.icons.outlined.BrowseGallery
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.OfflinePin
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.WatchLater
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.navigation.NavHostController
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.dataStore
import com.huanchengfly.tieba.post.ui.common.prefs.PrefsScreen
import com.huanchengfly.tieba.post.ui.common.prefs.depend
import com.huanchengfly.tieba.post.ui.common.prefs.widgets.SwitchPref
import com.huanchengfly.tieba.post.ui.common.prefs.widgets.TextPref
import com.huanchengfly.tieba.post.ui.common.prefs.widgets.TimePickerPerf
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.page.settings.LeadingIcon
import com.huanchengfly.tieba.post.ui.widgets.compose.AvatarIcon
import com.huanchengfly.tieba.post.ui.widgets.compose.BackNavigationIcon
import com.huanchengfly.tieba.post.ui.widgets.compose.LocalSnackbarHostState
import com.huanchengfly.tieba.post.ui.widgets.compose.MyScaffold
import com.huanchengfly.tieba.post.ui.widgets.compose.Sizes
import com.huanchengfly.tieba.post.ui.widgets.compose.TitleCentredToolbar
import com.huanchengfly.tieba.post.utils.OKSignSummaryStore
import com.huanchengfly.tieba.post.utils.TiebaUtil
import com.huanchengfly.tieba.post.utils.isIgnoringBatteryOptimizations
import com.huanchengfly.tieba.post.utils.powerManager
import com.huanchengfly.tieba.post.utils.requestIgnoreBatteryOptimizations
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterialApi::class, ExperimentalComposeUiApi::class)
@Composable
fun OKSignSettingsPage(
    navigator: NavHostController,
) {
    val coroutineScope = rememberCoroutineScope()
    MyScaffold(
        backgroundColor = Color.Transparent,
        topBar = {
            TitleCentredToolbar(
                title = stringResource(id = R.string.title_oksign),
                navigationIcon = {
                    BackNavigationIcon(onBackPressed = { navigator.popBackStack() })
                }
            )
        },
    ) { paddingValues ->
        val context = LocalContext.current
        val lifecycleOwner = LocalLifecycleOwner.current
        val dataStore = context.dataStore
        val snackbarHostState = LocalSnackbarHostState.current
        var lastSummary by remember { mutableStateOf(OKSignSummaryStore.get(context)) }
        var exactAlarmGranted by remember { mutableStateOf(TiebaUtil.canScheduleExactAutoSign(context)) }
        var batteryIgnored by remember { mutableStateOf(context.isIgnoringBatteryOptimizations()) }
        var scheduleStatus by remember { mutableStateOf(TiebaUtil.initAutoSign(context)) }
        var showFailedDialog by remember { mutableStateOf(false) }

        DisposableEffect(lifecycleOwner) {
            val observer = LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    lastSummary = OKSignSummaryStore.get(context)
                    exactAlarmGranted = TiebaUtil.canScheduleExactAutoSign(context)
                    batteryIgnored = context.isIgnoringBatteryOptimizations()
                    scheduleStatus = TiebaUtil.initAutoSign(context)
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
            }
        }

        if (showFailedDialog && lastSummary != null) {
            val summary = lastSummary!!
            AlertDialog(
                onDismissRequest = { showFailedDialog = false },
                backgroundColor = ExtendedTheme.colors.windowBackground,
                title = {
                    Text(
                        text = "最近一次签到明细",
                        color = ExtendedTheme.colors.text,
                        fontWeight = FontWeight.Bold,
                    )
                },
                text = {
                    val detail = buildString {
                        appendLine("总计：${summary.total} 个贴吧")
                        appendLine("本次新签：${summary.newlySigned} 个")
                        appendLine("今日已签：${summary.alreadySigned} 个")
                        if (summary.retriedSuccess > 0) {
                            appendLine("自动重试挽回：${summary.retriedSuccess} 个")
                        }
                        appendLine("失败：${summary.failedCount} 个")
                        if (summary.failedForums.isNotEmpty()) {
                            appendLine()
                            append("失败列表：")
                            append(summary.failedForums.joinToString("、"))
                        }
                    }
                    Text(text = detail, color = ExtendedTheme.colors.textSecondary, fontSize = 13.sp)
                },
                confirmButton = {
                    TextButton(onClick = { showFailedDialog = false }) {
                        Text("关闭", color = ExtendedTheme.colors.primary)
                    }
                },
            )
        }
        PrefsScreen(
            dataStore = dataStore,
            dividerThickness = 0.dp,
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize(),
        ) {
            prefsItem {
                val timeLabel = remember(lastSummary) {
                    lastSummary?.finishedAt?.takeIf { it > 0L }?.let {
                        SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(Date(it))
                    }
                }
                TextPref(
                    leadingIcon = {
                        LeadingIcon {
                            AvatarIcon(
                                icon = Icons.Outlined.FactCheck,
                                size = Sizes.Small,
                                contentDescription = null,
                            )
                        }
                    },
                    enabled = lastSummary != null,
                    title = if (timeLabel != null) "最近签到汇总（$timeLabel）" else "最近签到汇总",
                    summary = lastSummary?.formatBrief() ?: "暂无签到记录，运行一次一键签到后展示明细",
                    onClick = {
                        if (lastSummary != null) showFailedDialog = true
                    },
                )
            }
            prefsItem {
                SwitchPref(
                    leadingIcon = {
                        LeadingIcon {
                            AvatarIcon(
                                icon = Icons.Outlined.BrowseGallery,
                                size = Sizes.Small,
                                contentDescription = null,
                            )
                        }
                    },
                    key = "oksign_slow_mode",
                    title = stringResource(id = R.string.title_oksign_slow_mode),
                    defaultChecked = true,
                    summaryOn = stringResource(id = R.string.summary_oksign_slow_mode_on),
                    summaryOff = stringResource(id = R.string.summary_oksign_slow_mode),
                )
            }
            prefsItem {
                SwitchPref(
                    leadingIcon = {
                        LeadingIcon {
                            AvatarIcon(
                                icon = Icons.Outlined.Speed,
                                size = Sizes.Small,
                                contentDescription = null,
                            )
                        }
                    },
                    key = "oksign_use_official_oksign",
                    title = stringResource(id = R.string.title_oksign_use_official_oksign),
                    defaultChecked = true,
                    summary = stringResource(id = R.string.summary_oksign_use_official_oksign),
                )
            }
            prefsItem {
                val nextSummary = remember(scheduleStatus) {
                    val ts = scheduleStatus.nextTriggerMillis
                    if (scheduleStatus.enabled && ts != null) {
                        val fmt = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(Date(ts))
                        val mode = if (scheduleStatus.exact) "精确闹钟" else "节能调度"
                        "已排期：下次 $fmt（$mode）"
                    } else {
                        null
                    }
                }
                SwitchPref(
                    leadingIcon = {
                        LeadingIcon {
                            AvatarIcon(
                                icon = Icons.Outlined.OfflinePin,
                                size = Sizes.Small,
                                contentDescription = null,
                            )
                        }
                    },
                    key = "auto_sign",
                    title = stringResource(id = R.string.title_auto_sign),
                    defaultChecked = false,
                    onCheckedChange = { checked ->
                        scheduleStatus = TiebaUtil.initAutoSign(context, enabledOverride = checked)
                    },
                    summaryOn = nextSummary ?: stringResource(id = R.string.summary_auto_sign_on),
                    summaryOff = stringResource(id = R.string.summary_auto_sign),
                )
            }
            prefsItem {
                TimePickerPerf(
                    leadingIcon = {
                        LeadingIcon {
                            AvatarIcon(
                                icon = Icons.Outlined.WatchLater,
                                size = Sizes.Small,
                                contentDescription = null,
                            )
                        }
                    },
                    key = "auto_sign_time",
                    title = stringResource(id = R.string.title_auto_sign_time),
                    defaultValue = "09:00",
                    onValueSaved = { newTime ->
                        scheduleStatus = TiebaUtil.initAutoSign(
                            context,
                            enabledOverride = true,
                            timeStrOverride = newTime,
                        )
                    },
                    summary = { stringResource(id = R.string.summary_auto_sign_time, it) },
                    dialogTitle = stringResource(id = R.string.title_auto_sign_time),
                    enabled = depend(key = "auto_sign")
                )
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                prefsItem {
                    TextPref(
                        leadingIcon = {
                            LeadingIcon {
                                AvatarIcon(
                                    icon = Icons.Outlined.Alarm,
                                    size = Sizes.Small,
                                    contentDescription = null,
                                )
                            }
                        },
                        title = "闹钟与提醒权限",
                        enabled = !exactAlarmGranted,
                        summary = if (exactAlarmGranted) {
                            "已授权，定时签到将按设定时间准时触发"
                        } else {
                            "未授权（当前自动降级为系统节能调度，可能延迟数分钟）；点此前往开启"
                        },
                        onClick = {
                            if (!exactAlarmGranted) {
                                TiebaUtil.openExactAlarmSettings(context)
                            }
                        }
                    )
                }
            }
            prefsItem {
                TextPref(
                    leadingIcon = {
                        LeadingIcon {
                            AvatarIcon(
                                icon = Icons.Outlined.BatteryAlert,
                                size = Sizes.Small,
                                contentDescription = null,
                            )
                        }
                    },
                    title = stringResource(id = R.string.title_ignore_battery_optimization),
                    enabled = Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !batteryIgnored,
                    summary =
                    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) stringResource(id = R.string.summary_battery_optimization_old_android_version)
                    else if (batteryIgnored) stringResource(id = R.string.summary_battery_optimization_ignored)
                    else stringResource(id = R.string.summary_ignore_battery_optimization),
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            if (!context.powerManager.isIgnoringBatteryOptimizations(context.packageName)) {
                                context.requestIgnoreBatteryOptimizations()
                            } else {
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar(context.getString(R.string.toast_ignore_battery_optimization_already))
                                }
                            }
                        }
                    }
                )
            }

            prefsItem {
                Text(
                    text = buildAnnotatedString {
                        withStyle(
                            style = SpanStyle(
                                fontWeight = FontWeight.Bold
                            )
                        ) {
                            append(stringResource(id = R.string.tip_start))
                        }
                        append(stringResource(id = R.string.tip_auto_sign))
                    },
                    modifier = Modifier
                        .padding(16.dp)
                        .padding(start = 8.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(color = ExtendedTheme.colors.chip)
                        .padding(12.dp),
                    color = ExtendedTheme.colors.onChip,
                    fontSize = 12.sp
                )
            }
        }
    }
}
