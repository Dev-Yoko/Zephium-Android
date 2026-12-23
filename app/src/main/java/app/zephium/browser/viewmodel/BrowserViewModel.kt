package app.zephium.browser.viewmodel

import android.app.Application
import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.webkit.URLUtil
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.zephium.browser.ZephiumApplication
import app.zephium.browser.data.AiMessage
import app.zephium.browser.data.AiProvider
import app.zephium.browser.data.AppSettings
import app.zephium.browser.data.BrowserOverlay
import app.zephium.browser.data.BrowserTab
import app.zephium.browser.data.ClosedTabRecord
import app.zephium.browser.data.DownloadRecord
import app.zephium.browser.data.FocusSession
import app.zephium.browser.data.NoteItem
import app.zephium.browser.data.NoteTint
import app.zephium.browser.data.ReaderArticle
import app.zephium.browser.data.SearchEngine
import app.zephium.browser.data.SearchPolicy
import app.zephium.browser.data.SitePermissionRequest
import app.zephium.browser.data.SpaceTint
import app.zephium.browser.data.SslWarningState
import app.zephium.browser.data.TaskItem
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BrowserViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as ZephiumApplication
    val repo = app.repository

    val settings = repo.settings
    val spaces = repo.spaces
    val bookmarks = repo.bookmarks
    val history = repo.history
    val downloads = repo.downloads
    val tasks = repo.tasks
    val notes = repo.notes
    val siteTime = repo.siteTime
    val focusedMinutesToday = repo.focusedMinutesToday
    val blockerStats = repo.blocker.stats

    private val _tabs = MutableStateFlow<List<BrowserTab>>(emptyList())
    val tabs: StateFlow<List<BrowserTab>> = _tabs.asStateFlow()

    private val _activeTabId = MutableStateFlow("")
    val activeTabId: StateFlow<String> = _activeTabId.asStateFlow()

    private val _activeSpaceId = MutableStateFlow(BrowserTab.DEFAULT_SPACE_ID)
    val activeSpaceId: StateFlow<String> = _activeSpaceId.asStateFlow()

    private val _overlay = MutableStateFlow<BrowserOverlay>(BrowserOverlay.None)
    val overlay: StateFlow<BrowserOverlay> = _overlay.asStateFlow()

    private val _recentlyClosed = MutableStateFlow<List<ClosedTabRecord>>(emptyList())
    val recentlyClosed: StateFlow<List<ClosedTabRecord>> = _recentlyClosed.asStateFlow()

    private val _focusSession = MutableStateFlow(FocusSession())
    val focusSession: StateFlow<FocusSession> = _focusSession.asStateFlow()

    private val _aiMessages = MutableStateFlow<List<AiMessage>>(emptyList())
    val aiMessages: StateFlow<List<AiMessage>> = _aiMessages.asStateFlow()

    private val _aiBusy = MutableStateFlow(false)
    val aiBusy: StateFlow<Boolean> = _aiBusy.asStateFlow()

    private val _findQuery = MutableStateFlow("")
    val findQuery: StateFlow<String> = _findQuery.asStateFlow()

    private val _findMatchInfo = MutableStateFlow(0 to 0)
    val findMatchInfo: StateFlow<Pair<Int, Int>> = _findMatchInfo.asStateFlow()

    private val _sslWarning = MutableStateFlow<SslWarningState?>(null)
    val sslWarning: StateFlow<SslWarningState?> = _sslWarning.asStateFlow()

    private val _permissionRequest = MutableStateFlow<SitePermissionRequest?>(null)
    val permissionRequest: StateFlow<SitePermissionRequest?> = _permissionRequest.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<Pair<String, (() -> Unit)?>?>(null)
    val snackbarMessage: StateFlow<Pair<String, (() -> Unit)?>?> = _snackbarMessage.asStateFlow()

    // Non-persisted trigger counters sent to the active WebView host
    private val _webCommand = MutableStateFlow<WebCommand?>(null)
    val webCommand: StateFlow<WebCommand?> = _webCommand.asStateFlow()

    private var lastExtractedPageText: String = ""
    private var focusTickerJob: Job? = null
    private var siteTimeJob: Job? = null

    val activeTab: StateFlow<BrowserTab> = combine(_tabs, _activeTabId) { list, id ->
        list.firstOrNull { it.id == id } ?: list.firstOrNull() ?: BrowserTab(id = "bootstrap")
    }.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        BrowserTab(id = "bootstrap"),
    )

    init {
        val restored = repo.loadInitialTabs()
        if (restored.isNotEmpty()) {
            _tabs.value = restored
            _activeTabId.value = restored.last().id
            _activeSpaceId.value = restored.last().spaceId
        } else {
            val starter = BrowserTab(spaceId = BrowserTab.DEFAULT_SPACE_ID)
            _tabs.value = listOf(starter)
            _activeTabId.value = starter.id
            repo.persistTabs(_tabs.value)
        }
        startSiteTimeTicker()
    }

    private fun startSiteTimeTicker() {
        siteTimeJob?.cancel()
        siteTimeJob = viewModelScope.launch {
            while (true) {
                delay(15_000L)
                val tab = activeTab.value
                if (!tab.isPrivate && !tab.isNewTab && settings.value.enableTime) {
                    val host = SearchPolicy.displayHost(tab.url)
                    if (host.isNotBlank()) {
                        repo.addSiteTimeSeconds(host, 15L)
                    }
                }
            }
        }
    }

    fun selectSpace(spaceId: String) {
        _activeSpaceId.value = spaceId
        val spaceTab = _tabs.value.lastOrNull { it.spaceId == spaceId && !it.isPrivate }
        if (spaceTab != null) {
            selectTab(spaceTab.id)
        } else {
            openNewTab(isPrivate = false, spaceId = spaceId)
        }
    }

    fun openNewTab(
        url: String = "",
        isPrivate: Boolean = false,
        spaceId: String = _activeSpaceId.value,
    ): String {
        val tab = BrowserTab(
            spaceId = spaceId,
            url = url,
            title = if (url.isBlank()) "New Tab" else SearchPolicy.displayHost(url),
            isPrivate = isPrivate,
            lastActiveAt = System.currentTimeMillis(),
        )
        _tabs.value = _tabs.value + tab
        _activeTabId.value = tab.id
        if (!isPrivate) _activeSpaceId.value = spaceId
        _overlay.value = BrowserOverlay.None
        persistNormalTabs()
        return tab.id
    }

    fun selectTab(tabId: String) {
        val target = _tabs.value.firstOrNull { it.id == tabId } ?: return
        _activeTabId.value = target.id
        if (!target.isPrivate) _activeSpaceId.value = target.spaceId
        _tabs.value = _tabs.value.map {
            if (it.id == tabId) it.copy(isSleeping = false, lastActiveAt = System.currentTimeMillis()) else it
        }
        _overlay.value = BrowserOverlay.None
    }

    fun closeTab(tabId: String) {
        val current = _tabs.value
        val target = current.firstOrNull { it.id == tabId } ?: return
        if (!target.isPrivate) {
            _recentlyClosed.value = (listOf(ClosedTabRecord(target)) + _recentlyClosed.value).take(20)
            showSnackbar("Closed ${target.title.take(28)}") { reopenLastClosedTab() }
        }
        val remaining = current.filterNot { it.id == tabId }
        if (remaining.isEmpty()) {
            val replacement = BrowserTab(spaceId = _activeSpaceId.value, isPrivate = target.isPrivate)
            _tabs.value = listOf(replacement)
            _activeTabId.value = replacement.id
        } else {
            _tabs.value = remaining
            if (_activeTabId.value == tabId) {
                _activeTabId.value = remaining.last().id
            }
        }
        persistNormalTabs()
    }

    fun reopenLastClosedTab() {
        val last = _recentlyClosed.value.firstOrNull() ?: return
        _recentlyClosed.value = _recentlyClosed.value.drop(1)
        val restored = last.tab.copy(isSleeping = false, lastActiveAt = System.currentTimeMillis())
        _tabs.value = _tabs.value + restored
        _activeTabId.value = restored.id
        _overlay.value = BrowserOverlay.None
        persistNormalTabs()
    }

    fun closeAllTabs(privateOnly: Boolean) {
        val remaining = _tabs.value.filter { it.isPrivate != privateOnly }
        _tabs.value = remaining.ifEmpty {
            listOf(BrowserTab(spaceId = _activeSpaceId.value, isPrivate = privateOnly))
        }
        _activeTabId.value = _tabs.value.last().id
        persistNormalTabs()
    }

    fun togglePinTab(tabId: String) {
        _tabs.value = _tabs.value.map {
            if (it.id == tabId) it.copy(isPinned = !it.isPinned) else it
        }
        persistNormalTabs()
    }

    fun duplicateTab(tabId: String) {
        val source = _tabs.value.firstOrNull { it.id == tabId } ?: return
        openNewTab(url = source.url, isPrivate = source.isPrivate, spaceId = source.spaceId)
    }

    fun navigateInput(rawInput: String, openInNewTab: Boolean = false) {
        val s = settings.value
        val resolved = SearchPolicy.classify(
            input = rawInput,
            defaultEngine = s.searchEngine,
            customTemplate = s.customSearchTemplate,
        ) ?: return

        if (openInNewTab) {
            openNewTab(url = resolved, isPrivate = activeTab.value.isPrivate)
        } else {
            updateActiveTab {
                it.copy(
                    url = resolved,
                    title = SearchPolicy.displayHost(resolved).ifBlank { resolved },
                    isLoading = true,
                    progress = 8,
                    blockedCount = 0,
                    isSleeping = false,
                )
            }
            _overlay.value = BrowserOverlay.None
        }
    }

    fun goHomeNewTab() {
        updateActiveTab {
            it.copy(url = "", title = "New Tab", isLoading = false, progress = 0, canGoBack = false, canGoForward = false)
        }
        _overlay.value = BrowserOverlay.None
    }

    fun updateTabState(
        tabId: String,
        url: String? = null,
        title: String? = null,
        progress: Int? = null,
        isLoading: Boolean? = null,
        canGoBack: Boolean? = null,
        canGoForward: Boolean? = null,
    ) {
        val currentList = _tabs.value
        var changed = false
        val updated = currentList.map { tab ->
            if (tab.id != tabId) {
                tab
            } else {
                changed = true
                tab.copy(
                    url = url ?: tab.url,
                    title = title?.takeIf { it.isNotBlank() } ?: tab.title,
                    progress = progress ?: tab.progress,
                    isLoading = isLoading ?: tab.isLoading,
                    canGoBack = canGoBack ?: tab.canGoBack,
                    canGoForward = canGoForward ?: tab.canGoForward,
                )
            }
        }
        if (changed) {
            _tabs.value = updated
            if (isLoading == false) {
                persistNormalTabs()
                updated.firstOrNull { it.id == tabId }?.let { finished ->
                    repo.recordVisit(finished.title, finished.url, finished.isPrivate)
                }
            }
        }
    }

    fun incrementTabBlocked(tabId: String, requestUrl: String) {
        repo.blocker.recordBlocked(requestUrl)
        _tabs.value = _tabs.value.map {
            if (it.id == tabId) it.copy(blockedCount = it.blockedCount + 1) else it
        }
    }

    fun toggleDesktopSite() {
        updateActiveTab { it.copy(isDesktopSite = !it.isDesktopSite) }
        emitWebCommand(WebCommand.Reload)
        persistNormalTabs()
    }

    fun triggerGoBack() = emitWebCommand(WebCommand.GoBack)
    fun triggerGoForward() = emitWebCommand(WebCommand.GoForward)
    fun triggerReloadOrStop() {
        if (activeTab.value.isLoading) emitWebCommand(WebCommand.Stop) else emitWebCommand(WebCommand.Reload)
    }

    fun triggerFindInPage(query: String) {
        _findQuery.value = query
        emitWebCommand(WebCommand.FindAll(query))
    }

    fun triggerFindNext(forward: Boolean) = emitWebCommand(WebCommand.FindNext(forward))

    fun clearFindInPage() {
        _findQuery.value = ""
        _findMatchInfo.value = 0 to 0
        emitWebCommand(WebCommand.ClearFind)
        if (_overlay.value is BrowserOverlay.FindInPage) {
            _overlay.value = BrowserOverlay.None
        }
    }

    fun updateFindMatches(activeOrdinal: Int, count: Int) {
        _findMatchInfo.value = (if (count > 0) activeOrdinal + 1 else 0) to count
    }

    fun requestReaderMode() {
        emitWebCommand(WebCommand.ExtractReader)
    }

    fun showReaderArticle(article: ReaderArticle) {
        _overlay.value = BrowserOverlay.Reader(article)
    }

    fun updatePageText(text: String) {
        lastExtractedPageText = text
    }

    fun openAskZephium() {
        if (!activeTab.value.isNewTab) {
            emitWebCommand(WebCommand.ExtractPageText)
        }
        _overlay.value = BrowserOverlay.AskZephium
    }

    fun sendAskMessage(prompt: String) {
        val clean = prompt.trim()
        if (clean.isEmpty() || _aiBusy.value) return
        val userMsg = AiMessage(role = "user", content = clean)
        val nextConversation = _aiMessages.value + userMsg
        _aiMessages.value = nextConversation
        _aiBusy.value = true

        val s = settings.value
        val tab = activeTab.value
        val apiKey = repo.secrets.readApiKey(s.aiProvider)

        viewModelScope.launch {
            val result = repo.aiClient.ask(
                provider = s.aiProvider,
                baseUrl = s.aiBaseUrl,
                model = s.aiModel,
                apiKey = apiKey,
                conversation = nextConversation,
                pageTitle = tab.title.takeUnless { tab.isNewTab },
                pageUrl = tab.url.takeUnless { tab.isNewTab },
                pageText = lastExtractedPageText.takeUnless { tab.isNewTab },
            )
            _aiBusy.value = false
            val reply = result.fold(
                onSuccess = { AiMessage(role = "assistant", content = it) },
                onFailure = { AiMessage(role = "assistant", content = it.message ?: "Request failed.", isError = true) },
            )
            _aiMessages.value = _aiMessages.value + reply
        }
    }

    fun clearAskConversation() {
        _aiMessages.value = emptyList()
    }

    fun toggleBlockerForCurrentSite() {
        val host = SearchPolicy.displayHost(activeTab.value.url)
        if (host.isBlank()) return
        repo.updateSettings { s ->
            val next = s.pausedBlockerSites.toMutableSet()
            if (!next.add(host)) next.remove(host)
            s.copy(pausedBlockerSites = next)
        }
        emitWebCommand(WebCommand.Reload)
    }

    fun startFocusSession(minutes: Int, label: String = "Focus round") {
        focusTickerJob?.cancel()
        val now = System.currentTimeMillis()
        val durationMs = minutes.coerceIn(1, 180) * 60_000L
        _focusSession.value = FocusSession(
            isActive = true,
            durationMinutes = minutes,
            startedAtMillis = now,
            endsAtMillis = now + durationMs,
            label = label,
        )
        showSnackbar("Focus started for $minutes min")
        focusTickerJob = viewModelScope.launch {
            while (true) {
                delay(1_000L)
                val session = _focusSession.value
                if (!session.isActive) break
                val remaining = session.remainingSeconds()
                if (remaining <= 0L) {
                    repo.recordFocusedSeconds(session.durationMinutes * 60L)
                    _focusSession.value = FocusSession()
                    showSnackbar("Focus round complete!")
                    break
                }
            }
        }
    }

    fun stopFocusSession() {
        focusTickerJob?.cancel()
        val session = _focusSession.value
        if (session.isActive) {
            val elapsedSec = ((System.currentTimeMillis() - session.startedAtMillis) / 1000L).coerceAtLeast(0L)
            if (elapsedSec >= 30L) {
                repo.recordFocusedSeconds(elapsedSec)
            }
        }
        _focusSession.value = FocusSession()
    }

    fun isSiteFocusBlocked(url: String): Boolean {
        if (!_focusSession.value.isActive) return false
        val host = SearchPolicy.displayHost(url)
        if (host.isBlank()) return false
        return settings.value.focusBlockedSites.any { blocked ->
            val clean = blocked.lowercase().removePrefix("www.")
            host == clean || host.endsWith(".$clean")
        }
    }

    fun enqueueDownload(url: String, contentDisposition: String?, mimeType: String?) {
        val fileName = URLUtil.guessFileName(url, contentDisposition, mimeType)
        val context = getApplication<Application>()
        val downloadId = runCatching {
            val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            val req = DownloadManager.Request(Uri.parse(url))
                .setTitle(fileName)
                .setMimeType(mimeType)
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
            dm.enqueue(req)
        }.getOrDefault(-1L)

        repo.recordDownload(
            DownloadRecord(
                fileName = fileName,
                url = url,
                mimeType = mimeType ?: "*/*",
                systemDownloadId = downloadId,
                status = if (downloadId >= 0L) "Downloading" else "Failed",
            ),
        )
        Toast.makeText(
            context,
            if (downloadId >= 0L) "Downloading $fileName" else "Unable to start download",
            Toast.LENGTH_SHORT,
        ).show()
    }

    fun saveApiKey(provider: AiProvider, key: String) {
        repo.secrets.saveApiKey(provider, key)
    }

    fun readApiKey(provider: AiProvider): String = repo.secrets.readApiKey(provider)

    fun setOverlay(next: BrowserOverlay) {
        _overlay.value = next
    }

    fun dismissOverlay() {
        _overlay.value = BrowserOverlay.None
    }

    fun setSslWarning(warning: SslWarningState?) {
        _sslWarning.value = warning
    }

    fun setPermissionRequest(request: SitePermissionRequest?) {
        _permissionRequest.value = request
    }

    fun showSnackbar(message: String, undoAction: (() -> Unit)? = null) {
        _snackbarMessage.value = message to undoAction
    }

    fun consumeSnackbar() {
        _snackbarMessage.value = null
    }

    fun consumeWebCommand() {
        _webCommand.value = null
    }

    fun addSpace(name: String, tint: SpaceTint) = repo.addSpace(name, tint)
    fun deleteSpace(id: String) = repo.deleteSpace(id)
    fun toggleBookmarkCurrentTab() {
        val tab = activeTab.value
        if (tab.isNewTab) return
        val wasBookmarked = bookmarks.value.any { it.url == tab.url }
        repo.toggleBookmark(tab.title, tab.url)
        showSnackbar(if (wasBookmarked) "Removed bookmark" else "Saved to Bookmarks")
    }

    fun savePageAsTask() {
        val tab = activeTab.value
        if (tab.isNewTab) return
        repo.addTaskFromNaturalInput(tab.title, linkedUrl = tab.url, linkedTitle = tab.title)
        showSnackbar("Added task from page")
    }

    fun createNoteForPage() {
        val tab = activeTab.value
        val note = NoteItem(
            title = if (tab.isNewTab) "Untitled note" else tab.title.take(60),
            content = if (tab.isNewTab) "" else "# ${tab.title}\n\nSource: ${tab.url}\n\n",
            tint = NoteTint.NONE,
            linkedUrl = tab.url.takeUnless { tab.isNewTab },
        )
        repo.upsertNote(note)
        _overlay.value = BrowserOverlay.Notes
    }

    fun updateSettings(transform: (AppSettings) -> AppSettings) = repo.updateSettings(transform)
    fun selectSearchEngine(engine: SearchEngine) = repo.updateSettings { it.copy(searchEngine = engine) }

    fun clearAllBrowsingData() {
        repo.clearHistory()
        runCatching {
            android.webkit.CookieManager.getInstance().removeAllCookies(null)
            android.webkit.CookieManager.getInstance().flush()
            android.webkit.WebStorage.getInstance().deleteAllData()
        }
        emitWebCommand(WebCommand.ClearBrowsingData)
        showSnackbar("Cleared history, cookies & cache")
    }

    fun handleIncomingUrl(rawUrl: String) {
        if (rawUrl.isBlank()) return
        if (SearchPolicy.isSafeNavigationUrl(rawUrl)) {
            openNewTab(url = rawUrl)
        } else {
            navigateInput(rawUrl, openInNewTab = true)
        }
    }

    fun completeOnboarding(displayName: String, engine: SearchEngine, themePresetId: String) {
        repo.updateSettings {
            it.copy(
                onboardingCompleted = true,
                displayName = displayName.trim(),
                searchEngine = engine,
                themePresetId = themePresetId,
            )
        }
    }

    private fun updateActiveTab(transform: (BrowserTab) -> BrowserTab) {
        val targetId = _activeTabId.value
        _tabs.value = _tabs.value.map { if (it.id == targetId) transform(it) else it }
    }

    private fun emitWebCommand(command: WebCommand) {
        _webCommand.value = command
    }

    private fun persistNormalTabs() {
        repo.persistTabs(_tabs.value)
    }

    sealed interface WebCommand {
        data object GoBack : WebCommand
        data object GoForward : WebCommand
        data object Reload : WebCommand
        data object Stop : WebCommand
        data class FindAll(val query: String) : WebCommand
        data class FindNext(val forward: Boolean) : WebCommand
        data object ClearFind : WebCommand
        data object ExtractReader : WebCommand
        data object ExtractPageText : WebCommand
        data object ClearBrowsingData : WebCommand
    }
}
