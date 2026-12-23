package app.zephium.browser.data

import android.content.Context
import java.time.LocalDate

class PreferencesStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): AppSettings {
        val defaultBlocked = setOf("x.com", "twitter.com", "reddit.com", "instagram.com", "tiktok.com")
        return AppSettings(
            onboardingCompleted = prefs.getBoolean("onboarding_completed", false),
            displayName = prefs.getString("display_name", "") ?: "",
            themeMode = ThemeMode.fromId(prefs.getString("theme_mode", ThemeMode.DARK.id)),
            themePresetId = prefs.getString("theme_preset", "zephium") ?: "zephium",
            toolbarPosition = ToolbarPosition.fromId(prefs.getString("toolbar_position", ToolbarPosition.BOTTOM.id)),
            reduceMotion = prefs.getBoolean("reduce_motion", false),
            searchEngine = SearchEngine.fromId(prefs.getString("search_engine", SearchEngine.DUCKDUCKGO.id)),
            customSearchTemplate = prefs.getString("custom_search_template", "") ?: "",
            blockerEnabled = prefs.getBoolean("blocker_enabled", true),
            javascriptEnabled = prefs.getBoolean("javascript_enabled", true),
            blockThirdPartyCookies = prefs.getBoolean("block_third_party_cookies", true),
            doNotTrack = prefs.getBoolean("do_not_track", true),
            forceDarkWebPages = prefs.getBoolean("force_dark_web_pages", false),
            showNewTabWordmark = prefs.getBoolean("ui_newtab_wordmark", true),
            showNewTabGreeting = prefs.getBoolean("ui_newtab_greeting", true),
            showNewTabName = prefs.getBoolean("ui_newtab_name", false),
            showNewTabClock = prefs.getBoolean("ui_newtab_clock", true),
            showNewTabTrackers = prefs.getBoolean("ui_newtab_trackers", true),
            showNewTabFocus = prefs.getBoolean("ui_newtab_focus", true),
            showNewTabTasks = prefs.getBoolean("ui_newtab_tasks", true),
            newTabClockFormat = ClockFormat.fromId(prefs.getString("ui_newtab_clock_format", ClockFormat.SYSTEM.id)),
            enableTasks = prefs.getBoolean("enable_tasks", true),
            enableNotes = prefs.getBoolean("enable_notes", true),
            enableTime = prefs.getBoolean("enable_time", true),
            focusGoalMinutes = prefs.getInt("focus_goal", 120),
            focusBlockedSites = prefs.getStringSet("focus_blocked_sites", defaultBlocked)?.toSet() ?: defaultBlocked,
            pausedBlockerSites = prefs.getStringSet("paused_blocker_sites", emptySet())?.toSet() ?: emptySet(),
            aiProvider = AiProvider.fromId(prefs.getString("ai_provider", AiProvider.OPENAI.id)),
            aiModel = prefs.getString("ai_model", AiProvider.OPENAI.defaultModel) ?: AiProvider.OPENAI.defaultModel,
            aiBaseUrl = prefs.getString("ai_base_url", AiProvider.OPENAI.defaultBaseUrl) ?: AiProvider.OPENAI.defaultBaseUrl,
            playIntroSound = prefs.getBoolean("play_intro_sound", false),
        )
    }

    fun save(settings: AppSettings) {
        prefs.edit()
            .putBoolean("onboarding_completed", settings.onboardingCompleted)
            .putString("display_name", settings.displayName)
            .putString("theme_mode", settings.themeMode.id)
            .putString("theme_preset", settings.themePresetId)
            .putString("toolbar_position", settings.toolbarPosition.id)
            .putBoolean("reduce_motion", settings.reduceMotion)
            .putString("search_engine", settings.searchEngine.id)
            .putString("custom_search_template", settings.customSearchTemplate)
            .putBoolean("blocker_enabled", settings.blockerEnabled)
            .putBoolean("javascript_enabled", settings.javascriptEnabled)
            .putBoolean("block_third_party_cookies", settings.blockThirdPartyCookies)
            .putBoolean("do_not_track", settings.doNotTrack)
            .putBoolean("force_dark_web_pages", settings.forceDarkWebPages)
            .putBoolean("ui_newtab_wordmark", settings.showNewTabWordmark)
            .putBoolean("ui_newtab_greeting", settings.showNewTabGreeting)
            .putBoolean("ui_newtab_name", settings.showNewTabName)
            .putBoolean("ui_newtab_clock", settings.showNewTabClock)
            .putBoolean("ui_newtab_trackers", settings.showNewTabTrackers)
            .putBoolean("ui_newtab_focus", settings.showNewTabFocus)
            .putBoolean("ui_newtab_tasks", settings.showNewTabTasks)
            .putString("ui_newtab_clock_format", settings.newTabClockFormat.id)
            .putBoolean("enable_tasks", settings.enableTasks)
            .putBoolean("enable_notes", settings.enableNotes)
            .putBoolean("enable_time", settings.enableTime)
            .putInt("focus_goal", settings.focusGoalMinutes)
            .putStringSet("focus_blocked_sites", settings.focusBlockedSites)
            .putStringSet("paused_blocker_sites", settings.pausedBlockerSites)
            .putString("ai_provider", settings.aiProvider.id)
            .putString("ai_model", settings.aiModel)
            .putString("ai_base_url", settings.aiBaseUrl)
            .putBoolean("play_intro_sound", settings.playIntroSound)
            .apply()
    }

    fun readBlockerTotal(): Long = prefs.getLong("blocker_total", 0L)

    fun readBlockerToday(): Long {
        val today = LocalDate.now().toString()
        return if (prefs.getString("blocker_day", "") == today) {
            prefs.getLong("blocker_today", 0L)
        } else {
            0L
        }
    }

    fun saveBlockerCounts(total: Long, today: Long) {
        prefs.edit()
            .putLong("blocker_total", total)
            .putLong("blocker_today", today)
            .putString("blocker_day", LocalDate.now().toString())
            .apply()
    }

    fun readFocusedMinutesToday(): Long {
        val today = LocalDate.now().toString()
        return if (prefs.getString("focus_day", "") == today) {
            prefs.getLong("focus_seconds_today", 0L) / 60L
        } else {
            0L
        }
    }

    fun addFocusedSecondsToday(seconds: Long) {
        val today = LocalDate.now().toString()
        val current = if (prefs.getString("focus_day", "") == today) {
            prefs.getLong("focus_seconds_today", 0L)
        } else {
            0L
        }
        prefs.edit()
            .putString("focus_day", today)
            .putLong("focus_seconds_today", current + seconds)
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "zephium_preferences"
    }
}
