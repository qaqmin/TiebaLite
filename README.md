<p align="center">
  <b>English</b> | <a href="README.zh-CN.md">简体中文</a> | <a href="README.ja.md">日本語</a> | <a href="README.ko.md">한국어</a>
</p>

# <p align="center">Tieba Lite · TiebaLite</p>
<p align="center"><strong>Unofficial Baidu Tieba Android Client | One-Tap Full Check-In · 3000+ Forums Covered | Smart Update Check · Draft Recall | Android 5.0 → 16 Full Compatibility | Compose · Kotlin · No Ads</strong></p>
<p align="center">
    <a href="https://github.com/qaqmin/TiebaLite/releases/latest">
        <img alt="Latest Release" src="https://img.shields.io/github/v/release/qaqmin/TiebaLite?style=flat&color=blue">
    </a>
    <a href="https://github.com/qaqmin/TiebaLite/actions/workflows/build.yml">
        <img alt="Build Status" src="https://github.com/qaqmin/TiebaLite/actions/workflows/build.yml/badge.svg">
    </a>
    <a href="https://github.com/qaqmin/TiebaLite/blob/4.0-dev/LICENSE">
        <img alt="License" src="https://img.shields.io/badge/License-GPL%203.0-green.svg">
    </a>
    <img alt="API" src="https://img.shields.io/badge/API-21%2B-brightgreen">
    <img alt="Android" src="https://img.shields.io/badge/Android-16%20ready-blue">
</p>

---

> ### 👤 Maintainer's Corner
> When you notice this repo hasn't shipped a new version or fixed bugs for a while, the maintainer is most likely **traveling, delivering food, gaming, or writing novels**,
> or shuttling between the **US / Korea / Japan stock and forex markets** — or perhaps claiming unemployment benefits. Life's script is never monotonous.
>
> But rest assured: **every reported bug will be investigated and fixed, one by one.**
>
> - 📱 **Test devices**: Samsung Galaxy S-series flagships + Z Fold series (HK ROM)
> - 🍎 **iOS Edition**: Looking for iOS? Check out the companion SwiftUI client **[TiebaLite-iOS](https://github.com/qaqmin/TiebaLite-iOS)** (iOS 17+ · SwiftProtobuf · SideStore auto-update)
> - 🚀 **Planned**: OPPO / vivo / Xiaomi real-device coverage down the road
> - 🐉 **HarmonyOS status**: No HarmonyOS device on hand for now, so HarmonyOS-side bugs are hard to locate and fix in the short term; friends with HarmonyOS devices are welcome to download the source and try fixing them
>
> 📌 **Account Migration Notice (2026-10-04)**: The original GitHub account **min09577** was banned for reasons beyond our control (all of its repositories now return 404).
> This project has fully migrated to the new account **[qaqmin](https://github.com/qaqmin/TiebaLite)**;
> the Codeberg mirror (min09577/TiebaLite) continues to sync and serve as a fallback update channel.
> The default in-app update channel has switched to GitHub; users on older versions can still receive updates as usual.
>
> 📌 **Fallen Accounts (2026-10-07)**: This project's GitHub accounts have now been banned twice — the original **min09577** and the first migration account **qaqmin09577** were both banned for reasons beyond our control (all repositories return 404). These are two sacrificed accounts, recorded here in memoriam. The project now lives on the newest GitHub account **[qaqmin](https://github.com/qaqmin/TiebaLite)** and the Codeberg mirror; users on older versions are unaffected (update checks fall back to the mirror channel automatically).

---

## ☕ Optional Sponsorship

This project is written in spare time, powered purely by passion. I'm glad if it helps you. Still, the API tokens consumed by testing have exceeded my expectations, and the long debugging hours have eaten into a fair share of rest time (lol).

If this project happens to solve a problem for you, or saves you some tinkering time, feel free to tip as you wish. All donations go toward "refilling" the hefty API bills — and they are the biggest motivation that lets me keep updating it without reservation.

Of course, it is entirely voluntary — please don't feel any pressure. If you find it useful, a **Star** alone is a huge encouragement.

<p align="center">
    <img src="docs/images/sponsor_qr.png" alt="Sponsor QR (Binance · BEP-20)" width="360">
</p>

<p align="center"><i>Binance Wallet QR · USDT · BNB Smart Chain / BEP-20</i></p>

---

## ✨ Why TiebaLite

| Feature | Description |
|------|------|
| 📝 **One-Tap Full Check-In** | Smart paginated fetching of all followed forums; a single run covers 3000+ forums with real-time notification progress |
| ⏰ **Scheduled Auto Check-In** | Precise wake-up even in Doze mode; zero background residency — the full check-in completes on time, automatically |
| 📝 **Draft Recall** | Replies are auto-saved; the draft list shows forum name / content preview and jumps straight back to the original floor |
| 🔄 **Reverse Order · OP Only** | The sorting fallback chain is fully wired up; works stably when entering from Favorites or Search |
| 🎯 **Notifications Jump to Original Thread** | "Replies to Me" jumps straight to the corresponding floor in the original thread — full context at a glance |
| 🎬 **Smooth Video Playback** | Tieba video http→https auto-upgrade + bdstatic allowlist; the black box is fully cracked |
| 🛡️ **Zero Navigation Crashes** | All routing traps across the project have been swept; long-press copy / forum rules / in-forum search are rock solid |
| 🔍 **Smart Update Check** | Built-in GitHub Release probe; one-tap cloud version comparison with direct APK download |
| 🖼️ **Batch Image Download** | PhotoView multi-select mode: pick across pages and save all selected images in one tap |
| 📋 **In-App Log Window** | One tap from the About page; records key operations in real time with copy & share for troubleshooting |
| 🚫 **Zero Ads** | No banners, no promotions, no feed ads — a pure browsing experience |
| 🎨 **Material Design** | Built with Jetpack Compose; native Material You dynamic theming |
| ⚡ **Light & Smooth** | APK is only ~10MB, adaptive refresh rate, no redundant features |
| 🔒 **Privacy First** | No tracking, communicates only with the Baidu Tieba API |
| 📱 **Exceptional Generation Coverage** | Spans Android 5.0 (API 21) to Android 16 (API 36) — 11 years of OS versions, with 16KB page alignment |
| 👥 **Multi-Account Switching** | Tap your avatar to switch accounts instantly; full multi-account management |
| 📐 **Content Density** | Compact / Standard / Comfortable spacing modes |
| 💾 **Offline Cache** | Automatically loads cached thread lists when the network drops |
| 🏗️ **Modern Tech Stack** | Kotlin 2.0.21 + Compose BOM 2024.12 + Hilt + Protobuf |
| 📦 **One-Tap Install** | Download the APK directly from the [Releases page](https://github.com/qaqmin/TiebaLite/releases/latest) |

---

## 📖 Introduction

TiebaLite is an **unofficial** Baidu Tieba Android client, written in Kotlin with a Jetpack Compose UI. It supports an exceptionally long device range from **Android 5.0 to Android 16** with full 16KB page alignment. At its core it is a reverse-engineering implementation of the Baidu Tieba API, aiming to provide the lightest, cleanest Tieba client without sacrificing the core browsing experience.

> **⚠️ Notice:** This software and its source code are for learning and communication only. Commercial use is strictly prohibited. Not affiliated with Baidu, Inc.

## 🆕 v4.0.84 — Scrollable In-App Update Changelog & Clean Rich-Text Formatting

- **Scrollable Update Dialog Changelog**: Added a responsive max-height (`45%` of screen height, clamped to `180dp–420dp`) and `verticalScroll(rememberScrollState())` to `UpdateReleaseContent` across all in-app update dialogs (available, downloading, and ready-to-install), fixing clipped release notes that could not be scrolled.
- **Clean Release Note Formatting**: Added lightweight Markdown-to-`AnnotatedString` rendering so headings, bold highlights, inline code, bullet lists, and links display cleanly instead of raw Markdown syntax.

## 🆕 v4.0.83 — Fixed Black Screen When Zooming Images in PhotoView (Fixes #20)

- **Automatic HTTPS Upgrade for Tieba Image Viewer**: Automatically upgrades `http://` original/medium image URLs returned by the `picPage` API (`tiebapic.baidu.com`, `imgsrc/imgsa/hiphotos/gsp*.baidu.com`, `*.bdstatic.com`, `*.bcebos.com`, `*.baidustatic.com`) to `https://`, preventing strict cleartext network policies from blocking full-screen images into a black screen.
- **Instant Render & Multi-Level Fallback**: `PhotoViewActivity` now renders immediately from the tapped image without waiting on `picPage`, retains the thread's cached CDN URL as an automatic fallback if the original image fails, and displays a visible error state with a one-tap retry button instead of a silent black screen.
- **Expanded Baidu Image CDN Allowlist**: Added `bdimg.com`, `bcebos.com`, and `baidustatic.com` to `network_security_config.xml` for legacy image compatibility.

## 🆕 v4.0.82 — Fixed Concern Feed Resetting to Top After Viewing a Thread (Fixes #19)

> ### 📍 Pixel-Exact Scroll Position Preservation on Concern Feed & Lists
> - **Fixed Scroll Reset on Back Navigation (#19)**: Updated `collectPartialAsState` to synchronously initialize from `StateFlow.value`, eliminating the 1-frame empty-list flash that clamped `LazyListState` back to index 0 when returning from a thread.
> - **Independent Scroll States per Mode**: Maintained separate `LazyListState` instances for "Followed Forums" and "Followed Users" on `ConcernPage`.

## 🆕 v4.0.81 — Improved In-Forum Search & Fixed Login Cleartext Error (Fixes #18)

> ### 🔍 Full Paginated In-Forum Search Results & HTTPS Upgrade for Login APIs
> - **Default to Comprehensive Sort (`st=6`)**: Added Comprehensive Sort as the default for in-forum search while keeping Relevance and Time-Descending options, avoiding Baidu's server-side truncation on time-sorted queries.
> - **Pagination Fallback & Hint Card**: Added `hasMore` fault tolerance with deduplication, plus a one-tap "Switch to Comprehensive Sort" footer card when time-sorted search returns truncated results.
> - **Fixed Login `CLEARTEXT` Policy Error (#18)**: Upgraded `NEW_TIEBA_API`, `MINI_TIEBA_API`, and `OFFICIAL_TIEBA_API` from `http://c.tieba.baidu.com/` to HTTPS and removed invalid CIDR `<domain>` entries from `network_security_config.xml`.

## 🆕 v4.0.80 — Fixed Large Black Area on Reply Screen (Fixes #17)

> ### 🎨 Full-Screen Themed Background for the Reply Composer
> - **Fixed Black Area Below Reply Composer**: Wrapped `ReplyPage` in a full-screen `Surface` using `ExtendedTheme.colors.windowBackground`, eliminating the large unpainted black region below the reply bar on devices such as OPPO Find X9s Pro (ColorOS).
> - **Preserved IME & Panel Layout**: Keeps the top-anchored composer layout intact while switching smoothly between the soft keyboard, emoticon panel, and image picker.

## 🆕 v4.0.79 — Forum Chips on User Reply History Cards (Follow-up to #16)

> ### 🏷️ See Which Forum Each Reply Belongs To at a Glance
> - **Forum Name Chip on Reply Cards**: Added the native `ForumInfoChip` below the original thread title in user profile reply lists, matching the style of the Threads tab so you no longer need to open a thread just to see which forum it was posted in.
> - **Tap to Open Forum**: Tapping the forum chip navigates directly to that forum.

## 🆕 v4.0.78 — Restored Viewing Other Users' Reply History (Fixes #16)

> ### 💬 View Public Reply History Directly From Any User Profile
> Adapted the `/c/u/feed/userpost` reply protocol to bypass Baidu's server-side version gate (`>= 9.0.0.0` unconditionally forced `hide_post=1` for other users' replies):
> - **Restored the "Replies" Tab on Other Profiles**: Tap any user's avatar to browse their public reply history with full pagination and direct jump-to-floor support.
> - **Respects Real Privacy Settings**: Uses legacy client version `7.2.0.0` without `stoken` exclusively for other users' replies; users who genuinely hide their activity still show the standard hidden-activity notice.
> - **Zero Impact on Threads & Self Replies**: All thread lists and your own reply history continue using the V12 protocol unchanged.

## 🆕 v4.0.77 — Configurable Bottom Bar Insets & Custom Height (Fixes #15)

> ### 📐 No More Excess Bottom Bar Padding — Follow System, Anti-Mistouch Lift, or Custom Height
> Refined bottom navigation bar inset handling across the entire app:
> - **Three Bottom Bar Inset Modes**: Upgraded **Settings → Personalization → Bottom Bar Insets** with **Follow System Navigation Bar (Default)** (flush to bottom when the gesture pill is hidden, accurate clearance for 3-button / visible gesture bars), **Full-Screen Anti-Mistouch Lift** (`navigationBars ∪ safeGestures` with `28dp` fallback), and **Custom Height** — applied reactively across the main bar, thread bar, and sub-post bar with no restart needed.
> - **Custom Height Slider (0–48dp)**: Fine-tune bottom bar clearance in `1dp` increments to match any gesture setup.
> - **Settings Bottom Padding Fix**: Added `navigationBarsPadding()` to `CustomSettingsPage` so bottom items are never covered by 3-button navigation bars.

## 🆕 v4.0.76 — Real-Time Hot Topic Ranking & Complete Accompanist Removal

> ### 🔥 Live Hot Ranking & Zero Deprecated Accompanist Dependencies
> Replaced frozen server rankings with live hot topics and completed the Accompanist migration:
> - **Real-Time Hot Topic Main Ranking**: Replaced the server-frozen `hotThreadList` (stuck on 2025/2022 threads) with the live **Tieba Hot Topics** ranking (`topicList`), featuring real refresh timestamps, **All / Hot / New** filter chips, Top 3 hero cards, compact ranked rows, and a dedicated native **Hot Topic Detail** discussion page (`HotTopicDetailPage`) with relevance/latest sorting that opens threads directly.
> - **Zero Accompanist Dependencies**: Removed all 4 remaining deprecated Accompanist libraries (`insets-ui`, `placeholder-material`, `navigation-material`, `drawablepainter`) using lightweight native Compose replacements (`DrawablePainter.kt`, `Placeholder.kt`) and standard Material `Scaffold`, plus stripped dead `ModalBottomSheetLayout` wrapper code from `MainActivityV2`.
> - **CI Timeout Guard**: Tightened GitHub Actions `build.yml` timeout from 180 to 35 minutes to prevent hung runners.

## 🆕 v4.0.73 — One-Key Sign-In Reliability, Android 12+ Auto-Sign Fix & Clipboard Link Parser

> ### ✅ Reliable Daily Sign-In, Fixed Scheduled Alarms & Accurate Link Detection
> Focused on sign-in reliability and sharing ergonomics:
> - **One-Key Sign-In Retry & Cross-Process Summary**: Automatically retries transient network/timeout failures once (1.5s backoff), classifies already-signed forums (`160002`) separately from failures, persists the latest run atomically across the `:oksign` process via `OKSignSummaryStore`, and displays a **"Recent Sign-In Summary"** card + detail dialog in **One-Key Sign-In Settings** and completion notifications.
> - **Android 12+ Auto-Sign Alarm Fix**: Declared `SCHEDULE_EXACT_ALARM`, added automatic fallback to permissionless `setAndAllowWhileIdle()` when exact alarm permission is not granted (eliminating silent `SecurityException` failures), rescheduled immediately on toggle/time changes with visible next-run status and a one-tap permission entry, and added `MY_PACKAGE_REPLACED` / exact-alarm permission receivers to restore alarms after updates.
> - **Share Link Cleaner & Clipboard Detector Fix**: Fixed `ClipBoardLinkDetector` regex truncation of `?kw=` / `?kz=` query params by routing through `TiebaUrlCleaner.parseTiebaLink()`, expanded host support (`tieba.baidu.com`, `tiebac.baidu.com`, `c.tieba.baidu.com`, `wapp.baidu.com`, `jump2.bdimg.com`), and trimmed trailing Chinese/English punctuation cleanly.

## 🆕 v4.0.72 — Reading Progress Resume, Configurable Image Cache Limit & Enhanced Draft Box

> ### 🔖 Pick Up Where You Left Off, Control Disk Cache & Manage Drafts Cleanly
> Everyday reading and storage ergonomics upgrade:
> - **Thread Reading Progress Resume**: `ThreadReadingProgressStore` remembers your last read floor (>=3) for the most recent 120 threads and offers a one-tap `"Last read at floor N · Jump"` snackbar when reopening a thread.
> - **Configurable Image Cache Limit**: Set Sketch disk cache cap (`100 MB / 256 MB / 512 MB / 1 GB`) in **More Settings**, split 70/30 between download and result `LruDiskCache`.
> - **Enhanced Draft Box**: Added total count, **Clear All** with confirmation dialog, per-draft character counts, quick **Copy** button, and bottom gesture-bar padding.

## 🆕 v4.0.71 — Private Release Signing & Play Protect False-Positive Fix

> ### 🔐 Dedicated Private Keystore & Minimal Permissions
> Resolved Google Play Protect `"App may be harmful"` false positives triggered by the shared public `tblite_debug.jks` certificate and legacy permissions:
> - **Private Release Signing**: CI now signs official releases with a dedicated 50-year private keystore stored in GitHub Actions Secrets instead of the publicly leaked `tblite_debug.jks`.
> - **Manifest Permission Cleanup**: Removed unused `READ_PHONE_STATE`, `ACCESS_FINE_LOCATION`, and `ACCESS_COARSE_LOCATION` permissions from `AndroidManifest.xml`.
> - **⚠️ One-Time Clean Install Notice**: Because `v4.0.71` switches from the legacy public debug key to the new private key, **please export your blocklist/drafts in More Settings, uninstall `v4.0.70` or earlier once, and then install `v4.0.71`**. All future versions (`v4.0.73+`) will overwrite-install seamlessly.

## 🆕 v4.0.70 — Regex & Per-Forum Block Rules, Batch Floor Image Save & Reply Exit Guard

> ### 🛡️ Power-User Filtering, One-Tap Image Saving & Safer Drafting
> Everyday quality-of-life upgrades across filtering, reading, and replying:
> - **Regex & Per-Forum Block Rules**: `BlockManager` now supports regex patterns (`/word1|word2/i` with caching and safe invalid-regex fallback) and per-forum scopes (`@forum:keyword` or `@forum:/regex/i`) with zero DB migration and full `BackupManager` JSON backup compatibility.
> - **Batch Save Floor Images**: Long-pressing any image post in `ThreadPage` now offers **Save All Images in Floor (N)**, extracting deduplicated highest-resolution URLs via `PostImageExtractor`.
> - **Reply Exit Confirmation**: Pressing Back while editing a non-empty reply now prompts a confirmation dialog showing character count and auto-saved draft status to prevent accidental exits.

## 🆕 v4.0.69 — Faster Explore & Followed Feeds, Instant Tab Switching & Pull-to-Refresh Rotation

> ### ⚡ Single-RTT Forum Aggregation, TTL Caching & Zero-Stall Mode Switching
> Fixed real-world refresh slowness and static pull-to-refresh on accounts following many forums:
> - **Followed-Forum List TTL Cache**: `FollowedForumsRepository` now caches the followed-forum list for 10 minutes with silent background sync, eliminating serial multi-page re-fetches on every pull-to-refresh.
> - **Single-RTT Aggregation & Per-Forum Timeouts**: Tuned batch size to 5 with 5-way concurrency and a 3s per-forum timeout so slow forums never block the whole feed.
> - **Instant Tab Switching & `flatMapLatest`**: Unified `SwitchMode`/`Refresh` under `flatMapLatest` (cancelling stale in-flight requests in both Concern and Recommend feeds) and added per-tab in-memory snapshots so switching between **Followed Forums** and **Followed Users** restores instantly.
> - **Pull-to-Refresh Batch Rotation**: Pulling to refresh now rotates across followed-forum batches with an update count toast instead of repeatedly fetching the exact same top-6 list.

## 🆕 v4.0.68 — Native Edge-to-Edge Migration, Faster Cold Start & Core Unit Tests

> ### ⚡ Zero Accompanist SystemUiController, Leaner Startup & Protocol Safeguards
> Architecture cleanup and startup speedups for Android 15/16 readiness:
> - **Removed `accompanist-systemuicontroller`**: Migrated all 5 call sites (`BaseComposeActivity`, `MainActivityV2`, `PhotoViewActivity`, `EditProfileActivity`, `FeedCard` video fullscreen) to native AndroidX `WindowCompat` / `WindowInsetsControllerCompat` via `SystemBarsUtil`.
> - **Cold-Start Critical Path Trim**: Deferred `WebSettings.getDefaultUserAgent`, `AppIconUtil.setIcon`, `BlockManager`, and `EmoticonManager` onto `App.appScope` (`Dispatchers.IO`), and moved OAID probing to `Looper.IdleHandler`.
> - **Core Unit Tests**: Extracted `OKSignerPolicy` and added `OKSignerPolicyTest` + `RoutesTest` to guard one-key sign-in policies and navigation route argument consistency.

## 🆕 v4.0.67 — In-Thread Search, Markdown Export & Thread Scroll Optimization

> ### 🔎 Search Floors, Export Clean Markdown & Smoother Long-Thread Reading
> Practical reading tools right inside the thread menu:
> - **In-Thread Search & Floor Jump**: Added **Search / Jump Floor** in the thread bottom menu to filter loaded posts, authors, and sub-posts by keyword (case-insensitive) or jump straight to a floor number (`15`, `#15`).
> - **Export Thread to Markdown**: Export loaded posts (full thread or OP-only mode, including sub-post quotes) into a clean `.md` file via Android SAF for offline reading and archiving.
> - **Thread Scroll-Pause Decoding**: Wired `BindScrollPauseImageLoad` into `ThreadPage` to cut fling jank on image-heavy threads.

## 🆕 v4.0.66 — Smoother Fling Decoding & ROM State Resilience

> ### 🏎️ Zero-Recomposition Scroll Image Pause & Background-Kill Protection
> Focused on real-world smoothness and Chinese ROM reliability:
> - **Scroll-Pause Image Decoding**: Activated Sketch's `PauseLoadWhenScrollingDrawableDecodeInterceptor` via a zero-recomposition `snapshotFlow` helper (`BindScrollPauseImageLoad`) across Recommend, Followed, and Forum thread lists, with automatic `DisposableEffect` reset on leave to cut fling jank and memory churn.
> - **Process-Recreation Resilience**: Hardened `LaunchActivityForResult` with `PendingRequesterStore` so external activity callbacks (such as WebView file pickers) survive aggressive background Activity reclamation on HyperOS / ColorOS.

## 🆕 v4.0.65 — Revamped 关注 (Followed) Tab

> ### 📡 Real Followed-Forums Stream + One-Tap Toggle to Followed Users
> Rebuilt the **Explore → 关注** tab from the ground up so it finally works the way Tieba users expect:
> - **Followed Forums Feed (Default)**: Aggregates the latest threads directly from your followed forums (sorted by forum level, rate-limited to 6 forums/batch with max 3 concurrent requests), filters out pinned rules, live streams, and blocked items, and merges them chronologically by last reply time with seamless pagination.
> - **Followed Users Mode**: One-tap pill switcher at the top lets you flip back to the native followed-users activity stream (`followType = 1`) anytime, with a clear empty-state prompt when you follow zero users.
> - **Stability & Tests**: Fixed a latent duplicate `LazyColumn` key bug in `ConcernPage`, resolved missing author avatars/names on aggregated cards, and added 4 unit tests in `ConcernFeedAggregatorTest`.

## 🆕 v4.0.64 — Core Diet, Baseline Profile & Hardening

> ### ⚡ Leaner Core, AOT-Ready & Zero-Tracker Sharing
> Under-the-hood overhaul focused on speed, safety, and zero bloat — shrinking the R8 Release APK down to **9.7 MB** while keeping full drop-in upgrade compatibility:
> - **Dependency Diet**: Completely stripped out retired Microsoft AppCenter, redundant Glide (Matisse now runs on a native Sketch image engine), and ImmersionBar (migrated to AndroidX `WindowCompat`), plus stale ProGuard/build redundancies.
> - **AOT Baseline Profile & Structured Concurrency**: Added `baseline-prof.txt` covering startup, Compose feeds, forums, threads, and Sketch paths for smoother frame pacing out of the box; eliminated all `GlobalScope` leaks into a supervised `App.appScope`.
> - **Hardening & Privacy**: Fixed 3 subtle `BlockManager` bugs (thread-safety, blank-keyword wildcard, and null-username match), modernized `NetworkUtil` to `NetworkCapabilities`, upgraded `oneKeySignIn` to HTTPS, and added **clean link sharing** (`TiebaUrlCleaner`) that strips tracking parameters on copy/share.
> - **Local JSON Backup & Restore**: Added permission-free SAF export/import in *More Settings* for block rules and drafts (strictly excluding login credentials), backed by 16 new unit tests.

## 🆕 v4.0.63 — Followed-Forums-Only Filter (Issue #2 Delivered)

> ### 🎛️ One Switch: Only Forums You Follow
> The recommend feed now has a "**Only followed forums**" toggle pinned to its top. On: items are filtered against your locally cached followed-forum list — you only see posts from forums you actually follow. Off: the native recommend feed. The followed list is fetched once via the paginated API, persisted locally, and refreshed automatically when you follow/unfollow a forum.
> Correction on v4.0.62: deeper comparison showed the concern feed (followType=0) is still a recommendation stream mixing in unrelated hot content (not a followed-forums stream — the server API has no such mode); the 关注 tab is restored to its original semantics (your own activity).

## 🆕 v4.0.62 — Concern Feed Fix (Issue #2)

> ### 📰 The 关注 Tab Now Shows Your Followed Forums
> Fixed "the 关注 (Followed) tab shows mostly my own posts" (issue #2): the concern feed API was called with the wrong followType value — 1 returns only your own activity, while 0 returns posts from forums you follow. Verified empirically on the emulator by testing every candidate value against a live account (0/1/2/3). The tab now shows followed-forum posts only, which also covers the "only recommend forums I follow" request in issue #2.
> Also fixed: items with other recommend types were silently dropped (and a null thread could crash the list), and the dedup key collapsed different activities of the same thread into one card.

## 🆕 v4.0.60 — Album Doesn't Exit Fix (Issue #1 Root Cause)

> ### 🖼️ Confirming a Selection Now Returns to the Reply
> Fixed "the image gets inserted, but the album page stays open" — the original issue #1 symptom, reproduced on both phone and emulator: the picker was being started **twice** per tap. The global event bus subscription used unstable effect keys, so during recomposition two collectors overlapped and one event reached the launcher twice, stacking two picker activities; after confirming the selection in the top one, the empty instance underneath was revealed. The bus subscription is now a single stable collector, and the launch is guarded against re-entry.

## 🆕 v4.0.59 — First-Pick Reliability Fix (Issue #1 Follow-Up)

> ### 🖼️ The First Pick Now Works
> Fixed "the first image selection always fails, the second works" on real devices (reproduced on Redmi K70 / HyperOS): when the picker opens the app goes to the background, and ROMs may reclaim the process or recreate the activity — the panel's request id then changes and the picker result (carrying the old id) was filtered out and dropped. Picker results are no longer filtered by id (the global event has a single consumer).
> v4.0.58 fixed the emulator (Android 12) picker-not-resolvable case; this version fixes the real-device first-pick failure.

## 🆕 v4.0.58 — Photo Picker Compatibility Fix

> ### 🖼️ Adding Images Works Everywhere
> Fixed "cannot add images" on Android 12 ROMs (e.g. MuMu emulator) that ship the photo picker module but whose picker activity cannot be resolved — the app now checks the intent resolves first and falls back to the built-in picker instead of doing nothing.
> Real devices (Android 13+) using the system photo picker are unaffected.

## 🆕 v4.0.57 — Reply & Sub-Floor Image Fixes (Issue #1)

> ### 🖼️ Images That Actually Show Up
> Fixed "adding an image to a reply does nothing": the picker-result subscription had a recomposition race (unstable keys caused repeated re-subscribes, dropping events in the gap with no collector) — now a single stable collection, with logs for empty results.
> Sub-floor images no longer render blank on bad data: blank URLs and invalid sizes are guarded and logged.
> If issues persist, please share app logs (About → View logs → Copy) — key paths now emit diagnostics.

## 🆕 v4.0.56 — Update Channel Migrated to the New Account

> ### 🔀 Channel Migration
> The in-app update check's GitHub channel now points at the new account **qaqmin/TiebaLite** (the previous account qaqmin09577 was banned); the Codeberg fallback channel is unchanged.
> README download links, badges, and the Issues entry have been updated to the new account as well.

## 🆕 v4.0.55 — Update Check Hardening · Cleaner Builds

> ### 🔄 Smarter Update Checks
> Update checks now use ETag conditional requests — 304 responses don't count against GitHub's anonymous rate limit (60/hour/IP), so far fewer users will hit 403s; failures still fall back to the Codeberg mirror automatically.
>
> ### 🧹 Cleaner Builds
> Gradle's clean task now wipes every module's build directory (previously only the root's), so APKs from earlier builds can no longer leak into release artifacts.

## 🆕 v4.0.54 — Account Migration · GitHub as Primary Channel

> ### 🏠 New Home: qaqmin09577/TiebaLite
> The project has fully migrated to the new GitHub account after the original min09577 account was banned for reasons beyond our control (its repositories return 404).
> The default in-app update channel now points to GitHub, while the Codeberg mirror continues publishing in parallel as a fallback channel;
> the About page and project metadata are updated accordingly, and the signing key is unchanged — overwrite updates carry over seamlessly.

## 🆕 v4.0.53 — Build Pipeline Switch · Stable Output from the Mac Remote Builder

> ### 🛠️ Hardened Release Pipeline
> The build pipeline moved to the Mac remote build machine (a stable output line during the Codeberg CI turbulence);
> a full release build completes in about 27 minutes with signatures byte-identical to local builds.

## 🆕 v4.0.52 — Semantic Versioning · Dual-Channel In-App Updates

> ### 🔄 Dual Upgrade for Versioning and Update Experience
> The version scheme switched from the v4.0.0-ai.N preview series to the semantic v4.0.N series.
> In-app updates now support dual channels (Codeberg / GitHub), selectable from the About page;
> a failed startup update check silently falls back to the secondary channel, and the stable channel filters the latest official release from the releases list.

## 🆕 v4.0.0.50 — Full Topic List Page Now Clickable

> ### 🧭 "More Topics" Is Now Tappable Too
> Completed the second entry to the topic ranking: items in the full list page now jump to the search page,
> sharing the same transition as in-page topic cards, with special characters preserved intact (#39).
> The hot topic ranking is now fully clickable end to end, with no dead zones left.

## 🆕 v4.0.0.49 — Hot Topic Cards Now Clickable

> ### 🔥 Tap a Topic, Get Results
> Fixed hot topic ranking cards not responding to taps: tapping a topic card now jumps
> to the search page and searches that topic, with special characters in topic names jumping losslessly (#39).

## 🆕 v4.0.0.48 — Full Rendering of Image Comments in Sub-Floors

> ### 🖼️ Images in Sub-Flors Are Finally Visible
> After upgrading the API client version number, image comments now deliver full image data —
> real image rendering plus tap-to-enlarge, no more "[image]" placeholders (#27).
> Unknown content types get a logging fallback so future official data format changes stay observable.

## 🆕 v4.0.0.47 — Home Bottom Bar Navigation Adaptation

> ### 📱 The Home Bottom Bar Behaves in Dark Mode Too
> The home page bottom navigation bar now adapts to the system navigation bar: the background color extends into the safe area,
> and dark mode no longer shows transparent seams; gesture navigation gets a deterministic 28dp fallback (#36).
> Three-button navigation devices see no visual change; every home tab stays rock solid.

## 🆕 v4.0.0.46 — Immersive Image Transitions + List Scroll Position Memory

> ### 🖼️ No Jumps When Viewing Images, No Startle When Immersing
> The image viewer now uses system transitions for enter/exit: the status bar fades smoothly,
> and the share panel keeps the immersive state across round trips — no more "jumping" (#34).
>
> ### 📍 Visit a User Page, Come Back Right Where You Were
> Sub-floor and main floor lists now remember scroll position —
> tap into a profile and return, and you land where you left off instead of hunting again (#8).

## 🆕 v4.0.0.45 — Sub-Floor Reply Binding Fix + Forum Name Routing Hardening

> ### 🎯 Whoever You Reply To, Is Who You Reply To
> Fixed sub-floor reply downgrade: the reply route now consumes subPostId,
> precisely locking onto the target comment inside a sub-floor instead of downgrading to the floor (follow-up hardening for PR#33).
>
> ### 🛡️ Special Forum Names Don't Break Routing
> Forum name parameters in three reply navigation paths are now encoded, so special characters like
> `&` / `#` / spaces no longer break routing — fully aligned with the established encoding convention.

## 🆕 v4.0.0.44 — Custom Startup Page + Image Placeholders in Sub-Floors

> ### 🚀 Open Straight to the Page You Want
> New "Startup Page" setting: Home / Feed / Messages / Me — pick any one as the default startup page,
> with linked fallback for the "hide feed entry" option; no configuration goes out of bounds (#30).
>
> ### 🖼️ Not a Single Image Comment Is Lost
> Content rendering now covers the new image type, so image comments are no longer silently dropped;
> the preview row gains a "[image]" placeholder, and detail-page images support tap-to-enlarge (#27).

## 🆕 v4.0.0.43 — Floor Reply Positioning Fix + Reply Page Status Bar Avoidance

> ### 💬 Every Reply Lands in Its Proper Floor
> Fixed "cannot become the first sub-floor": floor reply positioning parameters are no longer lost;
> tapping "Comment" or long-pressing "Reply" now goes straight to that floor's sub-floor instead of accidentally posting to the main thread (#26).
>
> ### 📐 The Reply Page Top Bar No Longer Fights the Status Bar
> Reply editor top avoidance is now complete, keeping a safe distance between the title and the status bar,
> with consistent behavior in light and dark themes; three reply paths pass on-device regression with zero crashes (#29).

## 🆕 v4.0.0.42 — Full Presentation of the Likes List

> ### 👍 Every Like You Received, Clearly Visible
> Fixed the blank "Received Likes" list: a dedicated data model was built for like messages,
> fully presenting the liker's avatar, nickname, time, and "liked your thread: title",
> verified on two real devices with full real-data rendering and zero crashes (#16).
>
> ### 🧭 Every Like Can Be Traced to Its Source
> Tap an item to jump to the liked thread, tap an avatar to enter the liker's profile;
> empty-state fallback, refresh and pagination deduplication, and null-value hardening were added in sync,
> aligning the list experience fully with "Replies to Me".

## 🆕 v4.0.0.41 — Second Round of Gesture Hot Zone Hardening

> ### 🎯 No Longer Dependent on System Reporting — Avoidance Now "Deterministic"
> Some ROMs (ColorOS 16, etc.) report both `navigationBars` and
> `safeGestures` as 0 under gesture navigation, invalidating inset-based avoidance.
> A unified bottom-bar safe-area component is now introduced: real values take priority, and **when both are zero, a deterministic 28dp gesture hot zone height is used as fallback**,
> with clicks actively consumed inside the avoidance area to prevent pass-through.
>
> ### 📋 The "More" Popup Is Hardened Too
> The mis-tapped "OP Only / Favorite" options live in the bottom popup — gesture hot zone avoidance is now added there as well,
> lifting the popup content entirely out of the hot zone (#20).

## 🆕 v4.0.0.40 — Report Jump Fix + Full-Screen Gesture Avoidance

> ### 🧭 The Reporting Flow, One Step to the Finish
> Fixed missing interpolation in the web redirect after a successful report, and brought the redirect URL
> under the unified encoding convention, restoring the full closed loop of the reporting flow.
>
> ### 🖐️ Gesture Navigation, No More Mis-Taps at the Bottom
> Tapping the bottom of a thread under full-screen gestures used to mis-trigger "OP Only / Favorite" — the root cause was the bottom bar avoidance
> only accounting for the system navigation bar and missing the gesture hot zone. Both are now avoided
> (`navigationBars ∪ safeGestures`), with correct behavior for gesture and three-button navigation alike;
> sub-floor pages are hardened in sync (#20).

## 🆕 v4.0.0.39 — Special Character Routing Hardening

> ### 🛡️ Copy and External Links, Now Rock Solid
> Copying a reply containing links, or tapping web links inside threads (cloud drive links, etc.) caused instant crashes —
> the root cause was links and special characters (`/ ? & :`) being concatenated into navigation routes without URI encoding,
> breaking route matching (#19).
>
> ### 🔐 End-to-End Encoding, Lossless Round Trips
> Copy dialogs and web route parameters are now uniformly passed through `Uri.encode`, closing the loop across six call sites,
> covering floor copy, sub-floor copy, external link jumps, and video cards; the reading side is auto-decoded by the framework,
> restoring Chinese, spaces, emoji, and full URLs exactly as they were.

## 🆕 v4.0.0.38 — Startup Stability Refactor + Favorites Preference Wiring

> ### 🚀 Cold-Start Crash Root Cause Fixed (Community Contribution Merged · Thanks @wufeng5702)
> The "crashes on open" plague on devices like Redmi K50 / Note 11T Pro / Nothing Phone 2 is settled:
> the root cause was `LocalNavigator` not being provided in the top-level composition scope, leaving the navigation context dangling on some startup paths.
> It is now globally injected at the top level of `MainActivityV2` via `CompositionLocalProvider`,
> with `NotificationsPage` passing parameters explicitly, `HotPage` eliminating parameter shadowing, and over twenty read sites fully covered (#6 / #9 / #17).
>
> ### 🧬 Java 21 API Forward Compatibility
> `removeFirst()` / `removeLast()` are uniformly replaced with equivalent `removeAt()` forms,
> avoiding `NoSuchMethodError` when builds from newer JDKs run on older Android runtimes.
>
> ### 🎛️ Favorites Browsing Preferences Now Take Effect End to End
> The two switches "default OP Only when entering from Favorites / default reverse browsing" previously existed only in definition and never participated in initialization.
> The `from=FROM_STORE` route passing chain (Routes → MainActivity → Favorites page jump) is now wired up,
> applying preferences on thread entry; refresh / retry / continue-reading all carry the favorites context without fallback, and manual switching still applies instantly (#3).

## 🆕 v4.0.0.37 — Replies Go Straight to Your Own Profile

> ### 🎯 Profile "Replies" Entry Precisely Placed
> The "Replies" count in the profile previously misused the local database primary key `account.id` as the Tieba UID,
> leading to other people's profiles. It now uses the real Tieba UID `account.uid`.
>
> ### 📑 Precise Tab Positioning
> Tapping "Replies" now goes straight to the "Replies" tab of the user detail page (`user/{uid}?tab=1`),
> with the three-level Composable function parameter chain (Page → Content → Normal/Expanded) fully wired — no manual switching needed.

## 🆕 v4.0.0.35 — Reply Taps Restored

> ### 🎯 Profile "Replies" Entry Enabled
> The "Replies" count in the profile previously did nothing; jump logic is now wired in:
> tap → straight into the second-level menu user detail page, reusing the existing Replies tab.
>
> ### 🔗 Second-Level Menu Reply Taps Unified
> Tapping content in the second-level menu "Replies" list (the red-box area) used to crash on routing literal traps:
> - `subposts/0` (hardcoded threadId=0) → SubPostsPage load failure
> - `thread/threadId` (literal instead of variable) → route resolution crash
>
> **Fix strategy: uniformly changed to `thread/{threadId}?postId={postId}&scrollToReply=true`**
> Tapping reply content is now the same as tapping the thread itself — both go straight to the corresponding floor in the original thread.

## 🆕 v4.0.0.34 — Scheduled Check-In Clock Calibration

> ### ⏰ Cross-Day Postponement Mechanism
> Occasional missed scheduled check-ins previously traced back to the `initAutoSign` time judgment logic:
> - Today's target time already passed → no alarm set at all (missed check-in)
> - After the alarm fired, reschedule judged it as "already passed" due to millisecond-level error → no appointment for the next day
>
> **Fix strategy:**
> - Zero out seconds / milliseconds to eliminate judgment error
> - If the target time has passed, postpone to the next day so the alarm is always valid
> - Covers all three call sites: app startup / alarm reschedule / boot restart
>
> From now on, scheduled check-ins fire on time and run stably around the clock.

## 🆕 v4.0.0.33 — Sorting and OP-Only: Fallback Fully Wired

> ### 🔄 `forumId` Fallback Chain Fix
> ThreadPage had two forumId variables long mixed up:
> - `forumId` (route parameter; null in Favorites and similar scenarios)
> - `curForumId` (`forumId ?: forum.id` fallback value)
>
> The reverse-order button, OP-only, load-more, LoadPrevious, onRefresh, onReload, immersive mode, and more — **10 places** — all misused the bare `forumId`,
> so entering a thread from Favorites or Search gave `forumId=null → forum_id=0`,
> the API returned an error, and sorting failed.
>
> **All migrated to `curForumId`**; once the Tieba data structure finishes loading, a valid forum ID is available and the sorting chain is fully connected.

### 📍 Where to Find Reverse Browsing

Step 1: after entering a thread, tap the **"⋮"** menu button on the right of the bottom comment bar:

![Reverse browsing - Step 1](docs/images/draft_reverse_step1.png)

Step 2: find the **"Reverse Browsing"** button in the popup menu and tap it to take effect:

![Reverse browsing - Step 2](docs/images/draft_reverse_step2.png)

## 🆕 v4.0.0.32 — Notification Replies Return to Position

> ### 🎯 Notifications Jump Straight to the Original Thread Context
> Tapping a notification in "Replies to Me" previously tried to jump directly to the sub-floor (SubPostsPage), but notification data has no `forumId` field,
> so the SubPostsPage API call failed → blank page.
>
> Fix: **jump to the original thread and auto-scroll to the corresponding floor**. `thread/{threadId}?postId={postId}&scrollToReply=true`
> with all three parameters present, reusing the earlier floor positioning capability — one tap, right on target.
>
> User experience: notification tap → original thread → auto-scroll to the replied floor → full context at a glance, no more blanks.

## 🆕 v4.0.0.31 — Video Playback Pipeline Refactor

> ### 🎬 Double Insurance Cracks the Video Black Box
> Tieba video links are mostly plain http, and the CDN domain `bdstatic.com` was not in the network security allowlist,
> so the system layer silently intercepted them → pitch-black video.
>
> **Double insurance fix:**
> - **Network config layer**: added `bdstatic.com` to `network_security_config.xml`, expanding the plaintext allowlist
> - **Player layer**: `DefaultVideoPlayerController` auto-upgrades network video sources from http to https
>
> Whether http or https direct links, everything plays steadily. Video experience on Xiaomi, Redmi, Samsung, and other mainstream devices is restored across the board.

## 🆕 v4.0.0.30 — Long-Press Menu Crash Full Sweep

> ### 🔪 Rounding Up the Routing Literal Traps
> Several past iterations scattered typos of the form `navigator.navigate("Routes.XXX/$it")` — the route constant name was concatenated into the URL as literal text, crashing Compose resolution.
> Seizing on one long-press "copy" error, the whole project was grep-audited, **collecting 5 similar hazards in one pass**:
> - `SubPostsPage.kt` × 2 (sub-floor copy entries)
> - `ThreadPage.kt` × 2 (main floor / floor copy entries)
> - `ForumThreadListPage.kt` × 1 (forum rules entry)
>
> All changed to correct forms like `navigator.navigate("copy_dialog/$it")`.
> "Copy" now lands firmly, with no side leakage.

## 🆕 v4.0.0.29 — In-Forum Search Instant Penetration

> ### 🔎 Side Leakage Fix: the Variable Literal Trap
> In-forum search navigation previously passed pure string literals — `forumName` and `forumId` were passed as literal text rather than variable evaluation.
> The route received the two characters "forumName" instead of the actual forum name, crashing resolution.
> A single-line `$` interpolation fix makes variables evaluate immediately, and the search entry is solid again.

## 🆕 v4.0.0.27 — Drafts: Precise Floor Recall

> ### 📝 Smart Draft Engine
> Reply content auto-saves to disk in real time; exit and it's stored. The drafts list shows **forum name + content preview + save time**, and tapping jumps straight to **the corresponding floor in the original thread** —
> no longer vague fragments, but a precise moment of context.
>
> ### 🔍 Hierarchical Linked Routing Fix
> Sub-floor, reply page, and thread jump — all three layers of route parameters are now fully wired. `forumId` / `postId` / `subPostId` are no longer lost halfway,
> and every jump lands precisely on the target.
>
> ### 📋 In-App Log Panel
> About page → "View Logs" at the bottom → real-time operation stream with one-tap copy & share. No more guessing when troubleshooting.

## 🆕 v4.0.0.19 — Smart Update Check + High-Priority Scheduled Check-In

> ### 🔍 Smart Version Patrol
> A GitHub Release probe is built into the About page for one-tap cloud version comparison. It smartly strips build hash suffixes (`+sha`) and precisely matches semantic version numbers.
> On finding an upgrade it offers **direct download** and a **GitHub entry** — safe system-browser jumps, with the whole exception path guarded by `try-catch` to eliminate crashes.
>
> ### ⏰ High-Precision Scheduled Alarm
> `AlarmManager.setExactAndAllowWhileIdle` (Android 12+) replaces the old `setRepeating`.
> Precise wake-up from sleep: even if the process is swiped away and the device sinks into Doze, the system still force-raises the check-in service on time.
> The next day's alarm is automatically reserved once check-in completes — **zero background residency, on time around the clock**.

## 🆕 v4.0.0.16 — Sub-Floor Fix + Overwrite Install

- 🏷️ **Overwrite install is ready** — signing keys are unified in-repo; seamless updates from now on
- 🐛 Fixed blank display of "View All Replies" in sub-floors (missing route parameters)

## 🆕 v4.0.0.13 — Batch Image Download

> 🖼️ PhotoView multi-select mode: tap multi-select → pick across pages → save all selected images to the gallery in one tap

## 🆕 v4.0.0.12 — Performance Optimizations

- ⚡ Removed blocking `RateLimitInterceptor` / `RetryInterceptor`; restored native OkHttp retries
- 🚀 Scroll smoothness restored, fixing the performance regression introduced in v4.0.0.5
- 🗑️ Removed unused temporary data models like `OneKeySignInBean`

## 🆕 v4.0.0.11 — Unified Signing Key

- 🔧 Fixed inconsistent signing keys forcing an uninstall + reinstall on every update
- ✅ **From this version on, all subsequent versions can be installed directly as overwrite updates — no need to uninstall the old version**

## 🆕 v4.0.0.10 — The Full Check-In Era

> ### ⚡ One-Tap Full Check-In
> The smart pagination engine pulls in every forum you follow, one by one, **covering up to 3000 forums in a single run**.
> Say goodbye to the official client's "only the first 100 forums" limit — not a single forum is missed.
>
> ### 🔋 ⚠️ Important: Please Disable Battery Optimization!
> The check-in process needs to keep running in the background. **Be sure to set Tieba Lite's battery optimization policy to "Unrestricted"**,
> otherwise the system may force-sleep the process mid-check-in, interrupting it.
>
> **Settings path:** System Settings → Apps → Tieba Lite → Battery → Unrestricted
>
> *(Paths vary slightly by brand: Xiaomi - App info → Battery saver → Unrestricted / Huawei - App launch → Manual management / OPPO-vivo - Power consumption protection → Allow background running)*

## 🆕 v4.0.0.5 Release Notes

- 🎮 Adaptive high refresh rate — automatically matches your device's highest refresh rate
- 👥 Fast multi-account switching — tap the avatar in the user page to pop up the account menu
- 📐 Content density options — Compact / Standard / Comfortable spacing
- 💾 Offline cache — automatically loads cached threads when disconnected
- 🚀 Compose performance optimizations — Strong Skipping + stability markers
- 🔧 ProGuard R8 full mode + ABI trimming
- 🛡️ API stability enhancements — request retries + rate limiting
- 🖼️ Image download prompts — save to gallery
- ✍️ Draft reminders — unsent reply count display
- 📋 Check-in enhancements — merges dual data sources, covering more followed forums

## 💡 Pro Tips

| Scenario | Advice |
|------|------|
| 🔋 **Full check-in** | Be sure to set this app's battery optimization to "Unrestricted" in system settings to avoid background process kills interrupting the check-in |
| ⏰ **Scheduled auto check-in** | Once enabled, no need to keep the app in the background; Doze sleep still wakes it on time — just ensure the battery policy is unrestricted |
| 📝 **Draft auto-save** | Exit while replying and it's saved; drafts can be restored anytime. New-version drafts carry full context (forum + floor) and jump straight there on tap |
| 🔄 **In-app updates** | About page → Check for updates → download the Release APK; after downloading, tap the notification to install (no need to uninstall the old version) |
| 📋 **Troubleshooting aid** | About page → View logs → copy from the top right → attach logs when filing issues for much faster fixes |
| 🌐 **Multi-language** | Full UI and documentation in four languages: Chinese, Japanese, Korean, and English |

## 💬 Feedback & Contribution

🐛 Found a bug? 💡 Have ideas? Submit them via GitHub Issues:

<p align="center">
    <a href="https://github.com/qaqmin/TiebaLite/issues">
        <img alt="GitHub Issues" src="https://img.shields.io/github/issues/qaqmin/TiebaLite?style=flat&color=red&label=%F0%9F%90%9B%20Bug%20%2F%20Feature">
    </a>
</p>

> Please include **app logs** when submitting (About page → View logs → Copy) — the more detail, the faster the fix.

## 👨‍💻 Original Author

This project was originally developed and maintained by **[HuanCheng65](https://github.com/HuanCheng65)** until it was archived in 2024.

> 🙏 **All original code, architecture design, and core contributions belong to the original author; we express our sincere respect for their hard work.**

## 🔗 Related Projects

+ [Starry-OvO/aiotieba: Asynchronous I/O Client for Baidu Tieba](https://github.com/Starry-OvO/aiotieba)
+ [n0099/tbclient.protobuf: Baidu Tieba Client Protocol Buffers definitions](https://github.com/n0099/tbclient.protobuf)

---

## 📋 Version History

| Version | Date | Description |
|---|---|---|
| v4.0.0-beta.1 | 2024-02-02 | Original release by HuanCheng65 |
| v4.0.0.1 | 2026-06-09 | Documentation improvements, four-language disclaimer |
| v4.0.0.2 | 2026-06-09 | Security fix, network security config |
| v4.0.0.3 | 2026-06-09 | CI fix, build success |
| v4.0.0.4 | 2026-06-12 | AGP 8.5.2 + Gradle 8.7 + source fixes |
| v4.0.0.5 | 2026-06-13 | compose-destinations removal + Kotlin 2.0.21 + full dependency upgrades |
| v4.0.0.6 | 2026-06-14 | Fast multi-account switching + content density + offline cache |
| v4.0.0.7 | 2026-06-14 | API stability enhancements (retry + rate limiting) + image download prompts |
| v4.0.0.8 | 2026-06-14 | Full check-in upgrade (first attempt) |
| v4.0.0.9 | 2026-06-14 | Check-in architecture rewrite · paginated fetching of the full followed forum list |
| v4.0.0.10 | 2026-06-14 | **🎉 One-Tap Full Check-In · 3000+ Forums Covered** — pagination engine + failure skip tolerance |
| v4.0.0.11 | 2026-06-15 | Unified signing key; overwrite installs without uninstting from now on |
| v4.0.0.12 | 2026-06-15 | Performance optimizations · removed blocking interceptors · scroll smoothness restored |
| v4.0.0.13 | 2026-06-15 | **🖼️ Batch Image Download** — PhotoView multi-select + one-tap save |
| v4.0.0.15 | 2026-06-15 | keystore allowlist fix · overwrite install enabled |
| v4.0.0.16 | 2026-06-15 | Sub-floor blank fix · route parameter completion |
| v4.0.0.19 | 2026-06-17 | **🔍 Smart Update Check + ⏰ Scheduled Check-In** — setExactAndAllowWhileIdle + direct links · Doze-wakeable |
| v4.0.0.22 | 2026-06-17 | **📦 Release Channel Fix** — in-app upgrades now download the official APK instead of the debug build |
| v4.0.0.24 | 2026-06-17 | **📝 Full Draft Box Implementation** — Draft model extension · list browsing · tap to jump |
| v4.0.0.27 | 2026-06-17 | **🎯 Draft Positioning + Log Panel** — tap straight to the corresponding floor · real-time log window on the About page |
| v4.0.0.29 | 2026-08-16 | 🐛 **In-Forum Search Crash Fix** — variable interpolation gap fixed · one character changed, global stability |
| v4.0.0.30 | 2026-08-16 | **🔪 Route Literal Traps Rounded Up** — 5 `Routes.` typos found project-wide via grep · long-press copy restored |
| v4.0.0.31 | 2026-08-16 | **🎬 Video Playback Fix** — bdstatic allowlist + player http→https double insurance |
| v4.0.0.32 | 2026-08-16 | **🎯 Notification Positioning Restored** — "Replies to Me" jumps to the original thread · auto-scroll to the corresponding floor |
| v4.0.0.33 | 2026-08-16 | **🔄 Sorting Fallback Fully Wired** — 10 `forumId` → `curForumId` sites in ThreadPage · reverse order restored |
| v4.0.0.34 | 2026-08-16 | **⏰ Scheduled Check-In Clock Calibration** — cross-day postponement + millisecond zeroing · three call sites unified |
| v4.0.0.35 | 2026-08-16 | **🎯 Reply Taps Restored** — profile entry enabled + second-level menu reply taps jump uniformly |
| v4.0.0.36 | 2026-08-16 | **🎯 Replies Go Straight to Your Profile** — account.uid fix + user/{uid}?tab=1 positioning |
| v4.0.0.37 | 2026-08-16 | 🛠️ **Build Fix** — initialTab three-level function parameter chain completed |
| v4.0.0.38 | 2026-08-30 | 🚀 **Startup Stability Refactor** — top-level LocalNavigator injection root-fixes cold-start crashes · favorites preferences wired · community contribution #15 merged |
| v4.0.0.39 | 2026-08-31 | 🛡️ **Special Character Routing Hardening** — crash on copying link content / external link jumps root-fixed · Uri.encode unified across six call sites |
| v4.0.0.40 | 2026-08-31 | 🧭 **Report Jump Fix + Gesture Avoidance** — report success web jump restored · bottom bar gesture hot zone avoidance · mis-taps root-fixed |
| v4.0.0.41 | 2026-09-01 | 🖐️ **Second Round of Gesture Hot Zone Hardening** — deterministic 28dp fallback when both insets are zero · "More" popup avoidance completed |
| v4.0.0.42 | 2026-09-02 | 👍 **Full Likes List** — "Received Likes" blank root-fixed · items jump to threads/profiles · empty-state fallback and deduplication |
| v4.0.0.43 | 2026-09-05 | 💬 **Floor Reply Positioning Fix** — floor replies go straight to sub-floors · reply page status bar avoidance · on-device regression of three paths |
| v4.0.0.44 | 2026-09-07 | 🚀 **Custom Startup Page + Sub-Floor Image Placeholders** — four startup page choices · linked fallback for hiding feed · image comments never lost · tap-to-enlarge |
| v4.0.0.45 | 2026-09-08 | 🎯 **Sub-Floor Reply Binding Fix** — reply targets precisely locked · special forum name routing hardened |
| v4.0.0.46 | 2026-09-08 | 🖼️ **Immersive Image Transitions + Scroll Position Memory** — smooth status bar transitions · immersive share panel · return to where you were |
| v4.0.0.47 | 2026-09-09 | 📱 **Home Bottom Bar Navigation Adaptation** — dark mode overlap fixed · background extends into safe area · gesture hot zone fallback |
| v4.0.0.48 | 2026-09-10 | 🖼️ **Full Rendering of Image Comments in Sub-Floors** — API version upgrade · real image rendering + tap-to-enlarge · unknown type logging fallback |
| v4.0.0.49 | 2026-09-09 | 🔥 **Hot Topic Cards Now Clickable** — topic cards jump to search · special characters lossless · no regression in bare navigation / deepLink |
| v4.0.0.50 | 2026-09-11 | 🧭 **Full Topic List Page Now Clickable** — "More Topics" entry completed · search jump transition · no dead zones end to end |
| v4.0.0-ai.50 | 2026-09-16 | 🧪 **First ai Preview Channel Release** — full topic list page clickable · preview channel on its own version line, stable channel unaffected |
| v4.0.0-ai.51 | 2026-09-22 | 🧪 **First Fully Green CI Preview** — Android SDK installed on runners · jitpack TLS retries · ButterKnife leftovers removed · publishing moved to the native Codeberg API |
| v4.0.52 | 2026-09-23 | **🔢 Semantic Versioning Series** — version line switched to v4.0.N · stable channel filters the latest official release from the releases list |
| v4.0.53 | 2026-10-04 | **🛠️ Mac Remote Build Line** — builds moved to the Mac build machine (a stable output line during CI turbulence) · signatures byte-identical to local builds |
| v4.0.63 | 2026-10-20 | **🎛️ Followed-Forums-Only Filter** — a toggle on the recommend feed that keeps only posts from forums you follow (issue #2) · concern tab restored to own-activity semantics |
| v4.0.62 | 2026-10-20 | **📰 Concern Feed Fix** — the 关注 tab now shows followed-forum posts instead of your own activity (fixes "mostly my own posts"; issue #2) |
| v4.0.60 | 2026-10-16 | **🖼️ Album Doesn't Exit Fix** — picker no longer started twice per tap (fixes "image inserted but album stays open"; issue #1 root cause) |
| v4.0.59 | 2026-10-16 | **🖼️ First-Pick Reliability** — picker results no longer filtered by request id (fixes "first selection always fails" on HyperOS/Redmi K70; issue #1 follow-up) |
| v4.0.58 | 2026-10-16 | **🖼️ Photo Picker Compatibility** — intent resolvability check with Matisse fallback (fixes "cannot add images" on Android 12 ROMs like MuMu) |
| v4.0.57 | 2026-10-16 | **🖼️ Reply & Sub-Floor Image Fixes** — picker subscription race fixed (stable collection) · blank-URL/size guards with logging (issue #1) |
| v4.0.56 | 2026-10-07 | **🔀 Update Channel Migrated** — GitHub update channel now points at qaqmin/TiebaLite (previous account banned) · README links updated to match |
| v4.0.55 | 2026-10-07 | **🔄 Update Check Hardening** — ETag conditional requests (304s bypass GitHub's anonymous limit) + automatic 403 fallback · clean task fix (stale APKs no longer leak into artifacts) |
| v4.0.54 | 2026-10-04 | **🏠 Migrated to New Account qaqmin09577** — default update channel switched to GitHub · Codeberg becomes fallback · dual-track publishing · overwrite updates unaffected |
| [▶ Latest Release](https://github.com/qaqmin/TiebaLite/releases/latest) | | **← Download APK here** |

---

## 🛠️ Build Instructions

### Prerequisites

- **JDK 17+**
- **Android SDK** with **compileSdk 34**
- Android Studio (recommended)

### Signing Configuration

Create a `keystore.properties` file for release signing:

```properties
storeFile=your_keystore_file.jks
storePassword=your_store_password
keyAlias=your_key_alias
keyPassword=your_key_password
```

> ⚠️ **Note:** Do NOT commit the `keystore.properties` file to version control.

### Build Commands

```bash
# Debug build
./gradlew assembleDebug

# Release build
./gradlew assembleRelease
```

Build outputs are located in the `app/build/outputs/apk/` directory.

---

## ⚠️ Disclaimer

<details>
<summary>🇨🇳 中文</summary>

1. 本软件为**非官方**贴吧客户端，与百度公司无任何关联。
2. 本软件及源码**仅供学习交流使用，严禁用于商业用途**。
3. 使用本软件所产生的一切后果由使用者自行承担。
4. 本软件不保证功能的完整性和稳定性。

</details>

<details>
<summary>🇯🇵 日本語</summary>

1. 本ソフトウェアは**非公式**の贴吧クライアントであり、百度社とは一切の関係がありません。
2. 本ソフトウェアおよびソースコードは**学習・交流のみを目的としており、商業利用は厳禁**です。
3. 本ソフトウェアの使用により生じる一切の結果は、使用者自身が責任を負います。
4. 本ソフトウェアは機能の完全性と安定性を保証するものではありません。

</details>

<details>
<summary>🇰🇷 한국어</summary>

1. 본 소프트웨어는 **비공식**贴吧 클라이언트이며, 바이두와는 아무런 관련이 없습니다.
2. 본 소프트웨어およびソースコード는 **학습 및 교류 목적으로만 사용되며, 상적 사용은 엄격히 금지**됩니다.
3. 본 소프트웨어의 사용으로 인해 발생하는 모든 결과는 사용자가 책임을 집니다.
4. 본 소프트웨어는 기능의 완전성과 안정성을 보장하지 않습니다.

</details>

<details>
<summary>🇺🇸 English</summary>

1. This software is an **unofficial** Tieba client and is not affiliated with Baidu, Inc.
2. This software and its source code are **for learning and communication purposes only. Commercial use is strictly prohibited**.
3. All consequences arising from the use of this software are borne by the user.
4. This software does not guarantee the completeness and stability of its features.

</details>

---

<p align="center">
    <sub>Original Author: <a href="https://github.com/HuanCheng65">HuanCheng65</a> | License: GPL v3</sub>
</p>
