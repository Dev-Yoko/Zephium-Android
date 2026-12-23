package app.zephium.browser

import app.zephium.browser.data.SearchEngine
import app.zephium.browser.data.SearchPolicy
import app.zephium.browser.data.SearchScope
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchPolicyTest {

    @Test
    fun `classifies plain URLs and adds https`() {
        assertEquals("https://github.com", SearchPolicy.classify("github.com", SearchEngine.DUCKDUCKGO))
        assertEquals("https://example.org/docs", SearchPolicy.classify("https://example.org/docs", SearchEngine.GOOGLE))
        assertEquals("http://localhost:8080/test", SearchPolicy.classify("localhost:8080/test", SearchEngine.BRAVE))
    }

    @Test
    fun `routes search shortcuts to matching engine`() {
        val g = SearchPolicy.classify("!g kotlin compose", SearchEngine.DUCKDUCKGO)
        assertNotNull(g)
        assertTrue(g!!.startsWith("https://www.google.com/search?q=kotlin"))

        val br = SearchPolicy.classify("!br privacy", SearchEngine.GOOGLE)
        assertNotNull(br)
        assertTrue(br!!.startsWith("https://search.brave.com/search?q=privacy"))
    }

    @Test
    fun `parses launcher scope prefixes`() {
        assertEquals(SearchScope.TABS to "github", SearchPolicy.scopedQuery("@tabs github"))
        assertEquals(SearchScope.HISTORY to "wiki", SearchPolicy.scopedQuery("@history wiki"))
        assertEquals(SearchScope.NOTES to "checklist", SearchPolicy.scopedQuery("@notes checklist"))
        assertEquals(SearchScope.COMMANDS to "focus", SearchPolicy.scopedQuery("> focus"))
        assertEquals(SearchScope.ALL to "hello", SearchPolicy.scopedQuery("hello"))
    }

    @Test
    fun `validates custom search templates safely`() {
        assertTrue(SearchPolicy.validTemplate("https://kagi.com/search?q={searchTerms}"))
        assertFalse(SearchPolicy.validTemplate("http://insecure.example/search?q={searchTerms}"))
        assertFalse(SearchPolicy.validTemplate("https://{searchTerms}.example.com/?q=1"))
        assertFalse(SearchPolicy.validTemplate("https://example.com/search?q=noplaceholder"))
    }

    @Test
    fun `rejects unsafe navigation schemes`() {
        assertFalse(SearchPolicy.isSafeNavigationUrl("javascript:alert(1)"))
        assertFalse(SearchPolicy.isSafeNavigationUrl("file:///etc/passwd"))
        assertTrue(SearchPolicy.isSafeNavigationUrl("https://zephium.app"))
        assertTrue(SearchPolicy.isSafeNavigationUrl("zephium://newtab"))
    }

    @Test
    fun `greeting matches desktop hours`() {
        assertEquals("Good night", SearchPolicy.greetingForHour(2))
        assertEquals("Good morning", SearchPolicy.greetingForHour(9))
        assertEquals("Good afternoon", SearchPolicy.greetingForHour(14))
        assertEquals("Good evening", SearchPolicy.greetingForHour(20))
        assertNull(SearchPolicy.buildSearchUrl(SearchEngine.DUCKDUCKGO, "   "))
    }
}
