package app.zephium.browser.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.FindInPage
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import app.zephium.browser.data.BrowserOverlay
import app.zephium.browser.data.SearchPolicy
import app.zephium.browser.data.SpaceTint
import app.zephium.browser.data.ToolbarPosition
import app.zephium.browser.ui.components.ZephiumHairline
import app.zephium.browser.ui.components.ZephiumWebViewHost
import app.zephium.browser.ui.components.zephiumOrbit
import app.zephium.browser.ui.components.zephiumPressClickable
import app.zephium.browser.ui.theme.LocalReducedMotion
import app.zephium.browser.ui.theme.ZephiumMotion
import app.zephium.browser.ui.theme.ZephiumTheme
import app.zephium.browser.viewmodel.BrowserViewModel
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowserScreen(
    viewModel: BrowserViewModel,
    systemReduceMotion: Boolean,
) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsState()
    val tabs by viewModel.tabs.collectAsState()
    val activeTab by viewModel.activeTab.collectAsState()
    val spaces by viewModel.spaces.collectAsState()
    val activeSpaceId by viewModel.activeSpaceId.collectAsState()
    val bookmarks by viewModel.bookmarks.collectAsState()
    val history by viewModel.history.collectAsState()
    val downloads by viewModel.downloads.collectAsState()
    val tasks by viewModel.tasks.collectAsState()
    val notes by viewModel.notes.collectAsState()
    val siteTime by viewModel.siteTime.collectAsState()
    val focusedMinutesToday by viewModel.focusedMinutesToday.collectAsState()
    val focusSession by viewModel.focusSession.collectAsState()
    val blockerStats by viewModel.blockerStats.collectAsState()
    val overlay by viewModel.overlay.collectAsState()
    val recentlyClosed by viewModel.recentlyClosed.collectAsState()
    val aiMessages by viewModel.aiMessages.collectAsState()
    val aiBusy by viewModel.aiBusy.collectAsState()
    val findQuery by viewModel.findQuery.collectAsState()
    val findMatchInfo by viewModel.findMatchInfo.collectAsState()
    val webCommand by viewModel.webCommand.collectAsState()
    val sslWarning by viewModel.sslWarning.collectAsState()
    val permissionRequest by viewModel.permissionRequest.collectAsState()
    val snackbarEvent by viewModel.snackbarMessage.collectAsState()

    var fullscreenView by remember { mutableStateOf<View?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    val activeSpace = spaces.firstOrNull { it.id == activeSpaceId }
    val activeSpaceTint = activeSpace?.tint ?: SpaceTint.GRAPHITE
    val effectiveReduceMotion = settings.reduceMotion || systemReduceMotion

    LaunchedEffect(snackbarEvent) {
        val (message, undoAction) = snackbarEvent ?: return@LaunchedEffect
        val result = snackbarHostState.showSnackbar(
            message = message,
            actionLabel = if (undoAction != null) "Undo" else null,
        )
        if (result == SnackbarResult.ActionPerformed) {
            undoAction?.invoke()
        }
        viewModel.consumeSnackbar()
    }

    BackHandler(enabled = overlay != BrowserOverlay.None || activeTab.canGoBack || fullscreenView != null) {
        when {
            fullscreenView != null -> fullscreenView = null
            overlay != BrowserOverlay.None -> viewModel.dismissOverlay()
            activeTab.canGoBack -> viewModel.triggerGoBack()
        }
    }

    ZephiumTheme(
        themeMode = settings.themeMode,
        presetId = settings.themePresetId,
        spaceTint = activeSpaceTint,
        isPrivate = activeTab.isPrivate,
        reduceMotion = effectiveReduceMotion,
    ) {
        val colors = ZephiumTheme.colors

        if (!settings.onboardingCompleted) {
            OnboardingScreen(
                onFinish = { name, engine, presetId ->
                    viewModel.completeOnboarding(name, engine, presetId)
                },
            )
            return@ZephiumTheme
        }

        val currentHost = SearchPolicy.displayHost(activeTab.url)
        val isBookmarked = !activeTab.isNewTab && bookmarks.any { it.url == activeTab.url }
        val keptSites = remember(bookmarks) { bookmarks.filter { it.isKeptSite } }
        val tasksDueToday = remember(tasks) {
            val today = LocalDate.now().toString()
            tasks.count { !it.isDone && (it.dueDateIso == null || it.dueDateIso == today) }
        }
        val visibleTabCount = remember(tabs, activeTab.isPrivate, activeSpaceId) {
            tabs.count { if (activeTab.isPrivate) it.isPrivate else (!it.isPrivate && it.spaceId == activeSpaceId) }
        }.coerceAtLeast(1)

        val toolbarContent: @Composable () -> Unit = {
            BrowserToolbar(
                url = activeTab.url,
                isPrivate = activeTab.isPrivate,
                isNewTab = activeTab.isNewTab,
                isLoading = activeTab.isLoading,
                progress = activeTab.progress,
                canGoBack = activeTab.canGoBack,
                blockedCount = activeTab.blockedCount,
                blockerEnabled = settings.blockerEnabled && !viewModel.repo.blocker.isHostPaused(currentHost, settings.pausedBlockerSites),
                tabCount = visibleTabCount,
                onBack = { viewModel.triggerGoBack() },
                onHome = { viewModel.goHomeNewTab() },
                onOpenLauncher = { viewModel.setOverlay(BrowserOverlay.Launcher) },
                onReloadOrStop = { viewModel.triggerReloadOrStop() },
                onOpenShield = { viewModel.setOverlay(BrowserOverlay.Shield) },
                onOpenTabs = { viewModel.setOverlay(BrowserOverlay.TabSwitcher) },
                onOpenMenu = { viewModel.setOverlay(BrowserOverlay.PageMenu) },
                onOpenAsk = { viewModel.openAskZephium() },
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.canvas)
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                if (settings.toolbarPosition == ToolbarPosition.TOP) {
                    toolbarContent()
                    ZephiumHairline()
                }

                // Find in page inline bar
                AnimatedVisibility(
                    visible = overlay is BrowserOverlay.FindInPage,
                    enter = slideInVertically() + fadeIn(),
                    exit = slideOutVertically() + fadeOut(),
                ) {
                    FindInPageBar(
                        query = findQuery,
                        matchInfo = findMatchInfo,
                        onQueryChange = { viewModel.triggerFindInPage(it) },
                        onPrev = { viewModel.triggerFindNext(false) },
                        onNext = { viewModel.triggerFindNext(true) },
                        onClose = { viewModel.clearFindInPage() },
                    )
                }

                // Main stage: Sky New Tab or live Android WebView
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    if (activeTab.isNewTab) {
                        NewTabScreen(
                            isPrivate = activeTab.isPrivate,
                            settings = settings,
                            blockerStats = blockerStats,
                            keptSites = keptSites,
                            focusSession = focusSession,
                            focusedMinutesToday = focusedMinutesToday,
                            tasksDueCount = tasksDueToday,
                            onOpenLauncher = { viewModel.setOverlay(BrowserOverlay.Launcher) },
                            onOpenUrl = { viewModel.navigateInput(it) },
                            onOpenShield = { viewModel.setOverlay(BrowserOverlay.Shield) },
                            onOpenTime = { viewModel.setOverlay(BrowserOverlay.TimeFocus) },
                            onOpenTasks = { viewModel.setOverlay(BrowserOverlay.Tasks) },
                            onOpenAsk = { viewModel.openAskZephium() },
                            onOpenSettings = { viewModel.setOverlay(BrowserOverlay.Settings) },
                        )
                    } else {
                        ZephiumWebViewHost(
                            tab = activeTab,
                            settings = settings,
                            blocker = viewModel.repo.blocker,
                            isFocusBlocked = { viewModel.isSiteFocusBlocked(it) },
                            webCommand = webCommand,
                            onCommandConsumed = { viewModel.consumeWebCommand() },
                            onStateUpdate = { url, title, progress, isLoading, canBack, canFwd ->
                                viewModel.updateTabState(activeTab.id, url, title, progress, isLoading, canBack, canFwd)
                            },
                            onBlocked = { reqUrl -> viewModel.incrementTabBlocked(activeTab.id, reqUrl) },
                            onDownload = { url, cd, mime -> viewModel.enqueueDownload(url, cd, mime) },
                            onFindMatches = { ord, count -> viewModel.updateFindMatches(ord, count) },
                            onReaderExtracted = { viewModel.showReaderArticle(it) },
                            onPageTextExtracted = { viewModel.updatePageText(it) },
                            onSslWarning = { viewModel.setSslWarning(it) },
                            onPermissionRequest = { viewModel.setPermissionRequest(it) },
                            onFullscreenViewChanged = { fullscreenView = it },
                        )
                    }
                }

                if (settings.toolbarPosition == ToolbarPosition.BOTTOM) {
                    ZephiumHairline()
                    toolbarContent()
                }
            }

            // Fullscreen overlay screens with Zephium stage transitions
            AnimatedContent(
                targetState = overlay,
                transitionSpec = {
                    fadeIn(ZephiumMotion.easeOutTween(ZephiumMotion.BASE_MS, reduced = effectiveReduceMotion)) togetherWith
                        fadeOut(ZephiumMotion.easeOutTween(ZephiumMotion.FAST_MS, reduced = effectiveReduceMotion))
                },
                label = "overlayTransition",
            ) { current ->
                when (current) {
                    BrowserOverlay.None, BrowserOverlay.FindInPage, BrowserOverlay.PageMenu -> Unit
                    BrowserOverlay.TabSwitcher -> TabSwitcherScreen(
                        tabs = tabs,
                        activeTabId = activeTab.id,
                        spaces = spaces,
                        activeSpaceId = activeSpaceId,
                        hasRecentlyClosed = recentlyClosed.isNotEmpty(),
                        onSelectSpace = { viewModel.selectSpace(it) },
                        onAddSpace = { name, tint -> viewModel.addSpace(name, tint) },
                        onSelectTab = { viewModel.selectTab(it) },
                        onCloseTab = { viewModel.closeTab(it) },
                        onTogglePin = { viewModel.togglePinTab(it) },
                        onDuplicateTab = { viewModel.duplicateTab(it) },
                        onNewTab = { isPriv -> viewModel.openNewTab(isPrivate = isPriv) },
                        onCloseAll = { priv -> viewModel.closeAllTabs(priv) },
                        onReopenClosed = { viewModel.reopenLastClosedTab() },
                        onDismiss = { viewModel.dismissOverlay() },
                    )
                    BrowserOverlay.Launcher -> LauncherSheet(
                        initialQuery = if (activeTab.isNewTab) "" else activeTab.url,
                        defaultEngine = settings.searchEngine,
                        tabs = tabs,
                        bookmarks = bookmarks,
                        history = history,
                        notes = notes,
                        onNavigate = { viewModel.navigateInput(it) },
                        onSelectTab = { viewModel.selectTab(it) },
                        onNewTab = { priv -> viewModel.openNewTab(isPrivate = priv) },
                        onOpenAsk = { viewModel.openAskZephium() },
                        onOpenTasks = { viewModel.setOverlay(BrowserOverlay.Tasks) },
                        onOpenNotes = { viewModel.setOverlay(BrowserOverlay.Notes) },
                        onOpenShield = { viewModel.setOverlay(BrowserOverlay.Shield) },
                        onStartFocus = {
                            viewModel.startFocusSession(25)
                            viewModel.dismissOverlay()
                        },
                        onOpenSettings = { viewModel.setOverlay(BrowserOverlay.Settings) },
                        onCreateTask = { text -> viewModel.repo.addTaskFromNaturalInput(text) },
                        onDismiss = { viewModel.dismissOverlay() },
                    )
                    BrowserOverlay.AskZephium -> AskZephiumScreen(
                        provider = settings.aiProvider,
                        model = settings.aiModel,
                        activePageTitle = activeTab.title.takeUnless { activeTab.isNewTab },
                        activePageUrl = activeTab.url.takeUnless { activeTab.isNewTab },
                        messages = aiMessages,
                        isBusy = aiBusy,
                        onSend = { viewModel.sendAskMessage(it) },
                        onClear = { viewModel.clearAskConversation() },
                        onOpenSettings = { viewModel.setOverlay(BrowserOverlay.Settings) },
                        onDismiss = { viewModel.dismissOverlay() },
                    )
                    BrowserOverlay.Shield -> ShieldScreen(
                        stats = blockerStats,
                        blockerEnabled = settings.blockerEnabled,
                        currentSiteHost = currentHost,
                        currentSiteBlockedCount = activeTab.blockedCount,
                        currentSitePaused = viewModel.repo.blocker.isHostPaused(currentHost, settings.pausedBlockerSites),
                        onToggleGlobalBlocker = { enabled -> viewModel.updateSettings { it.copy(blockerEnabled = enabled) } },
                        onToggleCurrentSite = { viewModel.toggleBlockerForCurrentSite() },
                        onDismiss = { viewModel.dismissOverlay() },
                    )
                    BrowserOverlay.Tasks -> TasksScreen(
                        tasks = tasks,
                        activePageUrl = activeTab.url.takeUnless { activeTab.isNewTab },
                        activePageTitle = activeTab.title.takeUnless { activeTab.isNewTab },
                        onAddTask = { raw, link ->
                            viewModel.repo.addTaskFromNaturalInput(
                                raw = raw,
                                linkedUrl = if (link) activeTab.url else null,
                                linkedTitle = if (link) activeTab.title else null,
                            )
                        },
                        onToggleDone = { viewModel.repo.toggleTaskDone(it) },
                        onDeleteTask = { viewModel.repo.deleteTask(it) },
                        onOpenUrl = { viewModel.navigateInput(it) },
                        onDismiss = { viewModel.dismissOverlay() },
                    )
                    BrowserOverlay.Notes -> NotesScreen(
                        notes = notes,
                        onUpsertNote = { viewModel.repo.upsertNote(it) },
                        onDeleteNote = { viewModel.repo.deleteNote(it) },
                        onDismiss = { viewModel.dismissOverlay() },
                    )
                    BrowserOverlay.TimeFocus -> TimeFocusScreen(
                        siteTime = siteTime,
                        focusSession = focusSession,
                        focusedMinutesToday = focusedMinutesToday,
                        focusGoalMinutes = settings.focusGoalMinutes,
                        blockedSites = settings.focusBlockedSites,
                        onStartFocus = { mins -> viewModel.startFocusSession(mins) },
                        onStopFocus = { viewModel.stopFocusSession() },
                        onUpdateBlockedSites = { updated -> viewModel.updateSettings { it.copy(focusBlockedSites = updated) } },
                        onDismiss = { viewModel.dismissOverlay() },
                    )
                    is BrowserOverlay.Library -> LibraryScreen(
                        initialTab = current.initialTab,
                        bookmarks = bookmarks,
                        history = history,
                        downloads = downloads,
                        onOpenUrl = { viewModel.navigateInput(it) },
                        onDeleteBookmark = { viewModel.repo.deleteBookmark(it) },
                        onDeleteHistory = { viewModel.repo.deleteHistory(it) },
                        onClearHistory = { viewModel.repo.clearHistory() },
                        onDeleteDownload = { viewModel.repo.deleteDownload(it) },
                        onDismiss = { viewModel.dismissOverlay() },
                    )
                    BrowserOverlay.Settings -> SettingsScreen(
                        settings = settings,
                        readApiKey = { viewModel.readApiKey(it) },
                        onSaveApiKey = { provider, key -> viewModel.saveApiKey(provider, key) },
                        onUpdateSettings = { viewModel.updateSettings(it) },
                        onClearBrowsingData = {
                            viewModel.clearAllBrowsingData()
                        },
                        onDismiss = { viewModel.dismissOverlay() },
                    )
                    is BrowserOverlay.Reader -> ReaderModeScreen(
                        article = current.article,
                        onDismiss = { viewModel.dismissOverlay() },
                    )
                }
            }

            // Snackbar above bottom toolbar
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = if (settings.toolbarPosition == ToolbarPosition.BOTTOM) 72.dp else 16.dp),
            )

            // Fullscreen HTML5 video view
            fullscreenView?.let { customView ->
                Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = {
                            (customView.parent as? ViewGroup)?.removeView(customView)
                            customView
                        },
                    )
                }
            }
        }

        // Page Menu Bottom Sheet
        if (overlay is BrowserOverlay.PageMenu) {
            ModalBottomSheet(
                onDismissRequest = { viewModel.dismissOverlay() },
                containerColor = colors.surface,
            ) {
                PageMenuContent(
                    isNewTab = activeTab.isNewTab,
                    isBookmarked = isBookmarked,
                    isDesktopSite = activeTab.isDesktopSite,
                    canGoForward = activeTab.canGoForward,
                    onForward = {
                        viewModel.triggerGoForward()
                        viewModel.dismissOverlay()
                    },
                    onNewTab = { viewModel.openNewTab(isPrivate = false) },
                    onNewPrivateTab = { viewModel.openNewTab(isPrivate = true) },
                    onToggleBookmark = {
                        viewModel.toggleBookmarkCurrentTab()
                        viewModel.dismissOverlay()
                    },
                    onReader = {
                        viewModel.dismissOverlay()
                        viewModel.requestReaderMode()
                    },
                    onAsk = { viewModel.openAskZephium() },
                    onToggleDesktop = {
                        viewModel.toggleDesktopSite()
                        viewModel.dismissOverlay()
                    },
                    onFind = { viewModel.setOverlay(BrowserOverlay.FindInPage) },
                    onShare = {
                        shareUrl(context, activeTab.title, activeTab.url)
                        viewModel.dismissOverlay()
                    },
                    onCopy = {
                        copyText(context, activeTab.url)
                        viewModel.dismissOverlay()
                    },
                    onSaveTask = {
                        viewModel.savePageAsTask()
                        viewModel.dismissOverlay()
                    },
                    onCreateNote = { viewModel.createNoteForPage() },
                    onOpenBookmarks = { viewModel.setOverlay(BrowserOverlay.Library(0)) },
                    onOpenHistory = { viewModel.setOverlay(BrowserOverlay.Library(1)) },
                    onOpenTasks = { viewModel.setOverlay(BrowserOverlay.Tasks) },
                    onOpenNotes = { viewModel.setOverlay(BrowserOverlay.Notes) },
                    onOpenTime = { viewModel.setOverlay(BrowserOverlay.TimeFocus) },
                    onOpenSettings = { viewModel.setOverlay(BrowserOverlay.Settings) },
                )
            }
        }

        // SSL Certificate Refusal Dialog
        sslWarning?.let { warning ->
            AlertDialog(
                onDismissRequest = {
                    warning.onCancel()
                    viewModel.setSslWarning(null)
                },
                containerColor = colors.surface,
                icon = { Icon(Icons.Rounded.Warning, contentDescription = null, tint = colors.danger) },
                title = { Text("Connection is not private", color = colors.text) },
                text = {
                    Text(
                        "The certificate for ${SearchPolicy.displayHost(warning.url)} could not be verified. Leaving is recommended.",
                        color = colors.muted,
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            warning.onCancel()
                            viewModel.setSslWarning(null)
                        },
                    ) { Text("Go back", color = colors.accent) }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            warning.onProceed()
                            viewModel.setSslWarning(null)
                        },
                    ) { Text("Continue anyway", color = colors.danger) }
                },
            )
        }

        // Site Permission Dialog (Camera / Microphone)
        permissionRequest?.let { req ->
            AlertDialog(
                onDismissRequest = {
                    req.onDeny()
                    viewModel.setPermissionRequest(null)
                },
                containerColor = colors.surface,
                title = { Text("Permission request", color = colors.text) },
                text = {
                    Text(
                        "${req.origin} wants to use: ${req.permissions.joinToString(", ")}.",
                        color = colors.muted,
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            req.onGrant()
                            viewModel.setPermissionRequest(null)
                        },
                    ) { Text("Allow", color = colors.accent) }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            req.onDeny()
                            viewModel.setPermissionRequest(null)
                        },
                    ) { Text("Deny", color = colors.muted) }
                },
            )
        }
    }
}

@Composable
private fun BrowserToolbar(
    url: String,
    isPrivate: Boolean,
    isNewTab: Boolean,
    isLoading: Boolean,
    progress: Int,
    canGoBack: Boolean,
    blockedCount: Int,
    blockerEnabled: Boolean,
    tabCount: Int,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onOpenLauncher: () -> Unit,
    onReloadOrStop: () -> Unit,
    onOpenShield: () -> Unit,
    onOpenTabs: () -> Unit,
    onOpenMenu: () -> Unit,
    onOpenAsk: () -> Unit,
) {
    val colors = ZephiumTheme.colors
    val reduced = LocalReducedMotion.current
    val animatedProgress by animateFloatAsState(
        targetValue = if (isLoading) (progress / 100f).coerceIn(0.05f, 1f) else 0f,
        animationSpec = ZephiumMotion.easeOutTween(ZephiumMotion.BASE_MS, reduced = reduced),
        label = "loadProgress",
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.chrome),
    ) {
        if (isLoading && !isNewTab) {
            Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(colors.fill)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .height(2.dp)
                        .background(colors.accent),
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            // Back or Home
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .zephiumPressClickable(onClick = if (canGoBack) onBack else onHome),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (canGoBack) Icons.AutoMirrored.Rounded.ArrowBack else Icons.Rounded.Home,
                    contentDescription = if (canGoBack) "Back" else "Home",
                    tint = colors.labelSecondary,
                    modifier = Modifier.size(20.dp),
                )
            }

            // Address / Launcher pill
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(colors.fillActive)
                    .border(0.5.dp, colors.border, RoundedCornerShape(15.dp))
                    .zephiumPressClickable(onClick = onOpenLauncher)
                    .padding(horizontal = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Box(
                    modifier = Modifier.zephiumPressClickable(onClick = onOpenShield),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (isPrivate) Icons.Rounded.Lock else Icons.Rounded.Shield,
                        contentDescription = "Shield",
                        tint = when {
                            isPrivate -> colors.accent
                            blockerEnabled -> colors.success
                            else -> colors.faint
                        },
                        modifier = Modifier.size(16.dp),
                    )
                }
                Text(
                    text = when {
                        isNewTab -> "Search or enter URL"
                        else -> SearchPolicy.displayHost(url).ifBlank { url }
                    },
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = if (isNewTab) colors.muted else colors.text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (blockedCount > 0 && !isNewTab) {
                    Text(
                        text = "$blockedCount",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.success,
                    )
                }
                if (!isNewTab) {
                    Icon(
                        imageVector = if (isLoading) Icons.Rounded.Close else Icons.Rounded.Refresh,
                        contentDescription = if (isLoading) "Stop" else "Reload",
                        tint = colors.muted,
                        modifier = Modifier
                            .size(17.dp)
                            .zephiumOrbit(isLoading)
                            .zephiumPressClickable(onClick = onReloadOrStop),
                    )
                }
            }

            // Ask Zephium quick button
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .zephiumPressClickable(onClick = onOpenAsk),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = "Ask Zephium", tint = colors.accent, modifier = Modifier.size(19.dp))
            }

            // Tab switcher pill
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.4.dp, colors.labelSecondary, RoundedCornerShape(10.dp))
                    .zephiumPressClickable(onClick = onOpenTabs),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (tabCount > 99) "∞" else tabCount.toString(),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.text,
                )
            }

            // Menu button
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .zephiumPressClickable(onClick = onOpenMenu),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.MoreHoriz, contentDescription = "Menu", tint = colors.labelSecondary, modifier = Modifier.size(22.dp))
            }
        }
    }
}

@Composable
private fun FindInPageBar(
    query: String,
    matchInfo: Pair<Int, Int>,
    onQueryChange: (String) -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onClose: () -> Unit,
) {
    val colors = ZephiumTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.chrome)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(modifier = Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text("Find in page…", style = MaterialTheme.typography.bodyMedium, color = colors.faint)
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.text),
                cursorBrush = SolidColor(colors.accent),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Text(
            text = "${matchInfo.first}/${matchInfo.second}",
            style = MaterialTheme.typography.labelSmall,
            color = colors.muted,
        )
        Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Previous", tint = colors.text, modifier = Modifier.size(22.dp).zephiumPressClickable(onClick = onPrev))
        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Next", tint = colors.text, modifier = Modifier.size(22.dp).zephiumPressClickable(onClick = onNext))
        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = colors.muted, modifier = Modifier.size(20.dp).zephiumPressClickable(onClick = onClose))
    }
}

@Composable
private fun PageMenuContent(
    isNewTab: Boolean,
    isBookmarked: Boolean,
    isDesktopSite: Boolean,
    canGoForward: Boolean,
    onForward: () -> Unit,
    onNewTab: () -> Unit,
    onNewPrivateTab: () -> Unit,
    onToggleBookmark: () -> Unit,
    onReader: () -> Unit,
    onAsk: () -> Unit,
    onToggleDesktop: () -> Unit,
    onFind: () -> Unit,
    onShare: () -> Unit,
    onCopy: () -> Unit,
    onSaveTask: () -> Unit,
    onCreateNote: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenTasks: () -> Unit,
    onOpenNotes: () -> Unit,
    onOpenTime: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Quick action row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            MenuIconAction(Icons.Rounded.Add, "New tab", onNewTab)
            MenuIconAction(Icons.Rounded.Lock, "Private", onNewPrivateTab)
            if (!isNewTab) {
                MenuIconAction(if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder, "Bookmark", onToggleBookmark)
                MenuIconAction(Icons.Rounded.Share, "Share", onShare)
                MenuIconAction(Icons.Rounded.ContentCopy, "Copy", onCopy)
            }
            if (canGoForward) {
                MenuIconAction(Icons.AutoMirrored.Rounded.ArrowForward, "Forward", onForward)
            }
        }

        ZephiumHairline()

        if (!isNewTab) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                MenuIconAction(Icons.Rounded.MenuBook, "Reader", onReader)
                MenuIconAction(Icons.Rounded.AutoAwesome, "Ask", onAsk)
                MenuIconAction(Icons.Rounded.FindInPage, "Find", onFind)
                MenuIconAction(Icons.Rounded.DesktopWindows, if (isDesktopSite) "Mobile" else "Desktop", onToggleDesktop)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                MenuIconAction(Icons.Rounded.CheckCircleOutline, "Save task", onSaveTask)
                MenuIconAction(Icons.Rounded.Description, "New note", onCreateNote)
                Spacer(Modifier.width(58.dp))
                Spacer(Modifier.width(58.dp))
            }
            ZephiumHairline()
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            MenuIconAction(Icons.Rounded.BookmarkBorder, "Bookmarks", onOpenBookmarks)
            MenuIconAction(Icons.Rounded.History, "History", onOpenHistory)
            MenuIconAction(Icons.Rounded.CheckCircleOutline, "Tasks", onOpenTasks)
            MenuIconAction(Icons.Rounded.Description, "Notes", onOpenNotes)
            MenuIconAction(Icons.Rounded.Schedule, "Time", onOpenTime)
            MenuIconAction(Icons.Rounded.Settings, "Settings", onOpenSettings)
        }
    }
}

@Composable
private fun MenuIconAction(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    val colors = ZephiumTheme.colors
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(58.dp)
            .zephiumPressClickable(onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(colors.fill),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = label, tint = colors.text, modifier = Modifier.size(20.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.muted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun shareUrl(context: Context, title: String, url: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, title)
        putExtra(Intent.EXTRA_TEXT, url)
    }
    context.startActivity(Intent.createChooser(intent, "Share link"))
}

private fun copyText(context: Context, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText("URL", text))
    Toast.makeText(context, "Link copied", Toast.LENGTH_SHORT).show()
}
