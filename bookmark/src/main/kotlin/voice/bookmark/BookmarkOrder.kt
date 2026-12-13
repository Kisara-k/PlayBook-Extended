package voice.bookmark

import voice.common.constants.SORTING_BOOKMARK_NAME
import voice.common.constants.SORTING_BOOKMARK_TIME
import voice.data.Bookmark
import voice.data.Chapter
import voice.data.markForPosition

/**
 * Sorts [bookmarks] by [sorting], then puts the ones in [newIds] at the bottom, oldest first,
 * so bookmarks added since the list was opened are easy to find.
 */
internal fun orderBookmarks(
  bookmarks: List<Bookmark>,
  chapters: List<Chapter>,
  sorting: Int,
  newIds: Collection<Bookmark.Id> = emptyList(),
): List<Bookmark> {
  val (new, old) = bookmarks.partition { it.id in newIds }
  val byPosition = compareBy<Bookmark>({ bookmark -> chapters.indexOfFirst { it.id == bookmark.chapterId } }, { it.time })
  val sorted = when (sorting) {
    SORTING_BOOKMARK_TIME -> old.sortedWith(byPosition)
    // by the name the list shows: untitled bookmarks show their chapter's name
    SORTING_BOOKMARK_NAME -> old.sortedWith(compareBy<Bookmark> { shownName(it, chapters)?.lowercase() }.then(byPosition))
    else -> old.sortedByDescending { it.addedAt }
  }
  return sorted + new.sortedBy { it.addedAt }
}

/** The name an untitled bookmark shows: its chapter mark's name. */
internal fun defaultName(
  bookmark: Bookmark,
  chapters: List<Chapter>,
): String? = chapters.find { it.id == bookmark.chapterId }?.markForPosition(bookmark.time)?.name

private fun shownName(
  bookmark: Bookmark,
  chapters: List<Chapter>,
): String? = bookmark.title?.takeUnless { it.isEmpty() } ?: defaultName(bookmark, chapters)
