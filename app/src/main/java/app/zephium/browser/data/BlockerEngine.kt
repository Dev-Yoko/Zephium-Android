package app.zephium.browser.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.URI
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.zip.GZIPInputStream

/**
 * Native Android ad & tracker blocker powered by Zephium's bundled
 * EasyList, EasyPrivacy, and uBlock Origin filter lists (`assets/blocker-seed/v1/`).
 *
 * Uses O(1) parent-domain hash lookups for host rules, bounded substring rules for
 * common tracker paths, and exception allowlist precedence (`@@||`).
 */
class BlockerEngine(
    private val initialTotalBlocked: Long = 0L,
    private val initialTodayBlocked: Long = 0L,
    private val onPersistCounts: ((total: Long, today: Long) -> Unit)? = null,
) {
    private val blockedHosts = ConcurrentHashMap.newKeySet<String>()
    private val allowedHosts = ConcurrentHashMap.newKeySet<String>()
    private val blockedPathTokens = ArrayList<String>(256)
    private val allowedPathTokens = ArrayList<String>(64)
    private val cosmeticSelectors = ArrayList<String>(256)
    private val domainHitCounts = ConcurrentHashMap<String, Long>()

    @Volatile
    private var totalBlocked: Long = initialTotalBlocked

    @Volatile
    private var todayBlocked: Long = initialTodayBlocked

    @Volatile
    private var listCount: Int = 0

    @Volatile
    private var rulesLoaded: Int = 0

    @Volatile
    private var isReady: Boolean = false

    private val _stats = MutableStateFlow(
        BlockerStats(
            totalBlocked = initialTotalBlocked,
            todayBlocked = initialTodayBlocked,
        ),
    )
    val stats: StateFlow<BlockerStats> = _stats.asStateFlow()

    suspend fun loadBundledLists(context: Context) = withContext(Dispatchers.IO) {
        if (isReady) return@withContext
        val assets = context.assets
        val files = runCatching {
            val catalogJson = assets.open("blocker-seed/v1/catalog.json")
                .bufferedReader().use { it.readText() }
            val sources = JSONObject(catalogJson).getJSONArray("sources")
            buildList {
                for (i in 0 until sources.length()) {
                    val target = sources.getJSONObject(i).getString("target")
                    add("blocker-seed/v1/$target.gz")
                }
            }
        }.getOrElse {
            listOf(
                "blocker-seed/v1/easylist.txt.gz",
                "blocker-seed/v1/easyprivacy.txt.gz",
                "blocker-seed/v1/ublock-filters.txt.gz",
                "blocker-seed/v1/ublock-privacy.txt.gz",
                "blocker-seed/v1/ublock-badware.txt.gz",
                "blocker-seed/v1/ublock-resource-abuse.txt.gz",
                "blocker-seed/v1/ublock-unbreak.txt.gz",
            )
        }

        val pathSet = LinkedHashSet<String>(512)
        val allowPathSet = LinkedHashSet<String>(128)
        val cosmeticSet = LinkedHashSet<String>(256)
        var loadedCount = 0
        var ruleCount = 0

        for (assetPath in files) {
            runCatching {
                assets.open(assetPath).use { raw ->
                    GZIPInputStream(raw).use { gzip ->
                        BufferedReader(InputStreamReader(gzip, Charsets.UTF_8)).use { reader ->
                            var line = reader.readLine()
                            while (line != null) {
                                if (parseLine(line, pathSet, allowPathSet, cosmeticSet)) {
                                    ruleCount++
                                }
                                line = reader.readLine()
                            }
                        }
                    }
                }
                loadedCount++
            }
        }

        synchronized(blockedPathTokens) {
            blockedPathTokens.clear()
            blockedPathTokens.addAll(pathSet.take(MAX_PATH_RULES))
        }
        synchronized(allowedPathTokens) {
            allowedPathTokens.clear()
            allowedPathTokens.addAll(allowPathSet.take(MAX_ALLOW_PATH_RULES))
        }
        synchronized(cosmeticSelectors) {
            cosmeticSelectors.clear()
            cosmeticSelectors.addAll(cosmeticSet.take(MAX_COSMETIC_RULES))
        }

        listCount = loadedCount
        rulesLoaded = ruleCount
        isReady = true
        publishStats()
    }

    /**
     * Parses a single Adblock Plus / uBlock filter line. Visible for unit testing.
     */
    fun parseLine(
        rawLine: String,
        pathOut: MutableSet<String> = linkedSetOf(),
        allowPathOut: MutableSet<String> = linkedSetOf(),
        cosmeticOut: MutableSet<String> = linkedSetOf(),
    ): Boolean {
        val line = rawLine.trim()
        if (line.isEmpty() || line.startsWith("!") || line.startsWith("[")) return false

        // Generic cosmetic hiding rules only (skip procedural or domain-specific for speed)
        if (line.startsWith("##")) {
            val selector = line.removePrefix("##").trim()
            if (selector.isNotEmpty() &&
                selector.length <= 80 &&
                !selector.contains(":has(") &&
                !selector.contains(":has-text") &&
                !selector.contains(":xpath") &&
                !selector.contains(":matches")
            ) {
                cosmeticOut.add(selector)
                return true
            }
            return false
        }
        if (line.contains("#@#") || line.contains("##") || line.contains("#?#") || line.contains("#$#")) {
            return false
        }

        val isAllow = line.startsWith("@@")
        val body = if (isAllow) line.removePrefix("@@") else line
        val rulePart = body.substringBefore('$')
        val optionsPart = body.substringAfter('$', "")

        // Skip document/elemhide/badfilter/generichide rules
        if (optionsPart.contains("badfilter") ||
            optionsPart.contains("generichide") ||
            optionsPart.contains("document") ||
            optionsPart.contains("popup")
        ) {
            return false
        }

        // Skip regex rules
        if (rulePart.startsWith("/") && rulePart.endsWith("/") && rulePart.length > 2) {
            return false
        }

        // Domain-anchored rule: ||example.com^ or ||sub.example.com^
        if (rulePart.startsWith("||")) {
            val rest = rulePart.removePrefix("||")
            val hostCandidate = rest.substringBefore('^').substringBefore('/').substringBefore('?')
                .lowercase(Locale.ROOT)
            val trailing = rest.removePrefix(hostCandidate)
            val isPureHost = (trailing.isEmpty() || trailing == "^") && isValidHost(hostCandidate)
            if (isPureHost) {
                if (isAllow) allowedHosts.add(hostCandidate) else blockedHosts.add(hostCandidate)
                return true
            }
            if (isValidHost(hostCandidate) && trailing.length in 3..80 && !trailing.contains('*')) {
                val token = hostCandidate + trailing.trimEnd('^')
                if (isAllow) allowPathOut.add(token) else pathOut.add(token)
                return true
            }
            return false
        }

        // Compact path tokens (e.g. /pagead/, /analytics.js)
        if (rulePart.startsWith("/") && rulePart.length in 6..48 && !rulePart.contains('*') && !rulePart.contains('^')) {
            val token = rulePart.lowercase(Locale.ROOT)
            if (isAllow) allowPathOut.add(token) else pathOut.add(token)
            return true
        }

        return false
    }

    fun shouldBlock(
        requestUrl: String,
        pageUrl: String?,
        blockerEnabled: Boolean,
        pausedSites: Set<String>,
    ): Boolean {
        if (!blockerEnabled || !isReady) return false
        val pageHost = pageUrl?.let { extractHost(it) }
        if (pageHost != null && isHostPaused(pageHost, pausedSites)) return false

        val reqUri = runCatching { URI(requestUrl) }.getOrNull() ?: return false
        val reqHost = reqUri.host?.lowercase(Locale.ROOT) ?: return false
        val scheme = reqUri.scheme?.lowercase(Locale.ROOT) ?: return false
        if (scheme != "http" && scheme != "https") return false

        // Never block same-domain main-frame resources via host list
        val isSameSite = pageHost != null && (reqHost == pageHost || reqHost.endsWith(".$pageHost") || pageHost.endsWith(".$reqHost"))

        // Explicit allowlist always wins
        if (matchesDomainSet(reqHost, allowedHosts)) return false

        val fullLower = requestUrl.lowercase(Locale.ROOT)
        synchronized(allowedPathTokens) {
            if (allowedPathTokens.any { fullLower.contains(it) }) return false
        }

        if (!isSameSite && matchesDomainSet(reqHost, blockedHosts)) {
            return true
        }

        val pathPart = (reqUri.rawPath ?: "").lowercase(Locale.ROOT)
        synchronized(blockedPathTokens) {
            for (token in blockedPathTokens) {
                if (token.startsWith('/')) {
                    if (pathPart.contains(token)) return true
                } else if (fullLower.contains(token)) {
                    return true
                }
            }
        }
        return false
    }

    fun recordBlocked(requestUrl: String) {
        val host = extractHost(requestUrl) ?: "tracker"
        totalBlocked++
        todayBlocked++
        domainHitCounts.merge(host, 1L) { a, b -> a + b }
        if (totalBlocked % 5L == 0L || todayBlocked <= 10L) {
            onPersistCounts?.invoke(totalBlocked, todayBlocked)
        }
        publishStats()
    }

    fun buildCosmeticHidingScript(): String? {
        val snapshot = synchronized(cosmeticSelectors) {
            if (cosmeticSelectors.isEmpty()) return null
            cosmeticSelectors.take(120)
        }
        val selectorList = snapshot.joinToString(",")
            .replace("\\", "\\\\")
            .replace("'", "\\'")
        return """
            (function() {
                if (document.getElementById('__zephium_cosmetic__')) return;
                var style = document.createElement('style');
                style.id = '__zephium_cosmetic__';
                style.textContent = '$selectorList { display: none !important; }';
                (document.head || document.documentElement).appendChild(style);
            })();
        """.trimIndent()
    }

    fun isHostPaused(host: String, pausedSites: Set<String>): Boolean {
        val normalized = host.lowercase(Locale.ROOT).removePrefix("www.")
        return pausedSites.any {
            val paused = it.lowercase(Locale.ROOT).removePrefix("www.")
            normalized == paused || normalized.endsWith(".$paused")
        }
    }

    fun addRuleForTesting(rule: String) {
        val paths = linkedSetOf<String>()
        val allowPaths = linkedSetOf<String>()
        parseLine(rule, paths, allowPaths)
        synchronized(blockedPathTokens) { blockedPathTokens.addAll(paths) }
        synchronized(allowedPathTokens) { allowedPathTokens.addAll(allowPaths) }
        isReady = true
        rulesLoaded++
    }

    fun resetTodayStats() {
        todayBlocked = 0L
        domainHitCounts.clear()
        onPersistCounts?.invoke(totalBlocked, todayBlocked)
        publishStats()
    }

    private fun publishStats() {
        val top = domainHitCounts.entries
            .sortedByDescending { it.value }
            .take(8)
            .map { it.key to it.value }
        _stats.value = BlockerStats(
            totalBlocked = totalBlocked,
            todayBlocked = todayBlocked,
            rulesLoaded = rulesLoaded,
            listCount = listCount,
            isReady = isReady,
            topDomains = top,
        )
    }

    private fun matchesDomainSet(host: String, set: Set<String>): Boolean {
        var current = host
        while (true) {
            if (set.contains(current)) return true
            val dot = current.indexOf('.')
            if (dot <= 0 || dot == current.lastIndex) return false
            current = current.substring(dot + 1)
        }
    }

    private fun isValidHost(host: String): Boolean {
        if (host.length < 4 || host.length > 253 || !host.contains('.')) return false
        return host.all { it.isLetterOrDigit() || it == '.' || it == '-' } &&
            !host.startsWith('.') && !host.startsWith('-')
    }

    private fun extractHost(url: String): String? = runCatching {
        URI(url).host?.lowercase(Locale.ROOT)?.removePrefix("www.")
    }.getOrNull()

    companion object {
        private const val MAX_PATH_RULES = 500
        private const val MAX_ALLOW_PATH_RULES = 150
        private const val MAX_COSMETIC_RULES = 200
    }
}
