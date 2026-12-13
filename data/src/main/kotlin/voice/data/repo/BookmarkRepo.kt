package voice.data.repo

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import voice.data.Book
import voice.data.BookContent
import voice.data.ADD_DUPLICATE_WINDOW_MS
import voice.data.Bookmark
import voice.data.isDuplicateBookmark
import voice.data.repo.internals.AppDb
import voice.data.repo.internals.dao.BookmarkDao
import voice.data.repo.internals.transaction
import voice.data.SQLITE_MAX_VARIABLE_NUMBER
import voice.data.runForMaxSqlVariableNumber
import voice.logging.core.Logger
import java.time.Instant
import dev.zacsweers.metro.Inject

class BookmarkRepo
@Inject constructor(
  private val dao: BookmarkDao,
  private val appDb: AppDb,
) {

  suspend fun deleteBookmark(id: Bookmark.Id) {
    dao.deleteBookmark(id)
  }

  suspend fun addBookmark(bookmark: Bookmark) {
    dao.addBookmark(bookmark)
  }

  // so two quick taps cannot both miss the other and add the same bookmark twice
  private val addLock = Mutex()

  /**
   * Adds a bookmark at [book]'s position, unless one at that exact position already counts as the
   * same by [isDuplicateBookmark] (window [ADD_DUPLICATE_WINDOW_MS]); then returns that one, not added.
   */
  suspend fun addBookmarkAtBookPosition(
    book: Book,
    title: String?,
    setBySleepTimer: Boolean,
  ): AddedBookmark {
    return withContext(Dispatchers.IO) {
      addLock.withLock {
        val chapterId = book.content.currentChapter
        val time = book.content.positionInChapter
        val existing = dao.allForChapters(listOf(chapterId)).firstOrNull {
          isDuplicateBookmark(time, title, it.time, it.title, ADD_DUPLICATE_WINDOW_MS)
        }
        if (existing != null) {
          Logger.v("Not adding a duplicate of bookmark=$existing")
          return@withLock AddedBookmark(existing, added = false)
        }
        val bookMark = Bookmark(
          title = title,
          time = time,
          id = Bookmark.Id.random(),
          addedAt = Instant.now(),
          setBySleepTimer = setBySleepTimer,
          chapterId = chapterId,
          bookId = book.id,
        )
        addBookmark(bookMark)
        Logger.v("Added bookmark=$bookMark")
        AddedBookmark(bookMark, added = true)
      }
    }
  }

  suspend fun bookmarks(book: BookContent): List<Bookmark> {
    val chapters = book.chapters
    return appDb.transaction {
      chapters.runForMaxSqlVariableNumber {
        dao.allForChapters(it)
      }
    }
  }

  /** The bookmarks of [book], updated as bookmarks are added or deleted. */
  fun bookmarksFlow(book: BookContent): Flow<List<Bookmark>> {
    val chapters = book.chapters
    if (chapters.isEmpty()) return flowOf(emptyList())
    val flows = chapters.chunked(SQLITE_MAX_VARIABLE_NUMBER).map { dao.flowForChapters(it) }
    return combine(flows) { parts -> parts.flatMap { it } }
  }
}

/** The result of [BookmarkRepo.addBookmarkAtBookPosition]: the new bookmark, or the one already there. */
data class AddedBookmark(val bookmark: Bookmark, val added: Boolean)
