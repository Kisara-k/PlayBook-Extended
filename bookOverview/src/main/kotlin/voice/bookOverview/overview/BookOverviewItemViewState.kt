package voice.bookOverview.overview

import android.text.format.DateUtils
import androidx.compose.runtime.Immutable
import voice.common.BookId
import voice.common.compose.ImmutableFile
import voice.common.listeningTimeMs
import voice.data.Book
import voice.logging.core.Logger

@Immutable
data class BookOverviewItemViewState(
  val name: String,
  val author: String?,
  val cover: ImmutableFile?,
  val progress: Float,
  val id: BookId,
  val remainingTime: String,
)

internal fun Book.toItemViewState(scanCoverChapter: Boolean) = BookOverviewItemViewState(
  name = content.name,
  author = content.author,
  cover = if (content.useChapterCover && scanCoverChapter) currentChapter.cover?.let(::ImmutableFile) else content.cover?.let(::ImmutableFile),
  id = id,
  progress = progress(),
  // as long as it takes to hear at the book's speed, like the player shows it
  remainingTime = DateUtils.formatElapsedTime(listeningTimeMs(duration - position, content.playbackSpeed) / 1000),
)

private fun Book.progress(): Float {
  val globalPosition = position
  val totalDuration = duration
  val progress = globalPosition.toFloat() / totalDuration.toFloat()
  if (progress < 0F) {
    Logger.w("Couldn't determine progress for book=$this")
  }
  return progress.coerceIn(0F, 1F)
}
