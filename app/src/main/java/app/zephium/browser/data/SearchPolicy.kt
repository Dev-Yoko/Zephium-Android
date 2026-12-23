package app.zephium.browser.data

import java.net.URI
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.Locale

enum class SearchScope {
    ALL,
    TABS,
    HISTORY,
    NOTES,
    COMMANDS,
}

/**
 * Deterministic search and navigation policy ported from Zephium desktop's
 * `crates/zephium-core/src/search.rs`.
 */
object SearchPolicy {
    private const val MAX_QUERY_LENGTH = 1024
    private const val MAX_TEMPLATE_LENGTH = 2048
    private const val PLACEHOLDER = "{searchTerms}"

    fun engineShortcut(input: String): Pair<SearchEngine, String>? {
        val trimmed = input.trim()
        val splitIndex = trimmed.indexOfFirst { it.isWhitespace() }
        if (splitIndex <= 0) return null
        val prefix = trimmed.substring(0, splitIndex).lowercase(Locale.ROOT)
        val query = trimmed.substring(splitIndex + 1).trim()
        if (query.isEmpty()) return null
        val engine = when (prefix) {
            "!g" -> SearchEngine.GOOGLE
            "!d" -> SearchEngine.DUCKDUCKGO
            "!b" -> SearchEngine.BING
            "!br" -> SearchEngine.BRAVE
            else -> return null
        }
        return engine to query
    }

    fun scopedQuery(input: String): Pair<SearchScope, String> {
        val trimmed = input.trim()
        val prefixes = listOf(
            "@tabs" to SearchScope.TABS,
            "@history" to SearchScope.HISTORY,
            "@notes" to SearchScope.NOTES,
            ">" to SearchScope.COMMANDS,
        )
        for ((prefix, scope) in prefixes) {
            if (trimmed.startsWith(prefix, ignoreCase = true)) {
                val rest = trimmed.substring(prefix.length)
                if (rest.isEmpty() || rest.first().isWhitespace()) {
                    return scope to rest.trimStart()
                }
            }
        }
        return SearchScope.ALL to trimmed
    }

    fun validTemplate(template: String): Boolean {
        if (template.length > MAX_TEMPLATE_LENGTH) return false
        val occurrences = template.split(PLACEHOLDER).size - 1
        if (occurrences != 1) return false
        val testUrl = template.replace(PLACEHOLDER, "zephium-query")
        return try {
            val uri = URI(testUrl)
            uri.scheme.equals("https", ignoreCase = true) &&
                !uri.host.isNullOrBlank() &&
                !(uri.host?.contains("zephium-query") ?: false) &&
                (uri.query?.contains("zephium-query") ?: false)
        } catch (_: Exception) {
            false
        }
    }

    fun isSafeNavigationUrl(url: String): Boolean {
        val trimmed = url.trim()
        if (trimmed.isEmpty()) return false
        if (trimmed == "zephium://newtab") return true
        return try {
            val uri = URI(trimmed)
            val scheme = uri.scheme?.lowercase(Locale.ROOT) ?: return false
            (scheme == "http" || scheme == "https") && !uri.host.isNullOrBlank()
        } catch (_: Exception) {
            false
        }
    }

    fun looksLikeUrl(input: String): Boolean {
        val trimmed = input.trim()
        if (trimmed.isEmpty() || trimmed.any { it.isWhitespace() }) return false
        if (trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("https://", ignoreCase = true)
        ) {
            return true
        }
        if (trimmed.startsWith("localhost", ignoreCase = true) ||
            trimmed.matches(Regex("""^\d{1,3}(\.\d{1,3}){3}(:\d+)?(/.*)?$"""))
        ) {
            return true
        }
        val hostPart = trimmed.substringBefore('/').substringBefore('?').substringBefore('#')
        val dotIndex = hostPart.lastIndexOf('.')
        if (dotIndex <= 0 || dotIndex >= hostPart.length - 2) return false
        val tld = hostPart.substring(dotIndex + 1)
        return tld.length in 2..24 && tld.all { it.isLetter() }
    }

    fun classify(
        input: String,
        defaultEngine: SearchEngine,
        customTemplate: String = "",
    ): String? {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return null

        engineShortcut(trimmed)?.let { (engine, query) ->
            return buildSearchUrl(engine, query, customTemplate)
        }

        if (looksLikeUrl(trimmed)) {
            val withScheme = if (trimmed.startsWith("http://", ignoreCase = true) ||
                trimmed.startsWith("https://", ignoreCase = true)
            ) {
                trimmed
            } else if (trimmed.startsWith("localhost", ignoreCase = true) ||
                trimmed.matches(Regex("""^\d{1,3}(\.\d{1,3}){3}(:\d+)?(/.*)?$"""))
            ) {
                "http://$trimmed"
            } else {
                "https://$trimmed"
            }
            return if (isSafeNavigationUrl(withScheme)) withScheme else null
        }

        return buildSearchUrl(defaultEngine, trimmed, customTemplate)
    }

    fun buildSearchUrl(
        engine: SearchEngine,
        query: String,
        customTemplate: String = "",
    ): String? {
        val cleaned = query.trim()
        if (cleaned.isEmpty() || cleaned.length > MAX_QUERY_LENGTH) return null
        if (cleaned.any { it.isISOControl() }) return null
        val encoded = URLEncoder.encode(cleaned, StandardCharsets.UTF_8.name())
        val target = if (engine == SearchEngine.CUSTOM) {
            if (!validTemplate(customTemplate)) return null
            customTemplate.replace(PLACEHOLDER, encoded)
        } else {
            val base = engine.baseUrl ?: return null
            "$base?${engine.queryParam}=$encoded"
        }
        return if (isSafeNavigationUrl(target)) target else null
    }

    fun displayHost(url: String): String {
        if (url.isBlank() || url == "zephium://newtab") return ""
        return try {
            val host = URI(url).host?.lowercase(Locale.ROOT) ?: url
            host.removePrefix("www.")
        } catch (_: Exception) {
            url
        }
    }

    fun greetingForHour(hour: Int): String = when {
        hour !in 0..23 -> "Good morning"
        hour < 5 -> "Good night"
        hour < 12 -> "Good morning"
        hour < 18 -> "Good afternoon"
        else -> "Good evening"
    }
}
