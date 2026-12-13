package voice.bookmark.export

import android.content.Context
import android.net.Uri
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import voice.common.AppScope
import voice.common.BookId
import voice.data.Book
import voice.data.repo.BookRepository
import voice.data.repo.BookmarkRepo
import java.io.IOException
import java.time.ZoneId

@ContributesTo(AppScope::class)
interface BookmarkExportComponent {
  val bookmarkExporter: BookmarkExporter
  val bookmarkImporter: BookmarkImporter
}

class BookmarkExporter
@Inject constructor(
  private val bookRepo: BookRepository,
  private val bookmarkRepo: BookmarkRepo,
  private val context: Context,
) {

  /** The books with bookmarks: [bookId] only, or the whole library if it is null. */
  internal suspend fun load(bookId: BookId?): List<BookBookmarks> = withContext(Dispatchers.IO) {
    val books: List<Book> = if (bookId == null) bookRepo.all() else listOfNotNull(bookRepo.get(bookId))
    books.map { it.withBookmarks(bookmarkRepo.bookmarks(it.content)) }
      .filter { it.bookmarks.isNotEmpty() }
      .sortedBy { it.title.lowercase() }
  }

  /** Returns how many bookmarks were written. */
  internal suspend fun export(
    bookId: BookId?,
    format: BookmarkFormat,
    target: Uri,
  ): Int = withContext(Dispatchers.IO) {
    val books = load(bookId)
    val content = bookmarkFile(books, format, ZoneId.systemDefault())
    // "wt": replacing a longer file must not leave its end behind
    val stream = context.contentResolver.openOutputStream(target, "wt") ?: throw IOException("Can't open $target")
    stream.use { it.write(content.toByteArray()) }
    books.sumOf { it.bookmarks.size }
  }
}
