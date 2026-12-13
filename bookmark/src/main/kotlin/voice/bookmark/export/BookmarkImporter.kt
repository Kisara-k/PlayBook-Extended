package voice.bookmark.export

import android.content.Context
import android.net.Uri
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import voice.common.BookId
import voice.data.repo.BookRepository
import voice.data.repo.BookmarkRepo
import java.io.IOException
import java.time.Instant
import java.time.ZoneId

class BookmarkImporter
@Inject constructor(
  private val bookRepo: BookRepository,
  private val bookmarkRepo: BookmarkRepo,
  private val context: Context,
) {

  /** Imports [source] into [bookId], or into the matching library books if it is null. */
  internal suspend fun import(
    bookId: BookId?,
    source: Uri,
  ): ImportResult = withContext(Dispatchers.IO) {
    val stream = context.contentResolver.openInputStream(source) ?: throw IOException("Can't open $source")
    val content = stream.use { it.readBytes().decodeToString() }
    val imported = readBookmarkFile(content, ZoneId.systemDefault())
    val now = Instant.now()

    val (targets, unmatchedBooks) = if (bookId == null) {
      val matches = matchBooks(imported, bookRepo.all())
      // books matched more than once merge in one go, so later entries see earlier ones
      val matched = matches.mapNotNull { (importedBook, book) -> book?.let { it to importedBook.bookmarks } }
        .groupBy({ it.first }, { it.second })
        .map { (book, entryLists) -> book to entryLists.flatten() }
      matched to matches.filter { it.second == null }.map { it.first }
    } else {
      val book = bookRepo.get(bookId) ?: throw IOException("No book $bookId")
      val (entries, others) = entriesForBook(imported, book)
      listOf(book to entries) to others
    }

    var counts = ImportCounts(unmatched = unmatchedBooks.sumOf { it.bookmarks.size })
    val issues = targets.mapNotNull { (book, entries) ->
      val merge = mergeBookmarks(book, bookmarkRepo.bookmarks(book.content), entries, now)
      merge.toSave.forEach { bookmarkRepo.addBookmark(it) }
      counts += merge.counts
      merge.issues.takeIf { it.isNotEmpty() }?.let { BookIssues(book.content.name, it) }
    }
    ImportResult(counts, unmatchedBooks, issues)
  }
}
