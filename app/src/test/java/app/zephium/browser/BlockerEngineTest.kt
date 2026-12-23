package app.zephium.browser

import app.zephium.browser.data.BlockerEngine
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BlockerEngineTest {

    @Test
    fun `blocks matching tracker host and respects allowlist`() {
        val engine = BlockerEngine()
        engine.addRuleForTesting("||doubleclick.net^")
        engine.addRuleForTesting("||analytics.example.com^")
        engine.addRuleForTesting("@@||safe.analytics.example.com^")

        assertTrue(
            engine.shouldBlock(
                requestUrl = "https://ad.doubleclick.net/pixel.js",
                pageUrl = "https://news.site.org/article",
                blockerEnabled = true,
                pausedSites = emptySet(),
            ),
        )
        assertFalse(
            engine.shouldBlock(
                requestUrl = "https://safe.analytics.example.com/beacon",
                pageUrl = "https://news.site.org/article",
                blockerEnabled = true,
                pausedSites = emptySet(),
            ),
        )
    }

    @Test
    fun `respects paused site and disabled shield`() {
        val engine = BlockerEngine()
        engine.addRuleForTesting("||tracker.test^")

        assertFalse(
            engine.shouldBlock(
                requestUrl = "https://tracker.test/script.js",
                pageUrl = "https://www.example.com/home",
                blockerEnabled = true,
                pausedSites = setOf("example.com"),
            ),
        )
        assertFalse(
            engine.shouldBlock(
                requestUrl = "https://tracker.test/script.js",
                pageUrl = "https://other.com/",
                blockerEnabled = false,
                pausedSites = emptySet(),
            ),
        )
    }
}
