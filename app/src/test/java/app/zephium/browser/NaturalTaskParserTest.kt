package app.zephium.browser

import app.zephium.browser.data.NaturalTaskParser
import app.zephium.browser.data.TaskPriority
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class NaturalTaskParserTest {

    @Test
    fun `parses tomorrow time and priority`() {
        val baseDate = LocalDate.of(2026, 12, 23)
        val parsed = NaturalTaskParser.parse("Call Anna tomorrow at 3pm !high", today = baseDate)
        assertEquals("Call Anna", parsed.title)
        assertEquals("2026-12-24", parsed.dueDateIso)
        assertEquals("3:00 PM", parsed.dueTimeLabel)
        assertEquals(TaskPriority.HIGH, parsed.priority)
    }

    @Test
    fun `parses urgent prefix and today keyword`() {
        val baseDate = LocalDate.of(2026, 12, 23)
        val parsed = NaturalTaskParser.parse("urgent: Ship release today", today = baseDate)
        assertEquals("Ship release", parsed.title)
        assertEquals("2026-12-23", parsed.dueDateIso)
        assertEquals(TaskPriority.HIGH, parsed.priority)
    }

    @Test
    fun `keeps plain title intact`() {
        val parsed = NaturalTaskParser.parse("Read WebView documentation")
        assertEquals("Read WebView documentation", parsed.title)
        assertNull(parsed.dueDateIso)
        assertNull(parsed.dueTimeLabel)
        assertEquals(TaskPriority.NONE, parsed.priority)
    }
}
