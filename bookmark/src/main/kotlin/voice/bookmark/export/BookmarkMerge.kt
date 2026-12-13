package voice.bookmark.export

import voice.data.Book
import voice.data.Bookmark
import voice.data.markForPosition
import java.text.Normalizer
import java.time.Instant
import java.util.Locale
import kotlin.math.abs

/** Bookmarks this close to an existing one, with an equivalent name, are duplicates. */
internal const val DUPLICATE_WINDOW_MS = 2_000L

/** What the export writes as the name of a bookmark set by the sleep timer. */
private const val SLEEP_TIMER_NAME = "Sleep timer"

internal data class ImportCounts(
  val added: Int = 0,
  val renamed: Int = 0,
  val duplicates: Int = 0,
  /** Bookmarks of books not in the library. */
  val unmatched: Int = 0,
  /** Bookmarks past the end of the library book they matched. */
  val pastEnd: Int = 0,
) {
  val found: Int get() = added + renamed + duplicates + unmatched + pastEnd

  operator fun plus(other: ImportCounts) = ImportCounts(
    added + other.added,
    renamed + other.renamed,
    duplicates + other.duplicates,
    unmatched + other.unmatched,
    pastEnd + other.pastEnd,
  )
}

/**
 * The counts, the books in the file that matched no library book (in file order), and for
 * matched books the bookmarks whose chapter does not fit the library book.
 */
internal data class ImportResult(
  val counts: ImportCounts,
  val unmatchedBooks: List<ImportedBook>,
  val issues: List<BookIssues> = emptyList(),
)

/** [issues] of the bookmarks imported into the library book titled [title]. */
internal data class BookIssues(
  val title: String,
  val issues: List<ImportIssue>,
)

/**
 * A bookmark of a matched book that does not fit it, usually as its files changed since the export.
 * Only [PastEnd] is left out; the others are imported at their position in the book.
 */
internal sealed interface ImportIssue {
  val entry: ImportedBook.Entry

  data class PastEnd(override val entry: ImportedBook.Entry, val bookDuration: Long) : ImportIssue

  /** The book has no chapter with the file's chapter name. */
  data class MissingChapter(override val entry: ImportedBook.Entry) : ImportIssue

  /** The file puts the bookmark later in its chapter than the chapter lasts. */
  data class ChapterTooShort(override val entry: ImportedBook.Entry, val chapterDuration: Long) : ImportIssue

  /** The position in the book falls in another chapter than the file names. */
  data class OtherChapter(override val entry: ImportedBook.Entry, val placedIn: String) : ImportIssue
}

internal class BookMerge(
  /** New bookmarks and existing ones that took an imported name, to save. */
  val toSave: List<Bookmark>,
  val counts: ImportCounts,
  val issues: List<ImportIssue> = emptyList(),
)

/**
 * Pairs the imported books with library books by title (ignoring case, spacing and Unicode form);
 * the author, then the most recently played, breaks ties. Unmatched books map to null.
 */
internal fun matchBooks(
  imported: List<ImportedBook>,
  library: List<Book>,
): List<Pair<ImportedBook, Book?>> = imported.map { importedBook ->
  val sameTitle = library.filter { normalize(it.content.name) == normalize(importedBook.title) }
  val sameAuthor = sameTitle.filter { normalize(it.content.author.orEmpty()) == normalize(importedBook.author.orEmpty()) }
  importedBook to sameAuthor.ifEmpty { sameTitle }.maxByOrNull { it.content.lastPlayedAt }
}

/**
 * The entries to import into [book] from its own list: those of books with its title or,
 * if the file holds a single book, all of them, as the user chose this book.
 * Also returns the file's other books, which are not imported.
 */
internal fun entriesForBook(
  imported: List<ImportedBook>,
  book: Book,
): Pair<List<ImportedBook.Entry>, List<ImportedBook>> {
  val own = imported.filter { normalize(it.title) == normalize(book.content.name) }
  val chosen = own.ifEmpty { imported.takeIf { it.size == 1 }.orEmpty() }
  return chosen.flatMap { it.bookmarks } to imported.filter { it !in chosen }
}

/**
 * Merges [entries] into [book]'s [existing] bookmarks. An entry is a duplicate of a bookmark
 * (existing or added before it) within [DUPLICATE_WINDOW_MS] whose name is the same ignoring
 * case, or where either is untitled; an untitled bookmark then takes the imported name.
 * Entries past the end of the book are counted as [ImportCounts.pastEnd].
 */
internal fun mergeBookmarks(
  book: Book,
  existing: List<Bookmark>,
  entries: List<ImportedBook.Entry>,
  now: Instant,
): BookMerge {
  val chapterStarts = book.chapters.runningFold(0L) { start, chapter -> start + chapter.duration }
  fun positionInBook(bookmark: Bookmark): Long? {
    val index = book.chapters.indexOfFirst { it.id == bookmark.chapterId }
    return if (index < 0) null else chapterStarts[index] + bookmark.time
  }

  // current state, keyed by id so a renamed bookmark replaces its old version
  val all = LinkedHashMap<Bookmark.Id, Bookmark>().apply { existing.forEach { put(it.id, it) } }
  val saved = LinkedHashMap<Bookmark.Id, Bookmark>()
  var counts = ImportCounts()
  val issues = mutableListOf<ImportIssue>()
  // every chapter name the book shows, with its length; marks inside a file count as chapters
  val namedChapters = book.chapters.flatMap { chapter ->
    chapter.chapterMarks.map { mark -> normalize(mark.name ?: chapter.name.orEmpty()) to mark.endMs - mark.startMs + 1 }
  }

  entries.forEach { entry ->
    val index = book.chapters.indices.lastOrNull { chapterStarts[it] <= entry.positionInBook }
    if (index == null || book.chapters.isEmpty() || entry.positionInBook > book.duration) {
      counts = counts.copy(pastEnd = counts.pastEnd + 1)
      issues += ImportIssue.PastEnd(entry, book.duration)
      return@forEach
    }
    val chapter = book.chapters[index]
    val setBySleepTimer = entry.title == SLEEP_TIMER_NAME
    // the export names untitled bookmarks after their chapter
    val title = entry.title.trim().takeUnless { it.isEmpty() || setBySleepTimer || it == entry.chapter.trim() }

    val duplicate = all.values.firstOrNull { bookmark ->
      val position = positionInBook(bookmark) ?: return@firstOrNull false
      val otherTitle = bookmark.title?.takeUnless { it.isBlank() }
      abs(position - entry.positionInBook) <= DUPLICATE_WINDOW_MS &&
        (title == null || otherTitle == null || normalize(title) == normalize(otherTitle))
    }
    when {
      duplicate == null -> {
        val bookmark = Bookmark(
          bookId = book.id,
          chapterId = chapter.id,
          title = title,
          time = (entry.positionInBook - chapterStarts[index]).coerceAtMost((chapter.duration - 1).coerceAtLeast(0)),
          addedAt = entry.addedAt ?: now,
          setBySleepTimer = setBySleepTimer && title == null,
          id = Bookmark.Id.random(),
        )
        all[bookmark.id] = bookmark
        saved[bookmark.id] = bookmark
        counts = counts.copy(added = counts.added + 1)
        val placedIn = chapter.markForPosition(bookmark.time).name ?: chapter.name.orEmpty()
        chapterIssue(entry, placedIn, namedChapters)?.let(issues::add)
      }
      title != null && duplicate.title.isNullOrBlank() -> {
        val renamed = duplicate.copy(title = title, setBySleepTimer = false)
        all[renamed.id] = renamed
        // a bookmark added by this import is still one addition
        if (saved.put(renamed.id, renamed) == null) counts = counts.copy(renamed = counts.renamed + 1)
      }
      else -> counts = counts.copy(duplicates = counts.duplicates + 1)
    }
  }
  return BookMerge(saved.values.toList(), counts, issues)
}

private fun chapterIssue(
  entry: ImportedBook.Entry,
  placedIn: String,
  namedChapters: List<Pair<String, Long>>,
): ImportIssue? {
  val name = normalize(entry.chapter)
  if (name.isEmpty()) return null
  val lengths = namedChapters.filter { it.first == name }.map { it.second }
  return when {
    lengths.isEmpty() -> ImportIssue.MissingChapter(entry)
    entry.positionInChapter != null && entry.positionInChapter >= lengths.max() -> ImportIssue.ChapterTooShort(entry, lengths.max())
    normalize(placedIn) != name -> ImportIssue.OtherChapter(entry, placedIn)
    else -> null
  }
}

private fun normalize(text: String): String = Normalizer.normalize(text, Normalizer.Form.NFKC)
  .lowercase(Locale.ROOT)
  .replace(Regex("""\s+"""), " ")
  .trim()
