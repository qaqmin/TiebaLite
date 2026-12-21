# AI_CHANGELOG

## v4.0.84 (400084) — 2026-12-21
- **修复应用内更新弹窗内容无法上下滑动及 Markdown 符号裸露问题**：
  - 在 `update/UpdateContent.kt` 中为 `UpdateReleaseContent` 的更新日志正文区域新增自适应高度限制（屏幕高度 45%，限制在 `180dp`～`420dp`）与 `verticalScroll(rememberScrollState())`，并在 `UpdateDialog.kt` 的发现新版本、下载中、准备安装三个弹窗中统一启用滚动，彻底解决长更新日志在按钮上方被截断且无法滑动的问题。
  - 新增轻量 Markdown 富文本排版（`formatReleaseChangelog`），自动将 `##`/`###` 标题、`**加粗**`、`` `代码` ``、`- ` 列表与 `[文案](链接)` 渲染为清晰易读的原生样式，不再直接显示原始 Markdown 符号。
- **测试与验证**：云机 Android 14 容器实测触发启动自动检查更新弹出真实 `v4.0.83` 更新弹窗，验证更新正文区为可滚动 `ScrollView`（`scrollable="true"`）、上滑可完整查看底部内容、按钮固定可见、富文本排版清晰，全程 0 崩溃。

## v4.0.83 (400083) — 2026-12-20
- **修复点击图片放大查看时黑屏无法显示的问题（修复 #20）**：
  - 在 `PhotoViewViewModel` 中将 `picPage` 接口返回的百度图床原图与中图链接（`tiebapic.baidu.com`、`imgsrc/imgsa/hiphotos/gsp*.baidu.com`、`*.bdstatic.com`、`*.bcebos.com`、`*.baidustatic.com` 等）自动由 `http://` 升级为 `https://`，避免在严格明文流量限制设备/网络下原图请求被拦截导致纯黑屏。
  - 点击图片进入 `PhotoViewActivity` 时立即使用列表/帖子页已传入的图片数据首帧渲染（不再黑屏等待 `picPage` 接口返回），并在 `PhotoViewItem` 中始终保留已加载的中图/CDN 链接作为兜底。
  - 在 `PhotoViewActivity` 的 `ViewPhoto` 中新增多级自动回退链路（HTTPS 原图 → 已缓存中图/CDN 图 → 原始 HTTP 链接）以及失败提示与「点击重试」按钮，杜绝静默黑屏。
  - 在 `network_security_config.xml` 中补充 `bdimg.com`、`bcebos.com`、`baidustatic.com` 百度图床域名放行。
- **测试与验证**：云机 Android 14 容器覆盖安装实测点击贴图进入 `PhotoViewActivity`，7ms 内即以 `https://tiebapic.baidu.com/...` 首帧展示并保留中图兜底链接，高清大图渲染正常（418KB 截图确认），全程 0 崩溃、0 `CLEARTEXT` 报错。

## v4.0.82 (400082) — 2026-12-19
- **修复首页关注页进帖返回后列表重置回顶部（修复 #19）**：
  - 修复 `arch/Extensions.kt` 中 `collectPartialAsState` 对 `StateFlow` 在重新进入组合首帧先回退为 `initial` 空列表的问题：上游为 `StateFlow` 时直接同步读取当前值作为初始值，彻底消除从帖子返回时 `LazyColumn` 首帧因空列表被 Compose 强制归零滚动位置的根因（同时惠及全应用所有列表页）。
  - 为 `ConcernPage` 的「关注的吧」与「关注的人」拆分独立的 `rememberLazyListState()`，两种模式各自独立记忆浏览进度。
- **测试与验证**：云机 Android 14 容器实测在关注页深滑浏览后点进帖子再返回，退出后精确保持在原帖子与原像素偏移位置（`[32,666][688,758]` 完全一致），全程 0 崩溃。

## v4.0.81 (400081) — 2026-12-19
- **优化吧内搜索结果数量与翻页体验**：
  - 针对百度服务端对吧内搜索「时间倒序（`st=1`）」的严格截断（常仅返回 1～2 条结果），新增「综合排序（`st=6`）」并设为默认排序，下拉菜单保留「综合排序 / 相关性排序 / 时间倒序」三档切换。
  - 参考开源社区做法为吧内搜索补充 `hasMore` 翻页容错（`has_more == 1 || postList.size >= 10`）与翻页去重机制，避免被服务端错误的 `has_more=0` 提前截断，同时在无新增数据时自动终止加载。
  - 当手动切至「时间倒序」且仅返回少量结果（1～4 条）并触底时，在列表底部展示轻量提示卡片，支持一键切换「综合排序」。
- **修复登录失败报错 `CLEARTEXT communication to c.tieba.baidu.com not permitted`（修复 #18）**：
  - 将 `RetrofitTiebaApi` 中 `NEW_TIEBA_API`、`MINI_TIEBA_API`、`OFFICIAL_TIEBA_API`（含登录接口）的基址统一由 `http://c.tieba.baidu.com/` 升级为 `https://c.tieba.baidu.com/`。
  - 清理 `network_security_config.xml` 中不符合 Android 规范的 CIDR 写法（`10.0.0.0/8` 等），避免在严格系统上导致网络安全策略解析异常。
- **测试与验证**：云机 Android 14 容器覆盖安装实测吧内搜索默认综合排序、三档排序切换、翻页加载及接口 HTTPS 通信，全程 0 崩溃、0 `CLEARTEXT` 报错。

## v4.0.80 (400080) — 2026-12-16
- **修复回帖页面下方出现大面积黑块（修复 #17）**：
  - `Routes.REPLY` 迁移为标准 `NavHost` 页面后，`ReplyPage` 外层缺少全屏主题背景容器，导致输入区下方未绘制区域直接透出底层纯黑窗口背景（在部分机型/系统如 ColorOS 上尤为明显）。
  - 为 `ReplyPage` 外层补充 `Surface(Modifier.fillMaxSize(), color = ExtendedTheme.colors.windowBackground)` 与 `Box(Modifier.fillMaxSize())`，日间/夜间主题下均正常铺满背景色，同时保持输入区、软键盘、表情与图片面板的原有布局与高度适配。
- **测试与验证**：Android 14 容器真机实测并目视验收回帖页默认态（软键盘弹出）与表情面板展开态截图，底部无黑块且全程 0 崩溃。

## v4.0.79 (400079) — 2026-12-16
- **历史回复卡片展示所属贴吧标签（完善 #16）**：
  - 在 `UserPostPage.kt` 的回复卡片（`UserPostItem`）原帖标题下方复用 `ForumInfoChip`，直接展示该条发言所属的「`xx吧`」标签，与「贴子」标签页视觉风格保持一致。
  - 点击贴吧标签可直接跳转进入对应贴吧，无需再手动点进原帖确认所属贴吧。
- **测试与验证**：Android 14 容器真机实测确认回复卡片贴吧标签展示、点击进吧及返回流程均正常，全程 0 崩溃。

## v4.0.78 (400078) — 2026-12-15
- **恢复查看他人历史回复（修复 #16）**：
  - 百度服务端对 `/c/u/feed/userpost`（`cmd=303002`，`is_thread=0`）按 `_client_version` 做了版本拦截：`>= 9.0.0.0` 查询他人回复一律返回 `hide_post=1`，而旧版 `7.2.0.0` 且不携带 `stoken` 时可按用户真实隐私设置返回历史回贴。
  - 新增 `ClientVersion.TIEBA_V7 ("7.2.0.0")`、`buildCommonRequest(TIEBA_V7)` 与 `OFFICIAL_PROTOBUF_TIEBA_V7_API`，在 `MixedTiebaApiImpl.userPostFlow` 中仅对「查询他人回复（`!isThread && !isSelf`）」启用 `7.2.0.0` 且不传 `stoken`；主题贴及本人历史回复继续保持 `V12 + stoken` 链路不变。
  - 放开 `UserProfilePage.kt` 中「回复」标签页的 `.takeIf { isSelf }` 限制，访问他人主页即可查看未隐藏动态用户的历史回复（主动隐藏动态的用户仍正常提示「该用户已隐藏动态」）。
- **测试与验证**：在 Android 14 容器内跨多贴吧、多位用户完成真机实测，覆盖历史回复加载、上拉分页翻页、标签页切换、点击回复跳转原帖楼层及本人主页回归，全程 0 崩溃。

## v4.0.77 (400077) — 2026-12-09
- **底栏底部留白可配置与自定义高度（修复 #15）**：
  - 统一主页底栏（`NavigationComponents.kt`）、帖子页底栏（`ThreadPage.kt`）与楼中楼页底栏（`SubPostsPage.kt`）的底部安全区计算（`BottomBarInsets.kt`），修改后通过 DataStore 响应式即时生效，无需重启应用。
  - 在「设置 → 个性化」将原「全面屏优化」升级为「**底栏底部留白**」三模式选项：
    - **跟随系统导航栏（默认）**：仅按 `WindowInsets.navigationBars` 留白，隐藏手势条时紧贴底部（`0dp`），三键导航/显示手势条时正常避让；
    - **全面屏防误触抬高**：保留 `navigationBars ∪ safeGestures` 与 `28dp` 兜底，兼容 ColorOS 16 等防手势热区穿透需求；
    - **自定义高度**：支持通过「底栏自定义高度 (dp)」滑块在 `0dp ~ 48dp`（步进 `1dp`）范围内自由调节。
  - 顺手修复「设置 → 个性化」列表底部未加 `navigationBarsPadding()` 导致三键导航下最底端设置项被遮挡的问题。
- **测试与验证**：新增 `BottomBarInsetsTest.kt`（6 组单测覆盖全部 3 种模式及边界裁剪），全量单测通过；Android 14 容器及实机正式签名包实测验收通过。

## v4.0.76 (400076) — 2026-12-03
- **热榜主榜单重构（实时贴吧热议榜）**：
  - 弃用百度服务端已停更冻死的 `hotThreadList` 热帖总榜/旧分区榜，直接接入实时 `/c/f/recommend/topicList?cmd=309289`。
  - 新增「全部 / 热门 / 新上榜」实时计数筛选标签、真实刷新时间戳，前 3 名展示宽幅封面大卡与 `TOP 1/2/3` 角标，第 4 名起展示紧凑排行卡片，新增原生「话题讨论」详情页（`HotTopicDetailPage`，含话题摘要、热度与最热相关/最新发布切换，点击帖子直达看帖页），并修复 `SearchPage` 带关键词进入时默认停在搜吧 Tab 的问题。
- **彻底清零 Accompanist 废弃依赖**：
  - 移除全部剩余 4 个已废弃的 Accompanist 库（`accompanist-insets-ui`、`accompanist-placeholder-material`、`accompanist-navigation-material`、`accompanist-drawablepainter`）。
  - 新增轻量原生 Compose 实现 `DrawablePainter.kt` 与 `Placeholder.kt`，移除 `MainActivityV2` 中未使用的 `ModalBottomSheetLayout` / `BottomSheetNavigator` 冗余包装，并统一使用标准 Material `Scaffold`。
- **CI 稳定性保护**：`.github/workflows/build.yml` 任务超时从 `180` 分钟收紧至 `35` 分钟，避免托管构建机偶发僵死长时间占用额度。
- **测试与验证**：`./gradlew :app:testDebugUnitTest` 全部 82 项单测通过；Android 14 真机容器实测首页/动态/实时热榜/进吧/设置等核心页面全流程，0 崩溃。

## v4.0.73 (400073) — 2026-12-01
- **一键签到可靠性与结果汇总**：
  - `OKSigner` 瞬时失败（网络抖动/超时）自动退避 1.5s 重试 1 次；将已签到（错误码 `160002` 或提示“已经签/已签到”）与真正失败区分统计，避免误报失败。
  - 新增跨进程安全的原子文件持久化 `OKSignSummaryStore`（`oksign_last_summary.json`），解决 `:oksign` 独立进程与主进程间 `SharedPreferences` 缓存不同步问题。
  - `OKSignService` 完成通知展示“新签 / 已签 / 失败（含重试挽回与失败贴吧预览）”，`OKSignSettingsPage` 顶部新增「最近签到汇总」卡片与明细弹窗。
- **分享链接清理与剪贴板解析修复**：
  - 修复 `ClipBoardLinkDetector` 历史正则截断 `?kw=`、`?kz=` 等查询参数的缺陷，统一接入 `TiebaUrlCleaner.parseTiebaLink()`。
  - 扩展支持 `tieba.baidu.com`、`tiebac.baidu.com`、`c.tieba.baidu.com`、`wapp.baidu.com`、`jump2.bdimg.com`，自动剥离追踪参数并在中英文标点前截断 URL。
- **定时签到（Android 12+）全面修复**：补充 `SCHEDULE_EXACT_ALARM` 权限并在未授权时自动降级 `setAndAllowWhileIdle()`（彻底解决 `SecurityException` 导致闹钟未注册的问题）；开关/改时间立即重排并显示下次预计签到时间与「闹钟与提醒权限」授权入口；`BootCompleteSignReceiver` 增加 `MY_PACKAGE_REPLACED` 与精确闹钟权限变更监听，覆盖更新后自动恢复定时任务。
- **测试与验证**：`./gradlew :app:testDebugUnitTest` 全部 80 项单测通过；Android 14 真机容器实测 15 个真实贴吧两轮一键签到（新签 15 -> 复签已签 15/失败 0）与汇总弹窗跨进程同步，0 崩溃。

## v4.0.72

### 🇨🇳 中文

长帖阅读进度记忆、自定义图片缓存上限与草稿箱管理增强。

- 新增：**长帖记住上次阅读位置** — `ThreadReadingProgressStore` 自动记忆最近 120 贴的阅读楼层（>=3 楼）；重新点进同一贴时底部弹出「上次看到第 N 楼 · 跳转」轻提示，一键跳回上次位置
- 新增：**图片缓存上限控制** — `MoreSettingsPage` 新增「图片缓存上限」配置项（可选 `100 MB / 256 MB / 512 MB / 1 GB`），通过 `ImageCacheConfig` 按 70% 下载缓存 + 30% 结果缓存写入 Sketch `LruDiskCache`
- 优化：**草稿箱可用性增强** — `DraftPage` 顶部新增草稿总数与「清空全部（二次确认）」操作，每条草稿卡片展示字数统计、所属贴吧名及「一键复制」按钮，并补齐底部导航栏手势区避让
- 测试：新增 `ThreadReadingProgressTest` 与 `ImageCacheConfigTest` 单测，并在 Android 14 真机容器端到端实测通过

## v4.0.71

### 🇨🇳 中文

切换私有正式签名证书并精简高敏权限，解决 Google Play 保护机制误报「此应用可能有害」问题。

- 安全：**启用独立私有正式签名证书** — CI 发布构建切换为仓库 Secrets 托管的私有 50 年正式 Keystore，彻底脱离全网公开测试密钥 `tblite_debug.jks`，避免因他人魔改包触发 Play Protect 连坐误报
- 安全：**精简非必要高敏权限** — 从 `AndroidManifest.xml` 移除未使用的 `READ_PHONE_STATE`、`ACCESS_FINE_LOCATION`、`ACCESS_COARSE_LOCATION` 权限声明
- 重要安装说明：**从 v4.0.70 及更早版本升级时，需先卸载旧版再安装 v4.0.71**（因签名证书由公开测试密钥切换为私有正式签名；卸载前请先在「更多设置」导出屏蔽词与草稿备份）。自 `v4.0.71` 起，后续所有新版本均可永久直接覆盖安装

## v4.0.70

### 🇨🇳 中文

屏蔽规则支持正则与按吧生效，新增楼层多图一键保存与回帖防误触退出确认。

- 新增：**正则与按吧屏蔽规则** — `BlockManager` 关键词规则升级支持正则表达式（`/词1|词2/i`，带编译缓存与非法正则安全兜底）及按吧限定（`@吧名:关键词` / `@吧名:/正则/i`），零数据库迁移，与 `BackupManager` JSON 导入导出完全兼容
- 新增：**楼层多图一键保存** — 帖子详情页长按含图楼层时新增「保存本层全部图片 (N张)」菜单项（`PostImageExtractor` 自动提取去重原图链接），一键批量保存至相册
- 新增：**回帖防误触二次确认** — `ReplyPage` 在已输入文本且按下返回键时拦截并弹出确认框（显示当前字数并提示草稿已自动保存），避免长回复误划退出
- 测试：新增 `BlockManagerAdvancedTest` 与 `PostImageExtractorTest` 单元测试，并在 Android 14 真机容器实测通过

## v4.0.69

### 🇨🇳 中文

大幅提速「动态 → 关注 / 推荐」刷新与切换体验，修复下拉无变化与请求排队卡顿问题。

- 性能：`FollowedForumsRepository` 新增 10 分钟内存缓存 TTL 与单页超时保护，下拉刷新秒返缓存并在后台静默更新，不再每次串行翻页重拉全量关注吧列表
- 性能：「关注的吧」聚合批次调整为每批 5 个吧 + 5 并发（1 轮网络往返即出首屏），每个贴吧增加 3 秒独立超时，慢吧不拖死整页；「关注的人」增加 6 秒超时保护
- 体验：`ConcernViewModel` 与 `PersonalizedViewModel` 刷新/切模式统一改用 `flatMapLatest`（切 Tab 或重新下拉立即取消旧请求，消除连接池争抢与串数据竞态）；新增「关注的吧」/「关注的人」双 Tab 独立内存缓存，来回切换秒开不白屏
- 修复：「关注的吧」手动下拉刷新支持多批次自动轮换（并弹出已更新条数轻提示），彻底解决连续下拉页面内容不变的问题

## v4.0.68

### 🇨🇳 中文

彻底移除废弃系统栏依赖、优化冷启动首帧路径并补齐核心单测。

- 架构：彻底移除已废弃的 `accompanist-systemuicontroller` 依赖，新增原生 AndroidX `WindowCompat` / `WindowInsetsControllerCompat` 扩展 `SystemBarsUtil.kt`，完成 `BaseComposeActivity`、`MainActivityV2`、`PhotoViewActivity`、`EditProfileActivity` 与 `FeedCard` 全屏播放器的边到边迁移
- 性能：拆分 `App.kt` 冷启动初始化路径，将 `WebSettings.getDefaultUserAgent`、`AppIconUtil.setIcon`、`BlockManager` 与 `EmoticonManager` 异步下沉至 `App.appScope`（`Dispatchers.IO`），OAID 探测延后至首帧空闲（`IdleHandler`），减少主线程冷启动阻塞
- 测试：抽离 `OKSignerPolicy` 并新增 `OKSignerPolicyTest` 与 `RoutesTest`，覆盖一键签到延时/去重策略及全量路由参数占位符一致性

## v4.0.67

### 🇨🇳 中文

帖子详情页实用工具增强与滑动解码优化。

- 新增：**帖内搜索 / 跳楼层** — 帖子底部更多菜单新增「帖内搜索 / 跳楼层」，支持按关键词（正文、作者、楼中楼，忽略大小写）或楼层号（如 `15`、`#15`、`15楼`）检索已加载楼层并一键平滑跳转
- 新增：**导出 Markdown** — 支持通过系统 SAF 文件选择器将当前已加载的整帖或「只看楼主」内容（含主楼、各楼层与楼中楼引用）导出为规范 `.md` 文件，便于归档与离线阅读
- 优化：帖子详情页接入 `BindScrollPauseImageLoad`，长帖多图快速滑动时暂停图片解码，降低掉帧与内存峰值
- 测试：新增 `ThreadToolsTest` 覆盖文件名清洗、Markdown 导出及帖内搜索/跳楼层逻辑，并在 Android 14 真机容器实测验证

## v4.0.66

### 🇨🇳 中文

列表滑动图片解码降载优化与国产 ROM 外部回调防丢失加固。

- 性能：新增零重组滑动监听 `BindScrollPauseImageLoad`（基于 `snapshotFlow` + `DisposableEffect` 自动复位），激活 Sketch 的 `PauseLoadWhenScrollingDrawableDecodeInterceptor`，覆盖推荐流、关注流与吧内帖子列表，降低快速滑帖掉帧与内存抖动
- 加固：`LaunchActivityForResult` 新增 `PendingRequesterStore` 持久化挂起请求 ID，防止 HyperOS / ColorOS 等国产 ROM 后台回收 Activity 后外部页面（如 WebView 选文件）回调结果被静默丢弃
- 验证：在 Android 14 真机容器通过 6 轮快滑 `gfxinfo` 测试与 `always_finish_activities=1` 杀后台压测，全程 0 崩溃

## v4.0.65

### 🇨🇳 中文

彻底修复「动态 → 关注」栏：默认提供已关注贴吧分批聚合流，并保留「关注的人」一键切换。

- 重构：「动态 → 关注」顶部新增「**关注的吧** / **关注的人**」双胶囊切换；默认展示「关注的吧」，基于本地已关注贴吧列表按贴吧等级倒序分批（每批 6 个吧、`Semaphore(3)` 并发上限）拉取各吧最新帖，过滤置顶帖/直播帖/屏蔽规则后按最后回复时间倒序去重混排，支持连续上拉翻页
- 保留：点击「关注的人」可一键切回原生关注用户动态（`followType = 1`），无动态时展示清晰空状态引导
- 修复：同步修复 `ConcernPage` 中 `LazyColumn` 条目 key 缺少 `postData?.id` 导致的潜在重复键崩溃隐患，并确保聚合卡片完整填充作者头像与昵称
- 测试：新增 `ConcernFeedAggregatorTest`（4 组单测）覆盖分批策略、跨页续拉、去重与置顶/直播过滤

## v4.0.64

### 🇨🇳 中文

全链路轻量化瘦身、Baseline Profile 预编译加速与核心可靠性加固。

- 瘦身：彻底移除已停服的 Microsoft AppCenter、冗余图床 Glide（Matisse 迁移至 Sketch 引擎）及 ImmersionBar（迁至 AndroidX WindowCompat），清理构建脚本与 ProGuard 残留，Release APK 体积压缩至 9.7 MB
- 性能：新增覆盖启动流、信息流与帖子详情的 `baseline-prof.txt` 基线配置文件，安装即预编译热点路径；清零全项目 `GlobalScope` 并收敛至结构化 `App.appScope`
- 加固：修复 `BlockManager` 并发读写崩溃、空关键词误杀与空用户名误匹配 3 处隐患；`NetworkUtil` 升级至 `NetworkCapabilities`；一键签到接口 `oneKeySignIn` 升至 HTTPS
- 新增：复制/分享自动剔除贴吧追踪参数的干净链接（`TiebaUrlCleaner`），以及「更多设置」本地 JSON 备份与恢复（仅含屏蔽规则与草稿，不含登录凭证）；新增 16 组单元测试全部通过

## v4.0.63

### 🇨🇳 中文

实现「只看已关注的吧」（issue #2 需求，附 4.0.62 关注流的排查更正）。

- 更正：进一步逐屏比对发现，4.0.62 调整后的关注流（followType=0）仍是系统推荐流——实测混入大量非关注吧的热门内容（离谱吧、bilibili吧、起点吧等），服务端该接口没有「纯已关注吧帖子流」的形态；「关注」标签已恢复 followType=1（自己的动态，其原始语义）
- 新增：推荐页顶部「**只看已关注的吧**」开关——开启后按本地关注吧列表过滤推荐流，只显示已关注吧的帖子；关闭则回到原生推荐
- 实现：关注吧列表经分页接口拉全量，本地持久化缓存，关注/取关操作自动刷新缓存；未登录或列表为空时不过滤（避免整页空白）
- 说明：过滤在客户端进行，调用量与原生推荐流一致；开关状态持久化，重启保留

## v4.0.62

### 🇨🇳 中文

修复「动态 → 关注」页「大多显示的都是自己的帖子」的问题（issue #2 反馈，模拟器实测确认）。

- 修复：关注流接口 `/c/f/concern/userlike` 的 followType 参数取值错误——硬编码 1 实际只返回账号自己的动态，0 才是已关注吧的帖子流。经模拟器实测（账号关注 0 人、关注 5+ 吧，逐个试验 0/1/2/3）确认后改为 0
- 修复：关注页此前只渲染 recommendType==1 的条目，其余类型静默丢弃（threadList 为空时还会崩）；现改为有条目所属帖子就按帖子卡片渲染
- 修复：列表去重键原来只按帖子 id，同一条帖子的不同动态会被合并成一条；现加入 recommendType 与回复 id
- 说明：修复后「动态 → 关注」即为「只看已关注吧」的帖子流，可满足「推荐里只出现已关注的吧」这类需求

## v4.0.60

### 🇨🇳 中文

修复回帖添加图片后「相册页面不退出」的问题（issue #1 的原始症状，真机与模拟器均复现）。

- 修复：选图器每次点击会被启动两次——全局事件总线 onGlobalEvent 用了 DisposableEffect(filter, listener) 不稳定 key，重组时新旧收集器重叠，同一事件触发两次 launch，叠出两个相册 Activity；用户在顶层实例选图确认后，底下那个空实例露出，表现为「图片已插入回复，但相册不关」
- 修复：onGlobalEvent 助手改为 LaunchedEffect(Unit) 常驻单收集器 + rememberUpdatedState 保持最新回调——一次性修复所有调用点的「无收集者窗口丢事件 / 重叠窗口重事件」隐患（v4.0.57 ReplyPage 选图无反应与此同根）
- 加固：MainActivityV2 选图启动加防重入闸，同时只允许一个选图请求；launch 异常时自动解锁

## v4.0.59

### 🇨🇳 中文

继续修复回帖添加图片（issue #1 真机复现反馈）。

- 修复：选图结果不再按请求 id 过滤——选图器打开后 App 退到后台，ROM（如 HyperOS）可能回收进程或重建 Activity，面板重组后 id 换新，结果带着旧 id 回来被丢弃，表现为「第一次选图必失败、再选一次才好」（红米 K70 实测，5/10 复现）。全局选图事件只有一个消费者，id 过滤是纯粹的脆弱点，已移除
- 说明：v4.0.58 修复了模拟器（Android 12）选图器无法解析的问题；本版本修复真机首次选图失败

## v4.0.58

## v4.0.58

### 🇨🇳 中文

修复模拟器上无法添加回帖图片的问题。

- 修复：Android 12 部分 ROM（MuMu 模拟器等）装着照片选择器模块但 picker activity 实际无法 resolve，点「添加图片」会毫无反应；现在发起前会检查 intent 是否可解析，不可用则回退内置选图器
- 说明：真机（Android 13+）走系统照片选择器不受影响；若真机上选择图片后相册不自动退出，请反馈机型与系统版本

## v4.0.57

## v4.0.57

### 🇨🇳 中文

修复回帖图片与楼中楼图片问题（issue #1）。

- 修复：回帖添加图片后无反应——选图结果的事件订阅存在重组竞态（不稳定 key 导致反复取消重订阅，事件在无收集者窗口被丢弃），改为稳定的一次性收集；空结果增加日志
- 修复：楼中楼图片不显示——图片渲染对空 URL / 非法尺寸增加防护与日志，数据异常时不再静默渲染为空白
- 说明：若问题仍存在，请通过应用日志反馈（关于页 → 查看日志 → 复制），关键路径已加入诊断日志

## v4.0.56

### 🇨🇳 中文

更新渠道迁移至新账号。

- 变更：应用内更新检测的 GitHub 渠道已指向新账号 qaqmin/TiebaLite（原 qaqmin09577 账号被封）；Codeberg 备用渠道不变
- 变更：README 下载入口、徽章与 Issues 链接同步更新至新账号
- 说明：两个旧 GitHub 账号（min09577、qaqmin09577）先后被封，已在 README 维护者近况中记录在案

## v4.0.55

### 🇨🇳 中文

更新检查加固与构建链路修复。

- 优化：更新检查改用 ETag 条件请求，命中 304 不计入 GitHub 匿名限额（60 次/小时/IP），大幅降低用户撞 403 的概率；403/429 仍会自动静默回退备用渠道
- 修复：Gradle clean 任务现在会清理所有子模块的 build 目录（此前只删根目录，历史 APK 会残留并混入后续构建产物）
- 内部：GitHub Actions 支持 tag 推送自动构建并发布 release；Mac 构建机工具包修复产物收集并完成部署同步

## v4.0.54

### 🇨🇳 中文

项目迁移至新 GitHub 账号 qaqmin09577（原 min09577 的 GitHub 账号因不可抗拒原因被封禁、仓库 404）。

- 变更：默认更新渠道切换为 GitHub（qaqmin09577/TiebaLite），Codeberg（min09577/TiebaLite）继续作为备用渠道双轨发布
- 变更：关于页、项目溯源信息（维护者/仓库地址）与更新渠道标签同步更新
- 内部：构建继续由 Mac 远程构建机产出，签名钥匙不变（覆盖更新无损）
- README：补齐近期版本更新说明，新增账号迁移公告

## v4.0.53

### 🇨🇳 中文

正式版发布链路切换为 Codeberg CI 全自动产出：tag 触发构建，成功后自动创建 Release 并上传 CI 构建产物。本版本为首个由系统产出的正式版。

- 变更：正式版发布改由 CI 自动完成（自动构建、自动发布）
- 内部：CI 流水线加固（构建重试、产物落盘校验、gradle 超时兜底）
- 应用功能与 v4.0.52 一致

## v4.0.52

### 🇨🇳 中文

版本编号由 v4.0.0-ai.N 体验版系列切换为 v4.0.N 语义化版本系列。

- 新增：应用内更新支持 Codeberg / GitHub 双渠道，关于页可自选渠道（默认 Codeberg）
- 新增：启动时的更新检查失败会静默回退到备用渠道
- 变更：stable 通道改为按 releases 列表筛选最新正式版，兼容 Codeberg 对预发布返回 404 的行为
- 说明：Codeberg 渠道的 release 未提供 SHA256 摘要资产时，安装包进入"未校验"安装态

## v4.0.0-ai.51

### 🇨🇳 中文

Codeberg CI 首个全绿后的正式预发布版本。

- CI 修复：为 runner 安装 Android SDK（此前缺失导致 `compileDebugJavaWithJavac` 依赖解析报 "Cannot query the value of this provider"，元凶为 `androidJdkImage` 空 provider）
- 修复：移除 ButterKnife 残留调用（kapt→KSP 迁移遗漏，javac 找不到符号）
- CI 增强：jitpack.io TLS 间歇失败加 3 次重试；`actions/checkout` 改纯 `git clone`（根绝拉 action 被掐致 job 秒挂）；发布步骤改 Codeberg 原生 Release API
- 其余功能与 v4.0.0-ai.50 一致
