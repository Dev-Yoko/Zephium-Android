package app.zephium.browser.data

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

class ZephiumRepository(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val db = ZephiumDatabase(appContext)
    val prefs = PreferencesStore(appContext)
    val secrets = SecretStore(appContext)
    val blocker = BlockerEngine(
        initialTotalBlocked = prefs.readBlockerTotal(),
        initialTodayBlocked = prefs.readBlockerToday(),
        onPersistCounts = { total, today -> prefs.saveBlockerCounts(total, today) },
    )
    val aiClient = AskZephiumClient()

    private val _settings = MutableStateFlow(prefs.load())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private val _spaces = MutableStateFlow<List<Space>>(emptyList())
    val spaces: StateFlow<List<Space>> = _spaces.asStateFlow()

    private val _bookmarks = MutableStateFlow<List<Bookmark>>(emptyList())
    val bookmarks: StateFlow<List<Bookmark>> = _bookmarks.asStateFlow()

    private val _history = MutableStateFlow<List<HistoryEntry>>(emptyList())
    val history: StateFlow<List<HistoryEntry>> = _history.asStateFlow()

    private val _downloads = MutableStateFlow<List<DownloadRecord>>(emptyList())
    val downloads: StateFlow<List<DownloadRecord>> = _downloads.asStateFlow()

    private val _tasks = MutableStateFlow<List<TaskItem>>(emptyList())
    val tasks: StateFlow<List<TaskItem>> = _tasks.asStateFlow()

    private val _notes = MutableStateFlow<List<NoteItem>>(emptyList())
    val notes: StateFlow<List<NoteItem>> = _notes.asStateFlow()

    private val _siteTime = MutableStateFlow<List<SiteTimeEntry>>(emptyList())
    val siteTime: StateFlow<List<SiteTimeEntry>> = _siteTime.asStateFlow()

    private val _focusedMinutesToday = MutableStateFlow(prefs.readFocusedMinutesToday())
    val focusedMinutesToday: StateFlow<Long> = _focusedMinutesToday.asStateFlow()

    init {
        reloadAll()
        scope.launch {
            blocker.loadBundledLists(appContext)
        }
    }

    private fun reloadAll() {
        _spaces.value = db.loadSpaces().ifEmpty {
            listOf(Space(BrowserTab.DEFAULT_SPACE_ID, "Personal", SpaceTint.GRAPHITE, 0))
        }
        _bookmarks.value = db.loadBookmarks()
        _history.value = db.loadHistory()
        _downloads.value = db.loadDownloads()
        _tasks.value = db.loadTasks()
        _notes.value = db.loadNotes()
        _siteTime.value = db.loadSiteTimeForDay(todayKey())
    }

    fun loadInitialTabs(): List<BrowserTab> = db.loadTabs()

    fun persistTabs(tabs: List<BrowserTab>) {
        scope.launch { db.saveTabs(tabs) }
    }

    fun updateSettings(transform: (AppSettings) -> AppSettings) {
        val next = transform(_settings.value)
        _settings.value = next
        prefs.save(next)
    }

    fun addSpace(name: String, tint: SpaceTint) {
        val clean = name.trim().ifEmpty { "Space" }
        val space = Space(name = clean, tint = tint, orderIndex = _spaces.value.size)
        _spaces.value = _spaces.value + space
        scope.launch { db.upsertSpace(space) }
    }

    fun deleteSpace(id: String) {
        if (_spaces.value.size <= 1) return
        _spaces.value = _spaces.value.filterNot { it.id == id }
        scope.launch { db.deleteSpace(id) }
    }

    fun toggleBookmark(title: String, url: String, isKeptSite: Boolean = false) {
        val existing = _bookmarks.value.firstOrNull { it.url == url }
        if (existing != null) {
            _bookmarks.value = _bookmarks.value.filterNot { it.id == existing.id }
            scope.launch { db.deleteBookmark(existing.id) }
        } else {
            val bookmark = Bookmark(
                title = title.ifBlank { SearchPolicy.displayHost(url).ifBlank { url } },
                url = url,
                folder = if (isKeptSite) "Kept" else "General",
                isKeptSite = isKeptSite,
            )
            _bookmarks.value = listOf(bookmark) + _bookmarks.value
            scope.launch { db.upsertBookmark(bookmark) }
        }
    }

    fun addKeptSite(title: String, url: String) {
        if (_bookmarks.value.any { it.url == url && it.isKeptSite }) return
        val existing = _bookmarks.value.firstOrNull { it.url == url }
        val updated = existing?.copy(isKeptSite = true, folder = "Kept") ?: Bookmark(
            title = title.ifBlank { SearchPolicy.displayHost(url) },
            url = url,
            folder = "Kept",
            isKeptSite = true,
        )
        _bookmarks.value = listOf(updated) + _bookmarks.value.filterNot { it.id == updated.id }
        scope.launch { db.upsertBookmark(updated) }
    }

    fun deleteBookmark(id: String) {
        _bookmarks.value = _bookmarks.value.filterNot { it.id == id }
        scope.launch { db.deleteBookmark(id) }
    }

    fun recordVisit(title: String, url: String, isPrivate: Boolean) {
        if (isPrivate || url.isBlank() || url == "zephium://newtab") return
        scope.launch {
            db.recordHistory(title, url)
            _history.value = db.loadHistory()
        }
    }

    fun deleteHistory(id: String) {
        _history.value = _history.value.filterNot { it.id == id }
        scope.launch { db.deleteHistoryEntry(id) }
    }

    fun clearHistory(sinceMillis: Long = 0L) {
        scope.launch {
            db.clearHistory(sinceMillis)
            _history.value = db.loadHistory()
        }
    }

    fun recordDownload(record: DownloadRecord) {
        _downloads.value = listOf(record) + _downloads.value
        scope.launch { db.insertDownload(record) }
    }

    fun deleteDownload(id: String) {
        _downloads.value = _downloads.value.filterNot { it.id == id }
        scope.launch { db.deleteDownload(id) }
    }

    fun addTaskFromNaturalInput(
        raw: String,
        linkedUrl: String? = null,
        linkedTitle: String? = null,
    ) {
        val parsed = NaturalTaskParser.parse(raw)
        if (parsed.title.isBlank()) return
        val task = TaskItem(
            title = parsed.title,
            priority = parsed.priority,
            dueDateIso = parsed.dueDateIso,
            dueTimeLabel = parsed.dueTimeLabel,
            linkedUrl = linkedUrl?.takeIf { it.isNotBlank() && it != "zephium://newtab" },
            linkedTitle = linkedTitle?.takeIf { it.isNotBlank() },
        )
        _tasks.value = listOf(task) + _tasks.value
        scope.launch { db.upsertTask(task) }
    }

    fun updateTask(task: TaskItem) {
        _tasks.value = _tasks.value.map { if (it.id == task.id) task else it }
        scope.launch { db.upsertTask(task) }
    }

    fun toggleTaskDone(id: String) {
        val target = _tasks.value.firstOrNull { it.id == id } ?: return
        updateTask(target.copy(isDone = !target.isDone))
    }

    fun deleteTask(id: String) {
        _tasks.value = _tasks.value.filterNot { it.id == id }
        scope.launch { db.deleteTask(id) }
    }

    fun upsertNote(note: NoteItem) {
        val stamped = note.copy(updatedAt = System.currentTimeMillis())
        _notes.value = listOf(stamped) + _notes.value.filterNot { it.id == stamped.id }
        scope.launch { db.upsertNote(stamped) }
    }

    fun deleteNote(id: String) {
        _notes.value = _notes.value.filterNot { it.id == id }
        scope.launch { db.deleteNote(id) }
    }

    fun addSiteTimeSeconds(domain: String, seconds: Long) {
        if (domain.isBlank() || seconds <= 0L) return
        val key = todayKey()
        scope.launch {
            db.addSiteTime(domain, key, seconds)
            _siteTime.value = db.loadSiteTimeForDay(key)
        }
    }

    fun recordFocusedSeconds(seconds: Long) {
        prefs.addFocusedSecondsToday(seconds)
        _focusedMinutesToday.value = prefs.readFocusedMinutesToday()
    }

    fun todayKey(): String = LocalDate.now().toString()
}
