package voice.playbackScreen

import voice.data.Bookmark
import voice.data.Chapter
import voice.data.markForPosition

/**
 * The number of [bookmarks] in each chapter mark of [chapters], in the order of the marks across
 * all chapters (the chapter list's order). A bookmark counts for the mark that holds its position,
 * as the player picks the mark for a position.
 */
internal fun bookmarkCountsPerMark(chapters: List<Chapter>, bookmarks: List<Bookmark>): List<Int> {
  val byChapter = bookmarks.groupBy { it.chapterId }
  return chapters.flatMap { chapter ->
    val counts = IntArray(chapter.chapterMarks.size)
    byChapter[chapter.id]?.forEach { bookmark ->
      val mark = chapter.markForPosition(bookmark.time)
      val index = chapter.chapterMarks.indexOf(mark)
      if (index >= 0) counts[index]++
    }
    counts.toList()
  }
}
