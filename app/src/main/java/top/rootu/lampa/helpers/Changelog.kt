package top.rootu.lampa.helpers

/** Turns a GitHub release body (markdown) into the small HTML subset `Html.fromHtml` renders. */
object Changelog {
    private const val DIM = "#9E9E9E"
    private const val ACCENT = "#4FC3F7"

    private val entry = Regex("""^[*-]\s+(.*?)(?:\s+by\s+@([\w-]+))?(?:\s+in\s+\S*?/pull/(\d+))?\s*$""")
    private val link = Regex("""\[([^\]]*)]\([^)]*\)""")
    private val bareUrl = Regex("""https?://\S+""")
    private val bold = Regex("""\*\*(.+?)\*\*""")
    private val skippedSections = setOf("new contributors")

    fun toHtml(tag: String, publishedAt: String, body: String, highlight: Boolean): String {
        val title = if (highlight) "<font color='white'><b>$tag</b></font>" else tag
        val date = publishedAt.take(10) // yyyy-MM-dd
        val sb = StringBuilder("$title &nbsp;<font color='$DIM'><small>$date</small></font><br>")
        var inCode = false
        var skipSection = false
        for (raw in body.lines()) {
            val line = raw.trim()
            if (line.startsWith("```")) { inCode = !inCode; continue }
            if (inCode || line.isEmpty()) continue
            if (line.startsWith("**Full Changelog**") || line.startsWith("**SHA-256**")) continue
            if (line.startsWith("#")) {
                val head = line.trimStart('#').trim()
                skipSection = head.lowercase() in skippedSections
                if (!skipSection) sb.append("<font color='$ACCENT'><b>${inline(head)}</b></font><br>")
                continue
            }
            if (skipSection) continue
            val m = entry.matchEntire(line)
            if (m == null) {
                sb.append("${inline(line)}<br>")
                continue
            }
            val (text, author, pr) = m.destructured
            sb.append("&nbsp;&nbsp;• ${inline(text)}")
            val meta = listOfNotNull(pr.takeIf { it.isNotEmpty() }?.let { "#$it" },
                author.takeIf { it.isNotEmpty() }?.let { "@$it" })
            if (meta.isNotEmpty()) sb.append(" <font color='$DIM'><small>${meta.joinToString(" ")}</small></font>")
            sb.append("<br>")
        }
        return sb.append("<br>").toString()
    }

    private fun inline(s: String): String =
        esc(s.replace(link, "$1").replace(bareUrl, "").trim())
            .replace(bold, "<b>$1</b>")

    private fun esc(s: String) = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
}
