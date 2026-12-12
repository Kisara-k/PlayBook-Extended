package voice.bookmark.export

import voice.common.formatTimeFraction
import voice.data.Book
import voice.data.Bookmark
import voice.data.markForPosition
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

internal enum class BookmarkFormat(
  val mimeType: String,
  val extension: String,
) {
  Text("text/plain", "txt"),
  Csv("text/csv", "csv"),
}

internal class BookBookmarks(
  val title: String,
  val author: String?,
  val bookmarks: List<Entry>,
) {
  class Entry(
    val title: String,
    val chapter: String,
    val positionInBook: Long,
    val positionInChapter: Long,
    val addedAt: Instant,
  )
}

/** Returns the bookmarks in the order they appear in the book. */
internal fun Book.withBookmarks(bookmarks: List<Bookmark>): BookBookmarks {
  return BookBookmarks(
    title = content.name,
    author = content.author,
    bookmarks = bookmarks.mapNotNull { bookmark ->
      val index = chapters.indexOfFirst { it.id == bookmark.chapterId }
      val chapter = chapters.getOrNull(index) ?: return@mapNotNull null
      val mark = chapter.markForPosition(bookmark.time)
      val chapterName = mark.name ?: chapter.name ?: ""
      BookBookmarks.Entry(
        title = bookmark.title?.takeUnless { it.isBlank() }
          ?: if (bookmark.setBySleepTimer) "Sleep timer" else chapterName,
        chapter = chapterName,
        positionInBook = chapters.take(index).sumOf { it.duration } + bookmark.time,
        positionInChapter = bookmark.time - mark.startMs,
        addedAt = bookmark.addedAt,
      )
    }.sortedBy { it.positionInBook },
  )
}

internal fun bookmarkFile(
  books: List<BookBookmarks>,
  format: BookmarkFormat,
  zone: ZoneId,
): String = when (format) {
  BookmarkFormat.Text -> textFile(books, zone)
  BookmarkFormat.Csv -> csvFile(books, zone)
}

private fun textFile(
  books: List<BookBookmarks>,
  zone: ZoneId,
): String = books.joinToString(separator = "\n\n") { book ->
  buildString {
    appendLine(book.title)
    book.author?.let(::appendLine)
    appendLine("=".repeat(book.title.length.coerceIn(3, 60)))
    book.bookmarks.forEach { bookmark ->
      appendLine()
      appendLine("${formatTimeFraction(bookmark.positionInBook, fractionDigits = 3)}  ${bookmark.title}")
      appendLine("    Chapter: ${bookmark.chapter}, at ${formatTimeFraction(bookmark.positionInChapter, fractionDigits = 3)}")
      appendLine("    Added: ${bookmark.addedAt.format(zone)}")
    }
  }
}

private fun csvFile(
  books: List<BookBookmarks>,
  zone: ZoneId,
): String {
  val rows = books.flatMap { book ->
    book.bookmarks.map { bookmark ->
      listOf(
        book.title,
        book.author ?: "",
        bookmark.title,
        bookmark.chapter,
        bookmark.positionInChapter.toClock(),
        bookmark.positionInBook.toClock(),
        bookmark.addedAt.format(zone),
      )
    }
  }
  val header = listOf("Book", "Author", "Bookmark", "Chapter", "Position in chapter", "Position in book", "Added")
  // Excel only reads UTF-8 with a byte order mark
  return (listOf(header) + rows).joinToString(separator = "\r\n", prefix = "﻿", postfix = "\r\n") { row ->
    row.joinToString(",") { "\"" + it.replace("\"", "\"\"") + "\"" }
  }
}

/** Always has hours, as spreadsheets read "4:30" as four hours and thirty minutes; milliseconds after the dot. */
private fun Long.toClock(): String {
  val seconds = this / 1000
  return "%d:%02d:%02d.%03d".format(java.util.Locale.ROOT, seconds / 3600, seconds / 60 % 60, seconds % 60, this % 1000)
}

private fun Instant.format(zone: ZoneId): String = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").format(atZone(zone))

internal fun bookmarkFileName(
  bookTitle: String?,
  format: BookmarkFormat,
): String {
  val name = if (bookTitle == null) "PlayBook bookmarks" else "${bookTitle.take(80)} bookmarks"
  return name.replace(Regex("""[\\/:*?"<>|\p{Cntrl}]"""), "_") + "." + format.extension
}
