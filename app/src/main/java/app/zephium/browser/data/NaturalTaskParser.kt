package app.zephium.browser.data

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import java.util.Locale

data class ParsedTaskDraft(
    val title: String,
    val dueDateIso: String? = null,
    val dueTimeLabel: String? = null,
    val priority: TaskPriority = TaskPriority.NONE,
)

/**
 * Lightweight natural-language task parser inspired by Zephium desktop Tasks:
 * e.g. "call Anna tomorrow at 3" or "urgent: ship release notes friday".
 */
object NaturalTaskParser {
    private val timeRegex = Regex("""\bat\s+(\d{1,2})(?::(\d{2}))?\s*(am|pm)?\b""", RegexOption.IGNORE_CASE)
    private val urgentRegex = Regex("""^(urgent|p1|high):\s*""", RegexOption.IGNORE_CASE)
    private val mediumRegex = Regex("""^(p2|med|medium):\s*""", RegexOption.IGNORE_CASE)
    private val lowRegex = Regex("""^(p3|low):\s*""", RegexOption.IGNORE_CASE)
    private val bangPriorityRegex = Regex("""\s*!(high|med|medium|low|1|2|3)\b""", RegexOption.IGNORE_CASE)

    fun parse(raw: String, today: LocalDate = LocalDate.now()): ParsedTaskDraft {
        var text = raw.trim()
        var priority = TaskPriority.NONE
        var dueDate: LocalDate? = null
        var dueTime: String? = null

        when {
            urgentRegex.containsMatchIn(text) -> {
                priority = TaskPriority.HIGH
                text = urgentRegex.replace(text, "")
            }
            mediumRegex.containsMatchIn(text) -> {
                priority = TaskPriority.MEDIUM
                text = mediumRegex.replace(text, "")
            }
            lowRegex.containsMatchIn(text) -> {
                priority = TaskPriority.LOW
                text = lowRegex.replace(text, "")
            }
        }

        bangPriorityRegex.find(text)?.let { match ->
            priority = when (match.groupValues[1].lowercase(Locale.ROOT)) {
                "high", "1" -> TaskPriority.HIGH
                "med", "medium", "2" -> TaskPriority.MEDIUM
                "low", "3" -> TaskPriority.LOW
                else -> priority
            }
            text = text.removeRange(match.range)
        }

        timeRegex.find(text)?.let { match ->
            val hour = match.groupValues[1].toIntOrNull() ?: return@let
            val minute = match.groupValues[2].ifEmpty { "00" }
            val meridiem = match.groupValues[3].lowercase(Locale.ROOT)
            if (hour in 0..23) {
                dueTime = if (meridiem.isNotEmpty()) {
                    "$hour:$minute ${meridiem.uppercase(Locale.ROOT)}"
                } else {
                    String.format(Locale.ROOT, "%d:%s", hour, minute)
                }
                text = text.removeRange(match.range)
            }
        }

        val dayKeywords = listOf(
            "today" to today,
            "tonight" to today,
            "tomorrow" to today.plusDays(1),
            "next week" to today.plusWeeks(1),
            "monday" to today.with(TemporalAdjusters.next(DayOfWeek.MONDAY)),
            "tuesday" to today.with(TemporalAdjusters.next(DayOfWeek.TUESDAY)),
            "wednesday" to today.with(TemporalAdjusters.next(DayOfWeek.WEDNESDAY)),
            "thursday" to today.with(TemporalAdjusters.next(DayOfWeek.THURSDAY)),
            "friday" to today.with(TemporalAdjusters.next(DayOfWeek.FRIDAY)),
            "saturday" to today.with(TemporalAdjusters.next(DayOfWeek.SATURDAY)),
            "sunday" to today.with(TemporalAdjusters.next(DayOfWeek.SUNDAY)),
        )

        for ((keyword, resolvedDate) in dayKeywords) {
            val regex = Regex("""\b${Regex.escape(keyword)}\b""", RegexOption.IGNORE_CASE)
            if (regex.containsMatchIn(text)) {
                dueDate = resolvedDate
                text = regex.replace(text, "")
                break
            }
        }

        val cleanedTitle = text
            .replace(Regex("""\s+"""), " ")
            .trim()
            .ifBlank { raw.trim() }

        return ParsedTaskDraft(
            title = cleanedTitle,
            dueDateIso = dueDate?.toString(),
            dueTimeLabel = dueTime,
            priority = priority,
        )
    }
}
