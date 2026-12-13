package voice.bookmark.export

import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

/** One book's bookmarks as read from a file written by [bookmarkFile]. */
internal data class ImportedBook(
  val title: String,
  val author: String?,
  val bookmarks: List<Entry>,
) {
  data class Entry(
    val title: String,
    val chapter: String,
    val positionInBook: Long,
    val addedAt: Instant?,
    /** Within [chapter], if the file says. */
    val positionInChapter: Long? = null,
  )
}

/** Reads a text or CSV file in the formats [bookmarkFile] writes; skips what it cannot read. */
internal fun readBookmarkFile(
  content: String,
  zone: ZoneId,
): List<ImportedBook> {
  val text = content.removePrefix("﻿")
  val firstLine = text.lineSequence().firstOrNull { it.isNotBlank() }?.trim() ?: return emptyList()
  return if (firstLine.startsWith("\"Book\"") || firstLine.startsWith("Book,")) {
    readCsv(text, zone)
  } else {
    readText(text, zone)
  }
}

private fun readCsv(
  text: String,
  zone: ZoneId,
): List<ImportedBook> {
  val rows = csvRows(text)
  val header = rows.firstOrNull()?.map { it.trim().lowercase() } ?: return emptyList()
  fun column(name: String) = header.indexOf(name)
  val book = column("book")
  val author = column("author")
  val title = column("bookmark")
  val chapter = column("chapter")
  val position = column("position in book")
  val positionInChapter = column("position in chapter")
  val added = column("added")
  if (book < 0 || position < 0) return emptyList()

  val books = LinkedHashMap<Pair<String, String>, MutableList<ImportedBook.Entry>>()
  rows.drop(1).forEach { row ->
    fun cell(index: Int) = row.getOrNull(index)?.trim().orEmpty()
    val positionInBook = parseClock(cell(position)) ?: return@forEach
    val bookTitle = cell(book).takeIf { it.isNotEmpty() } ?: return@forEach
    books.getOrPut(bookTitle to cell(author)) { mutableListOf() } += ImportedBook.Entry(
      title = cell(title),
      chapter = cell(chapter),
      positionInBook = positionInBook,
      addedAt = parseAdded(cell(added), zone),
      positionInChapter = parseClock(cell(positionInChapter)),
    )
  }
  return books.map { (key, entries) -> ImportedBook(key.first, key.second.ifEmpty { null }, entries) }
}

/** RFC 4180: quoted fields may hold commas, doubled quotes and line breaks. */
private fun csvRows(text: String): List<List<String>> {
  val rows = mutableListOf<List<String>>()
  var row = mutableListOf<String>()
  val field = StringBuilder()
  var quoted = false
  var i = 0
  fun endField() {
    row += field.toString()
    field.clear()
  }
  fun endRow() {
    endField()
    if (row.any { it.isNotBlank() }) rows += row
    row = mutableListOf()
  }
  while (i < text.length) {
    val c = text[i]
    when {
      quoted && c == '"' && text.getOrNull(i + 1) == '"' -> {
        field.append('"')
        i++
      }
      c == '"' -> quoted = !quoted
      quoted -> field.append(c)
      c == ',' -> endField()
      c == '\r' && text.getOrNull(i + 1) == '\n' -> {}
      c == '\n' || c == '\r' -> endRow()
      else -> field.append(c)
    }
    i++
  }
  if (field.isNotEmpty() || row.isNotEmpty()) endRow()
  return rows
}

private val underline = Regex("""^=+$""")
private val bookmarkLine = Regex("""^(\d+(?::\d{2}){1,2}(?:\.\d{1,3})?) {2}(.*)$""")
private val chapterLine = Regex("""^\s+Chapter: (.*), at ([\d:.]+)$""")
private val addedLine = Regex("""^\s+Added: (.*)$""")

private fun readText(
  text: String,
  zone: ZoneId,
): List<ImportedBook> {
  val lines = text.lines()
  fun isUnderline(index: Int) = lines.getOrNull(index)?.trim()?.let { it.length >= 3 && underline.matches(it) } == true
  val books = mutableListOf<ImportedBook>()
  var title: String? = null
  var author: String? = null
  val entries = mutableListOf<ImportedBook.Entry>()
  fun endBook() {
    title?.let { books += ImportedBook(it, author, entries.toList()) }
    entries.clear()
  }

  var i = 0
  while (i < lines.size) {
    val line = lines[i]
    when {
      line.isBlank() -> i++
      isUnderline(i + 1) -> {
        endBook()
        title = line.trim()
        author = null
        i += 2
      }
      lines.getOrNull(i + 1)?.isNotBlank() == true && isUnderline(i + 2) && !bookmarkLine.matches(line) -> {
        endBook()
        title = line.trim()
        author = lines[i + 1].trim()
        i += 3
      }
      else -> {
        val match = bookmarkLine.matchEntire(line)
        val position = match?.let { parseClock(it.groupValues[1]) }
        i++
        if (match == null || position == null || title == null) continue
        var chapter = ""
        var positionInChapter: Long? = null
        var addedAt: Instant? = null
        while (i < lines.size && lines[i].startsWith(" ")) {
          chapterLine.matchEntire(lines[i])?.let {
            chapter = it.groupValues[1]
            positionInChapter = parseClock(it.groupValues[2])
          }
          addedLine.matchEntire(lines[i])?.let { addedAt = parseAdded(it.groupValues[1].trim(), zone) }
          i++
        }
        entries += ImportedBook.Entry(match.groupValues[2].trim(), chapter, position, addedAt, positionInChapter)
      }
    }
  }
  endBook()
  return books.filter { it.bookmarks.isNotEmpty() }
}

/** Reads "h:mm:ss.mmm" or "m:ss.mmm", the fraction optional, as milliseconds. */
internal fun parseClock(value: String): Long? {
  val parts = value.trim().split(':')
  if (parts.size !in 2..3) return null
  val secondsPart = parts.last().split('.')
  if (secondsPart.size > 2) return null
  val seconds = secondsPart[0].toLongOrNull() ?: return null
  val millis = secondsPart.getOrNull(1)?.let { fraction ->
    if (fraction.isEmpty() || fraction.length > 3 || !fraction.all(Char::isDigit)) return null
    fraction.padEnd(3, '0').toLong()
  } ?: 0
  val minutes = parts[parts.size - 2].toLongOrNull() ?: return null
  val hours = if (parts.size == 3) parts[0].toLongOrNull() ?: return null else 0
  if (seconds !in 0..59 || minutes < 0 || hours < 0 || (parts.size == 3 && minutes > 59)) return null
  return ((hours * 60 + minutes) * 60 + seconds) * 1000 + millis
}

private val addedFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

private fun parseAdded(
  value: String,
  zone: ZoneId,
): Instant? = try {
  LocalDateTime.parse(value, addedFormat).atZone(zone).toInstant()
} catch (e: DateTimeParseException) {
  null
}
