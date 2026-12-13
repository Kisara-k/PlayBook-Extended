package voice.data.repo

import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import voice.common.AppScope
import voice.common.BookId
import voice.data.Bookmark

/**
 * Bookmarks added from the player since their book's bookmark list was last shown.
 * Kept in memory only, so they stop counting as new when the app process ends.
 */
@SingleIn(AppScope::class)
class NewBookmarks
@Inject constructor() {

  private val byBook = mutableMapOf<BookId, MutableSet<Bookmark.Id>>()

  @Synchronized
  fun add(bookmark: Bookmark) {
    byBook.getOrPut(bookmark.bookId) { mutableSetOf() } += bookmark.id
  }

  @Synchronized
  fun remove(bookmark: Bookmark) {
    byBook[bookmark.bookId]?.remove(bookmark.id)
  }

  /** Returns the new bookmarks of [bookId] and forgets them, as the list is about to show them. */
  @Synchronized
  fun take(bookId: BookId): Set<Bookmark.Id> = byBook.remove(bookId).orEmpty()
}
