package voice.bookmark

import voice.common.BookId
import voice.data.Book
import voice.data.BookContent
import voice.data.Bookmark
import voice.data.Chapter
import voice.data.ChapterId
import java.time.Instant
import java.util.UUID

internal fun chapter(
  name: String,
  duration: Long,
) = Chapter(
  id = ChapterId(UUID.randomUUID().toString()),
  name = name,
  duration = duration,
  fileLastModified = Instant.EPOCH,
  markData = emptyList(),
  cover = null,
)

internal fun book(
  name: String,
  author: String? = null,
  chapters: List<Chapter> = listOf(chapter("Part 1", 60_000), chapter("Part 2", 60_000)),
  lastPlayedAt: Instant = Instant.EPOCH,
) = Book(
  content = BookContent(
    author = author,
    name = name,
    positionInChapter = 0,
    playbackSpeed = 1F,
    addedAt = Instant.EPOCH,
    chapters = chapters.map { it.id },
    cover = null,
    currentChapter = chapters.first().id,
    isActive = true,
    lastPlayedAt = lastPlayedAt,
    skipSilence = false,
    showChapterNumbers = false,
    useChapterCover = false,
    repeatMode = 0,
    id = BookId(UUID.randomUUID().toString()),
    gain = 0F,
  ),
  chapters = chapters,
)

internal fun Book.bookmark(
  chapter: Int,
  time: Long,
  title: String? = null,
  addedAt: Instant = Instant.EPOCH,
  setBySleepTimer: Boolean = false,
) = Bookmark(
  bookId = id,
  chapterId = chapters[chapter].id,
  title = title,
  time = time,
  addedAt = addedAt,
  setBySleepTimer = setBySleepTimer,
  id = Bookmark.Id.random(),
)
