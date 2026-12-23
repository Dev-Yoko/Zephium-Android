package app.zephium.browser.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import org.json.JSONArray
import org.json.JSONObject

/**
 * Durable SQLite store replacing Zephium desktop's `zephium-store` actor.
 * Enables WAL mode for concurrent reads/writes and strictly excludes private tabs
 * from durable session, history, and favicon tables.
 */
class ZephiumDatabase(context: Context) : SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.enableWriteAheadLogging()
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE spaces (
                id TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                tint TEXT NOT NULL,
                order_index INTEGER NOT NULL
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE TABLE tabs (
                id TEXT PRIMARY KEY,
                space_id TEXT NOT NULL,
                url TEXT NOT NULL,
                title TEXT NOT NULL,
                is_pinned INTEGER NOT NULL DEFAULT 0,
                is_desktop INTEGER NOT NULL DEFAULT 0,
                last_active_at INTEGER NOT NULL
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE TABLE bookmarks (
                id TEXT PRIMARY KEY,
                title TEXT NOT NULL,
                url TEXT NOT NULL,
                folder TEXT NOT NULL,
                is_kept_site INTEGER NOT NULL DEFAULT 0,
                created_at INTEGER NOT NULL
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE TABLE history (
                id TEXT PRIMARY KEY,
                title TEXT NOT NULL,
                url TEXT NOT NULL,
                visited_at INTEGER NOT NULL,
                visit_count INTEGER NOT NULL DEFAULT 1
            )
            """.trimIndent(),
        )
        db.execSQL("CREATE INDEX idx_history_visited ON history(visited_at DESC)")
        db.execSQL(
            """
            CREATE TABLE downloads (
                id TEXT PRIMARY KEY,
                file_name TEXT NOT NULL,
                url TEXT NOT NULL,
                mime_type TEXT NOT NULL,
                total_bytes INTEGER NOT NULL,
                system_download_id INTEGER NOT NULL,
                status TEXT NOT NULL,
                created_at INTEGER NOT NULL
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE TABLE tasks (
                id TEXT PRIMARY KEY,
                title TEXT NOT NULL,
                is_done INTEGER NOT NULL DEFAULT 0,
                priority INTEGER NOT NULL DEFAULT 0,
                due_date_iso TEXT,
                due_time_label TEXT,
                linked_url TEXT,
                linked_title TEXT,
                list_name TEXT NOT NULL,
                subtasks_json TEXT NOT NULL DEFAULT '[]',
                created_at INTEGER NOT NULL
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE TABLE notes (
                id TEXT PRIMARY KEY,
                title TEXT NOT NULL,
                content TEXT NOT NULL,
                tint TEXT NOT NULL,
                linked_url TEXT,
                updated_at INTEGER NOT NULL
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE TABLE site_time (
                domain TEXT NOT NULL,
                day_key TEXT NOT NULL,
                seconds INTEGER NOT NULL,
                PRIMARY KEY (domain, day_key)
            )
            """.trimIndent(),
        )

        seedDefaults(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Forward migrations go here as schema evolves.
    }

    private fun seedDefaults(db: SQLiteDatabase) {
        val spaces = listOf(
            Space(BrowserTab.DEFAULT_SPACE_ID, "Personal", SpaceTint.GRAPHITE, 0),
            Space(BrowserTab.WORK_SPACE_ID, "Work", SpaceTint.SKY, 1),
        )
        spaces.forEach { space ->
            db.insert(
                "spaces",
                null,
                ContentValues().apply {
                    put("id", space.id)
                    put("name", space.name)
                    put("tint", space.tint.id)
                    put("order_index", space.orderIndex)
                },
            )
        }

        val keptSites = listOf(
            "GitHub" to "https://github.com",
            "YouTube" to "https://youtube.com",
            "Wikipedia" to "https://wikipedia.org",
            "Hacker News" to "https://news.ycombinator.com",
            "Gmail" to "https://mail.google.com",
            "Notion" to "https://notion.so",
            "Linear" to "https://linear.app",
            "ChatGPT" to "https://chatgpt.com",
        )
        val now = System.currentTimeMillis()
        keptSites.forEachIndexed { idx, (title, url) ->
            db.insert(
                "bookmarks",
                null,
                ContentValues().apply {
                    put("id", "kept_$idx")
                    put("title", title)
                    put("url", url)
                    put("folder", "Kept")
                    put("is_kept_site", 1)
                    put("created_at", now + idx)
                },
            )
        }

        // Starter note showcasing Zephium Markdown Notes
        db.insert(
            "notes",
            null,
            ContentValues().apply {
                put("id", "welcome_note")
                put("title", "Welcome to Zephium")
                put(
                    "content",
                    """
                    # Welcome to Zephium for Android

                    Notes sit right beside your browsing. Each one supports **Markdown**:

                    - Tap **New tab** to see the Sky, today's focus progress, and trackers blocked.
                    - Tap the **address bar** for Zephium's Command Launcher (`!g`, `!d`, `@tabs`, `@history`, `>`).
                    - Enable **Ask Zephium** in Settings with your own API key (OpenAI, Anthropic, Gemini, Ollama, and more).

                    > Private tabs never persist history, tabs, or cookies.
                    """.trimIndent(),
                )
                put("tint", NoteTint.SKY.id)
                put("linked_url", "https://zephium.app")
                put("updated_at", now)
            },
        )
    }

    fun loadSpaces(): List<Space> {
        val result = mutableListOf<Space>()
        readableDatabase.rawQuery("SELECT id, name, tint, order_index FROM spaces ORDER BY order_index ASC", null).use { c ->
            while (c.moveToNext()) {
                result.add(
                    Space(
                        id = c.getString(0),
                        name = c.getString(1),
                        tint = SpaceTint.fromId(c.getString(2)),
                        orderIndex = c.getInt(3),
                    ),
                )
            }
        }
        return result
    }

    fun upsertSpace(space: Space) {
        writableDatabase.insertWithOnConflict(
            "spaces",
            null,
            ContentValues().apply {
                put("id", space.id)
                put("name", space.name)
                put("tint", space.tint.id)
                put("order_index", space.orderIndex)
            },
            SQLiteDatabase.CONFLICT_REPLACE,
        )
    }

    fun deleteSpace(id: String) {
        writableDatabase.delete("spaces", "id = ?", arrayOf(id))
    }

    fun loadTabs(): List<BrowserTab> {
        val result = mutableListOf<BrowserTab>()
        readableDatabase.rawQuery(
            "SELECT id, space_id, url, title, is_pinned, is_desktop, last_active_at FROM tabs ORDER BY is_pinned DESC, last_active_at ASC",
            null,
        ).use { c ->
            while (c.moveToNext()) {
                result.add(
                    BrowserTab(
                        id = c.getString(0),
                        spaceId = c.getString(1),
                        url = c.getString(2),
                        title = c.getString(3),
                        isPrivate = false,
                        isPinned = c.getInt(4) == 1,
                        isDesktopSite = c.getInt(5) == 1,
                        isSleeping = c.getString(2).isNotBlank(),
                        lastActiveAt = c.getLong(6),
                    ),
                )
            }
        }
        return result
    }

    fun saveTabs(tabs: List<BrowserTab>) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete("tabs", null, null)
            // Strictly exclude private tabs from durable storage.
            tabs.filterNot { it.isPrivate }.forEach { tab ->
                db.insert(
                    "tabs",
                    null,
                    ContentValues().apply {
                        put("id", tab.id)
                        put("space_id", tab.spaceId)
                        put("url", tab.url)
                        put("title", tab.title)
                        put("is_pinned", if (tab.isPinned) 1 else 0)
                        put("is_desktop", if (tab.isDesktopSite) 1 else 0)
                        put("last_active_at", tab.lastActiveAt)
                    },
                )
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun loadBookmarks(): List<Bookmark> {
        val result = mutableListOf<Bookmark>()
        readableDatabase.rawQuery(
            "SELECT id, title, url, folder, is_kept_site, created_at FROM bookmarks ORDER BY is_kept_site DESC, created_at DESC",
            null,
        ).use { c ->
            while (c.moveToNext()) {
                result.add(
                    Bookmark(
                        id = c.getString(0),
                        title = c.getString(1),
                        url = c.getString(2),
                        folder = c.getString(3),
                        isKeptSite = c.getInt(4) == 1,
                        createdAt = c.getLong(5),
                    ),
                )
            }
        }
        return result
    }

    fun upsertBookmark(bookmark: Bookmark) {
        writableDatabase.insertWithOnConflict(
            "bookmarks",
            null,
            ContentValues().apply {
                put("id", bookmark.id)
                put("title", bookmark.title)
                put("url", bookmark.url)
                put("folder", bookmark.folder)
                put("is_kept_site", if (bookmark.isKeptSite) 1 else 0)
                put("created_at", bookmark.createdAt)
            },
            SQLiteDatabase.CONFLICT_REPLACE,
        )
    }

    fun deleteBookmark(id: String) {
        writableDatabase.delete("bookmarks", "id = ?", arrayOf(id))
    }

    fun loadHistory(limit: Int = 300): List<HistoryEntry> {
        val result = mutableListOf<HistoryEntry>()
        readableDatabase.rawQuery(
            "SELECT id, title, url, visited_at, visit_count FROM history ORDER BY visited_at DESC LIMIT ?",
            arrayOf(limit.toString()),
        ).use { c ->
            while (c.moveToNext()) {
                result.add(
                    HistoryEntry(
                        id = c.getString(0),
                        title = c.getString(1),
                        url = c.getString(2),
                        visitedAt = c.getLong(3),
                        visitCount = c.getInt(4),
                    ),
                )
            }
        }
        return result
    }

    fun recordHistory(title: String, url: String) {
        if (!SearchPolicy.isSafeNavigationUrl(url) || url == "zephium://newtab") return
        val db = writableDatabase
        val now = System.currentTimeMillis()
        val existingId: Pair<String, Int>? = db.rawQuery(
            "SELECT id, visit_count FROM history WHERE url = ? LIMIT 1",
            arrayOf(url),
        ).use { c ->
            if (c.moveToFirst()) c.getString(0) to c.getInt(1) else null
        }

        if (existingId != null) {
            db.update(
                "history",
                ContentValues().apply {
                    put("title", title.ifBlank { url })
                    put("visited_at", now)
                    put("visit_count", existingId.second + 1)
                },
                "id = ?",
                arrayOf(existingId.first),
            )
        } else {
            db.insert(
                "history",
                null,
                ContentValues().apply {
                    put("id", java.util.UUID.randomUUID().toString())
                    put("title", title.ifBlank { url })
                    put("url", url)
                    put("visited_at", now)
                    put("visit_count", 1)
                },
            )
        }
    }

    fun deleteHistoryEntry(id: String) {
        writableDatabase.delete("history", "id = ?", arrayOf(id))
    }

    fun clearHistory(sinceMillis: Long = 0L) {
        if (sinceMillis <= 0L) {
            writableDatabase.delete("history", null, null)
        } else {
            writableDatabase.delete("history", "visited_at >= ?", arrayOf(sinceMillis.toString()))
        }
    }

    fun loadDownloads(): List<DownloadRecord> {
        val result = mutableListOf<DownloadRecord>()
        readableDatabase.rawQuery(
            "SELECT id, file_name, url, mime_type, total_bytes, system_download_id, status, created_at FROM downloads ORDER BY created_at DESC",
            null,
        ).use { c ->
            while (c.moveToNext()) {
                result.add(
                    DownloadRecord(
                        id = c.getString(0),
                        fileName = c.getString(1),
                        url = c.getString(2),
                        mimeType = c.getString(3),
                        totalBytes = c.getLong(4),
                        systemDownloadId = c.getLong(5),
                        status = c.getString(6),
                        createdAt = c.getLong(7),
                    ),
                )
            }
        }
        return result
    }

    fun insertDownload(record: DownloadRecord) {
        writableDatabase.insertWithOnConflict(
            "downloads",
            null,
            ContentValues().apply {
                put("id", record.id)
                put("file_name", record.fileName)
                put("url", record.url)
                put("mime_type", record.mimeType)
                put("total_bytes", record.totalBytes)
                put("system_download_id", record.systemDownloadId)
                put("status", record.status)
                put("created_at", record.createdAt)
            },
            SQLiteDatabase.CONFLICT_REPLACE,
        )
    }

    fun deleteDownload(id: String) {
        writableDatabase.delete("downloads", "id = ?", arrayOf(id))
    }

    fun loadTasks(): List<TaskItem> {
        val result = mutableListOf<TaskItem>()
        readableDatabase.rawQuery(
            "SELECT id, title, is_done, priority, due_date_iso, due_time_label, linked_url, linked_title, list_name, subtasks_json, created_at FROM tasks ORDER BY is_done ASC, priority DESC, created_at DESC",
            null,
        ).use { c ->
            while (c.moveToNext()) {
                result.add(
                    TaskItem(
                        id = c.getString(0),
                        title = c.getString(1),
                        isDone = c.getInt(2) == 1,
                        priority = TaskPriority.fromLevel(c.getInt(3)),
                        dueDateIso = c.getString(4),
                        dueTimeLabel = c.getString(5),
                        linkedUrl = c.getString(6),
                        linkedTitle = c.getString(7),
                        listName = c.getString(8),
                        subtasks = decodeSubtasks(c.getString(9)),
                        createdAt = c.getLong(10),
                    ),
                )
            }
        }
        return result
    }

    fun upsertTask(task: TaskItem) {
        writableDatabase.insertWithOnConflict(
            "tasks",
            null,
            ContentValues().apply {
                put("id", task.id)
                put("title", task.title)
                put("is_done", if (task.isDone) 1 else 0)
                put("priority", task.priority.level)
                put("due_date_iso", task.dueDateIso)
                put("due_time_label", task.dueTimeLabel)
                put("linked_url", task.linkedUrl)
                put("linked_title", task.linkedTitle)
                put("list_name", task.listName)
                put("subtasks_json", encodeSubtasks(task.subtasks))
                put("created_at", task.createdAt)
            },
            SQLiteDatabase.CONFLICT_REPLACE,
        )
    }

    fun deleteTask(id: String) {
        writableDatabase.delete("tasks", "id = ?", arrayOf(id))
    }

    fun loadNotes(): List<NoteItem> {
        val result = mutableListOf<NoteItem>()
        readableDatabase.rawQuery(
            "SELECT id, title, content, tint, linked_url, updated_at FROM notes ORDER BY updated_at DESC",
            null,
        ).use { c ->
            while (c.moveToNext()) {
                result.add(
                    NoteItem(
                        id = c.getString(0),
                        title = c.getString(1),
                        content = c.getString(2),
                        tint = NoteTint.fromId(c.getString(3)),
                        linkedUrl = c.getString(4),
                        updatedAt = c.getLong(5),
                    ),
                )
            }
        }
        return result
    }

    fun upsertNote(note: NoteItem) {
        writableDatabase.insertWithOnConflict(
            "notes",
            null,
            ContentValues().apply {
                put("id", note.id)
                put("title", note.title)
                put("content", note.content)
                put("tint", note.tint.id)
                put("linked_url", note.linkedUrl)
                put("updated_at", note.updatedAt)
            },
            SQLiteDatabase.CONFLICT_REPLACE,
        )
    }

    fun deleteNote(id: String) {
        writableDatabase.delete("notes", "id = ?", arrayOf(id))
    }

    fun loadSiteTimeForDay(dayKey: String): List<SiteTimeEntry> {
        val result = mutableListOf<SiteTimeEntry>()
        readableDatabase.rawQuery(
            "SELECT domain, day_key, seconds FROM site_time WHERE day_key = ? ORDER BY seconds DESC LIMIT 20",
            arrayOf(dayKey),
        ).use { c ->
            while (c.moveToNext()) {
                result.add(SiteTimeEntry(c.getString(0), c.getString(1), c.getLong(2)))
            }
        }
        return result
    }

    fun addSiteTime(domain: String, dayKey: String, deltaSeconds: Long) {
        if (domain.isBlank() || deltaSeconds <= 0L) return
        writableDatabase.execSQL(
            """
            INSERT INTO site_time (domain, day_key, seconds)
            VALUES (?, ?, ?)
            ON CONFLICT(domain, day_key) DO UPDATE SET seconds = seconds + excluded.seconds
            """.trimIndent(),
            arrayOf(domain, dayKey, deltaSeconds),
        )
    }

    private fun encodeSubtasks(subtasks: List<TaskSubtask>): String {
        val array = JSONArray()
        subtasks.forEach { st ->
            array.put(
                JSONObject()
                    .put("id", st.id)
                    .put("title", st.title)
                    .put("isDone", st.isDone),
            )
        }
        return array.toString()
    }

    private fun decodeSubtasks(json: String): List<TaskSubtask> = runCatching {
        val array = JSONArray(json)
        buildList {
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                add(
                    TaskSubtask(
                        id = obj.optString("id"),
                        title = obj.optString("title"),
                        isDone = obj.optBoolean("isDone", false),
                    ),
                )
            }
        }
    }.getOrDefault(emptyList())

    companion object {
        private const val DB_NAME = "zephium.db"
        private const val DB_VERSION = 1
    }
}
