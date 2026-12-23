package app.zephium.browser.data

import java.util.UUID

enum class ThemeMode(val id: String, val label: String) {
    SYSTEM("system", "System"),
    DARK("dark", "Dark"),
    LIGHT("light", "Light");

    companion object {
        fun fromId(id: String?): ThemeMode = entries.firstOrNull { it.id == id } ?: SYSTEM
    }
}

enum class ToolbarPosition(val id: String, val label: String) {
    BOTTOM("bottom", "Bottom"),
    TOP("top", "Top");

    companion object {
        fun fromId(id: String?): ToolbarPosition = entries.firstOrNull { it.id == id } ?: BOTTOM
    }
}

enum class ClockFormat(val id: String, val label: String) {
    SYSTEM("system", "System"),
    HOUR_12("12h", "12-hour"),
    HOUR_24("24h", "24-hour");

    companion object {
        fun fromId(id: String?): ClockFormat = entries.firstOrNull { it.id == id } ?: SYSTEM
    }
}

enum class SpaceTint(
    val id: String,
    val label: String,
    val darkAccent: Long,
    val darkTrackOn: Long,
    val darkOnAccent: Long,
    val lightAccent: Long,
    val lightOnAccent: Long,
) {
    GRAPHITE("graphite", "Graphite", 0xFFEDEDF0, 0xFF9EA0A8, 0xFF161619, 0xFF5E5E64, 0xFFFFFFFF),
    SKY("sky", "Sky", 0xFF7FB3F5, 0xFF3B82E6, 0xFF0E1B2E, 0xFF3B82E6, 0xFFFFFFFF),
    SAGE("sage", "Sage", 0xFF86C9A4, 0xFF34A26E, 0xFF0F2118, 0xFF2F8A5E, 0xFFFFFFFF),
    ROSE("rose", "Rose", 0xFFEE8F95, 0xFFD9606A, 0xFF2C1214, 0xFFD2545E, 0xFFFFFFFF),
    AMBER("amber", "Amber", 0xFFE9B872, 0xFFC98A2B, 0xFF2B1D08, 0xFFA5680F, 0xFFFFFFFF),
    TEAL("teal", "Teal", 0xFF6FC6C1, 0xFF23978F, 0xFF0B2321, 0xFF188A84, 0xFFFFFFFF),
    LAVENDER("lavender", "Lavender", 0xFFB3A4F2, 0xFF7B68E0, 0xFF1B1533, 0xFF6E5BD6, 0xFFFFFFFF),
    ORCHID("orchid", "Orchid", 0xFFDC9AD8, 0xFFB85BB0, 0xFF2B1129, 0xFFB14FA9, 0xFFFFFFFF);

    companion object {
        fun fromId(id: String?): SpaceTint = entries.firstOrNull { it.id == id } ?: GRAPHITE
    }
}

enum class SearchEngine(
    val id: String,
    val displayName: String,
    val shortcut: String?,
    val baseUrl: String?,
    val queryParam: String = "q",
) {
    GOOGLE("google", "Google", "!g", "https://www.google.com/search"),
    DUCKDUCKGO("duckduckgo", "DuckDuckGo", "!d", "https://duckduckgo.com/"),
    BING("bing", "Bing", "!b", "https://www.bing.com/search"),
    BRAVE("brave", "Brave Search", "!br", "https://search.brave.com/search"),
    CUSTOM("custom", "Custom search", null, null);

    companion object {
        fun fromId(id: String?): SearchEngine = entries.firstOrNull { it.id == id } ?: DUCKDUCKGO
    }
}

enum class NoteTint(val id: String, val label: String, val darkColor: Long, val lightColor: Long) {
    NONE("none", "Default", 0xFF26262A, 0xFFFFFFFF),
    SKY("sky", "Sky", 0xFF263345, 0xFFEAF2FC),
    MINT("mint", "Mint", 0xFF243631, 0xFFE8F6F1),
    LEMON("lemon", "Lemon", 0xFF383324, 0xFFFCF6E4),
    PEACH("peach", "Peach", 0xFF392B24, 0xFFFCEEE6),
    ROSE("rose", "Rose", 0xFF3A272D, 0xFFFCEBF0),
    LILAC("lilac", "Lilac", 0xFF2E2940, 0xFFF0ECFC);

    companion object {
        fun fromId(id: String?): NoteTint = entries.firstOrNull { it.id == id } ?: NONE
    }
}

enum class TaskPriority(val level: Int, val label: String) {
    NONE(0, "None"),
    LOW(1, "Low"),
    MEDIUM(2, "Medium"),
    HIGH(3, "High");

    companion object {
        fun fromLevel(level: Int): TaskPriority = entries.firstOrNull { it.level == level } ?: NONE
    }
}

enum class AiProvider(
    val id: String,
    val displayName: String,
    val defaultBaseUrl: String,
    val defaultModel: String,
    val style: ApiStyle,
    val requiresKey: Boolean = true,
) {
    OPENAI("openai", "OpenAI", "https://api.openai.com/v1", "gpt-4o-mini", ApiStyle.OPENAI_COMPAT),
    ANTHROPIC("anthropic", "Anthropic", "https://api.anthropic.com/v1", "claude-3-5-sonnet-latest", ApiStyle.ANTHROPIC),
    GEMINI("gemini", "Google Gemini", "https://generativelanguage.googleapis.com/v1beta", "gemini-2.0-flash", ApiStyle.GEMINI),
    XAI("xai", "xAI", "https://api.x.ai/v1", "grok-2-latest", ApiStyle.OPENAI_COMPAT),
    MISTRAL("mistral", "Mistral", "https://api.mistral.ai/v1", "mistral-small-latest", ApiStyle.OPENAI_COMPAT),
    DEEPSEEK("deepseek", "DeepSeek", "https://api.deepseek.com/v1", "deepseek-chat", ApiStyle.OPENAI_COMPAT),
    GROQ("groq", "Groq", "https://api.groq.com/openai/v1", "llama-3.3-70b-versatile", ApiStyle.OPENAI_COMPAT),
    CEREBRAS("cerebras", "Cerebras", "https://api.cerebras.ai/v1", "llama-3.3-70b", ApiStyle.OPENAI_COMPAT),
    OPENROUTER("openrouter", "OpenRouter", "https://openrouter.ai/api/v1", "openai/gpt-4o-mini", ApiStyle.OPENAI_COMPAT),
    OLLAMA("ollama", "Ollama / Custom", "http://127.0.0.1:11434/v1", "llama3.2", ApiStyle.OPENAI_COMPAT, requiresKey = false);

    enum class ApiStyle { OPENAI_COMPAT, ANTHROPIC, GEMINI }

    companion object {
        fun fromId(id: String?): AiProvider = entries.firstOrNull { it.id == id } ?: OPENAI
    }
}

data class Space(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val tint: SpaceTint = SpaceTint.GRAPHITE,
    val orderIndex: Int = 0,
)

data class BrowserTab(
    val id: String = UUID.randomUUID().toString(),
    val spaceId: String = DEFAULT_SPACE_ID,
    val url: String = "",
    val title: String = "New Tab",
    val isPrivate: Boolean = false,
    val isPinned: Boolean = false,
    val isDesktopSite: Boolean = false,
    val isSleeping: Boolean = false,
    val isLoading: Boolean = false,
    val progress: Int = 0,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val blockedCount: Int = 0,
    val lastActiveAt: Long = System.currentTimeMillis(),
) {
    val isNewTab: Boolean get() = url.isBlank() || url == "zephium://newtab"

    companion object {
        const val DEFAULT_SPACE_ID = "space_personal"
        const val WORK_SPACE_ID = "space_work"
    }
}

data class Bookmark(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val url: String,
    val folder: String = "General",
    val isKeptSite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)

data class HistoryEntry(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val url: String,
    val visitedAt: Long = System.currentTimeMillis(),
    val visitCount: Int = 1,
)

data class DownloadRecord(
    val id: String = UUID.randomUUID().toString(),
    val fileName: String,
    val url: String,
    val mimeType: String = "*/*",
    val totalBytes: Long = -1L,
    val systemDownloadId: Long = -1L,
    val status: String = "Started",
    val createdAt: Long = System.currentTimeMillis(),
)

data class TaskSubtask(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val isDone: Boolean = false,
)

data class TaskItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val isDone: Boolean = false,
    val priority: TaskPriority = TaskPriority.NONE,
    val dueDateIso: String? = null,
    val dueTimeLabel: String? = null,
    val linkedUrl: String? = null,
    val linkedTitle: String? = null,
    val listName: String = "Inbox",
    val subtasks: List<TaskSubtask> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
)

data class NoteItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val content: String,
    val tint: NoteTint = NoteTint.NONE,
    val linkedUrl: String? = null,
    val updatedAt: Long = System.currentTimeMillis(),
)

data class SiteTimeEntry(
    val domain: String,
    val dayKey: String,
    val seconds: Long,
)

data class FocusSession(
    val isActive: Boolean = false,
    val durationMinutes: Int = 25,
    val startedAtMillis: Long = 0L,
    val endsAtMillis: Long = 0L,
    val label: String = "Focus round",
) {
    fun remainingSeconds(nowMillis: Long = System.currentTimeMillis()): Long {
        if (!isActive) return 0L
        return ((endsAtMillis - nowMillis).coerceAtLeast(0L)) / 1000L
    }
}

data class AiMessage(
    val id: String = UUID.randomUUID().toString(),
    val role: String, // "user" or "assistant"
    val content: String,
    val isError: Boolean = false,
    val timestamp: Long = System.currentTimeMillis(),
)

data class ReaderArticle(
    val title: String,
    val byline: String,
    val siteName: String,
    val paragraphs: List<String>,
    val url: String,
)

data class BlockerStats(
    val totalBlocked: Long = 0L,
    val todayBlocked: Long = 0L,
    val rulesLoaded: Int = 0,
    val listCount: Int = 0,
    val isReady: Boolean = false,
    val topDomains: List<Pair<String, Long>> = emptyList(),
)

data class AppSettings(
    val onboardingCompleted: Boolean = false,
    val displayName: String = "",
    val themeMode: ThemeMode = ThemeMode.DARK,
    val themePresetId: String = "zephium",
    val toolbarPosition: ToolbarPosition = ToolbarPosition.BOTTOM,
    val reduceMotion: Boolean = false,
    val searchEngine: SearchEngine = SearchEngine.DUCKDUCKGO,
    val customSearchTemplate: String = "",
    val blockerEnabled: Boolean = true,
    val javascriptEnabled: Boolean = true,
    val blockThirdPartyCookies: Boolean = true,
    val doNotTrack: Boolean = true,
    val forceDarkWebPages: Boolean = false,
    val showNewTabWordmark: Boolean = true,
    val showNewTabGreeting: Boolean = true,
    val showNewTabName: Boolean = false,
    val showNewTabClock: Boolean = true,
    val showNewTabTrackers: Boolean = true,
    val showNewTabFocus: Boolean = true,
    val showNewTabTasks: Boolean = true,
    val newTabClockFormat: ClockFormat = ClockFormat.SYSTEM,
    val enableTasks: Boolean = true,
    val enableNotes: Boolean = true,
    val enableTime: Boolean = true,
    val focusGoalMinutes: Int = 120,
    val focusBlockedSites: Set<String> = setOf("x.com", "twitter.com", "reddit.com", "instagram.com", "tiktok.com"),
    val pausedBlockerSites: Set<String> = emptySet(),
    val aiProvider: AiProvider = AiProvider.OPENAI,
    val aiModel: String = AiProvider.OPENAI.defaultModel,
    val aiBaseUrl: String = AiProvider.OPENAI.defaultBaseUrl,
    val playIntroSound: Boolean = false,
)

sealed interface BrowserOverlay {
    data object None : BrowserOverlay
    data object TabSwitcher : BrowserOverlay
    data object Launcher : BrowserOverlay
    data object AskZephium : BrowserOverlay
    data object Shield : BrowserOverlay
    data object Tasks : BrowserOverlay
    data object Notes : BrowserOverlay
    data object TimeFocus : BrowserOverlay
    data class Library(val initialTab: Int = 0) : BrowserOverlay
    data object Settings : BrowserOverlay
    data class Reader(val article: ReaderArticle) : BrowserOverlay
    data object FindInPage : BrowserOverlay
    data object PageMenu : BrowserOverlay
}

data class ClosedTabRecord(
    val tab: BrowserTab,
    val closedAt: Long = System.currentTimeMillis(),
)

data class SslWarningState(
    val url: String,
    val errorCode: Int,
    val onProceed: () -> Unit,
    val onCancel: () -> Unit,
)

data class SitePermissionRequest(
    val origin: String,
    val permissions: List<String>,
    val onGrant: () -> Unit,
    val onDeny: () -> Unit,
)
