package voice.bookOverview.editBookCategory

import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.binding
import voice.bookOverview.bottomSheet.BottomSheetItem
import voice.bookOverview.bottomSheet.BottomSheetItemViewModel
import voice.bookOverview.di.BookOverviewScope
import voice.bookOverview.overview.BookOverviewCategory
import voice.bookOverview.overview.category
import voice.common.BookId
import voice.data.repo.BookRepository
import voice.playback.PlayerController
import java.time.Instant
import dev.zacsweers.metro.Inject

@BookOverviewScope
@ContributesIntoSet(BookOverviewScope::class, binding = binding<BottomSheetItemViewModel>())
class EditBookCategoryViewModel
@Inject
constructor(
  private val repo: BookRepository,
  private val playerController: PlayerController,
) : BottomSheetItemViewModel {

  override suspend fun items(bookId: BookId): List<BottomSheetItem> {
    val book = repo.get(bookId) ?: return emptyList()
    return when (book.category) {
      BookOverviewCategory.CURRENT_BY_LAST, BookOverviewCategory.CURRENT_BY_NAME, BookOverviewCategory.CURRENT_BY_AUTHOR -> listOf(
        BottomSheetItem.BookCategoryMarkAsNotStarted,
        BottomSheetItem.BookCategoryMarkAsCompleted,
      )
      BookOverviewCategory.NOT_STARTED_BY_NAME, BookOverviewCategory.NOT_STARTED_BY_LAST, BookOverviewCategory.NOT_STARTED_BY_AUTHOR -> listOf(
        BottomSheetItem.BookCategoryMarkAsCurrent,
        BottomSheetItem.BookCategoryMarkAsCompleted,
      )
      BookOverviewCategory.FINISHED_BY_LAST, BookOverviewCategory.FINISHED_BY_NAME, BookOverviewCategory.FINISHED_BY_AUTHOR -> listOf(
        BottomSheetItem.BookCategoryMarkAsCurrent,
        BottomSheetItem.BookCategoryMarkAsNotStarted,
      )
    }
  }

  override suspend fun onItemClick(
    bookId: BookId,
    item: BottomSheetItem,
  ) {
    val book = repo.get(bookId) ?: return

    val (currentChapter, positionInChapter) = when (item) {
      BottomSheetItem.BookCategoryMarkAsCurrent -> {
        book.chapters.first().id to 1L
      }
      BottomSheetItem.BookCategoryMarkAsNotStarted -> {
        book.chapters.first().id to 0L
      }
      BottomSheetItem.BookCategoryMarkAsCompleted -> {
        val lastChapter = book.chapters.last()
        lastChapter.id to lastChapter.duration
      }
      else -> return
    }

    repo.updateBook(book.id) {
      it.copy(
        currentChapter = currentChapter,
        positionInChapter = positionInChapter,
        lastPlayedAt = Instant.now(),
      )
    }
    playerController.seekIfLoaded(book.id, currentChapter, positionInChapter)
  }
}
