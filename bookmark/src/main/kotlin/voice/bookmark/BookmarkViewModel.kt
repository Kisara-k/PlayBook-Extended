package voice.bookmark

import android.content.Context
import android.text.format.DateUtils
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.datastore.core.DataStore
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import voice.common.BookId
import voice.common.constants.MINI_PLAYER_PLAYER
import voice.common.constants.SORTING_BOOKMARK_NAME
import voice.common.constants.SORTING_BOOKMARK_TIME
import voice.common.formatTimeFraction
import voice.common.navigation.Navigator
import voice.common.pref.CurrentBook
import voice.common.pref.PrefKeys
import voice.data.Bookmark
import voice.data.Chapter
import voice.data.markForPosition
import voice.data.repo.BookRepository
import voice.data.repo.BookmarkRepo
import voice.playback.PlayerController
import voice.playback.playstate.PlayStateManager
import voice.pref.Pref
import voice.strings.R
import java.time.Instant
import java.time.temporal.ChronoUnit
import dev.zacsweers.metro.Named
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes

class BookmarkViewModel
@AssistedInject constructor(
  @CurrentBook
  private val currentBook: DataStore<BookId?>,
  private val repo: BookRepository,
  private val bookmarkRepo: BookmarkRepo,
  private val playStateManager: PlayStateManager,
  private val playerController: PlayerController,
  private val navigator: Navigator,
  private val context: Context,
  @Named(PrefKeys.PADDING)
  private val paddingPref: Pref<String>,
  @Named(PrefKeys.SORTING_BOOKMARK)
  private val sortingBookmarkPref: Pref<Int>,
  @Named(PrefKeys.MINI_PLAYER_STYLE)
  private val miniPlayerStylePref: Pref<Int>,
  @Named(PrefKeys.USE_GESTURES)
  private val useGestures: Pref<Boolean>,
  @Named(PrefKeys.USE_HAPTIC_FEEDBACK)
  private val useHapticFeedback: Pref<Boolean>,
  @Assisted
  private val bookId: BookId,
) {

  private val scope = MainScope()
  private var bookmarks by mutableStateOf<List<Bookmark>>(emptyList())
  private var chapters by mutableStateOf<List<Chapter>>(emptyList())

  // Compose state, so the sort menu redraws even when re-sorting leaves the list unchanged.
  private var sorting by mutableStateOf(sortingBookmarkPref.value)

  private var shouldScrollTo by mutableStateOf<Bookmark.Id?>(null)
  private var dialogViewState: BookmarkDialogViewState by mutableStateOf(BookmarkDialogViewState.None)

  @Composable
  fun viewState(): BookmarkViewState {
    LaunchedEffect(bookId) {
      val book = repo.get(bookId)
      if (book != null) {
        chapters = book.chapters
        bookmarks = bookmarkRepo.bookmarks(book.content).sorted(sorting)
      }
    }
    val paddings by remember { paddingPref.flow }.collectAsState(initial = "0;0;0;0")
    val miniPlayerStyle = miniPlayerStylePref.flow.collectAsState(initial = MINI_PLAYER_PLAYER).value
    val useGestures = useGestures.flow.collectAsState(initial = true).value
    val useHapticFeedback = useHapticFeedback.flow.collectAsState(initial = true).value
    return BookmarkViewState(
      bookmarks = bookmarks.mapNotNull { bookmark ->
        // missing if a rescan changed the book
        val currentChapter = chapters.find { it.id == bookmark.chapterId } ?: return@mapNotNull null
        val bookmarkTitle = bookmark.title
        val title: String = when {
          bookmark.setBySleepTimer -> {
            val justNowThreshold = 1.minutes
            if (ChronoUnit.MILLIS.between(bookmark.addedAt, Instant.now()).milliseconds < justNowThreshold) {
              context.getString(R.string.bookmark_just_now)
            } else {
              DateUtils.getRelativeDateTimeString(
                context,
                bookmark.addedAt.toEpochMilli(),
                justNowThreshold.inWholeMilliseconds,
                2.days.inWholeMilliseconds,
                0,
              ).toString()
            }
          }
          !bookmarkTitle.isNullOrEmpty() -> bookmarkTitle
          else -> currentChapter.markForPosition(bookmark.time).name ?: ""
        }
        val currentChapterNumber = chapters.indexOf(currentChapter) + 1
        val chaptersSize = chapters.size
        val justNowThreshold = 1.minutes
        val date = if (ChronoUnit.MILLIS.between(bookmark.addedAt, Instant.now()).milliseconds < justNowThreshold) {
          context.getString(R.string.bookmark_just_now)
        } else {
          DateUtils.getRelativeDateTimeString(
            context,
            bookmark.addedAt.toEpochMilli(),
            justNowThreshold.inWholeMilliseconds,
            2.days.inWholeMilliseconds,
            0,
          ).toString()
        }

        BookmarkItemViewState(
          title = title,
          subtitle = formatTimeFraction(bookmark.time),
          id = bookmark.id,
          showSleepIcon = bookmark.setBySleepTimer,
          chapterNumber = "$currentChapterNumber/$chaptersSize",
          date = date,
          useGestures = useGestures,
          useHapticFeedback= useHapticFeedback,
        )
      },
      shouldScrollTo = shouldScrollTo,
      dialogViewState = dialogViewState,
      paddings = paddings,
      sorted = sorting,
      miniPlayerStyle = miniPlayerStyle,
    )
  }

  fun deleteBookmark(id: Bookmark.Id) {
    scope.launch {
      bookmarkRepo.deleteBookmark(id)
      bookmarks = bookmarks.filter { it.id != id }
    }
  }

  fun selectBookmark(id: Bookmark.Id) {
    val bookmark = bookmarks.find { it.id == id }
      ?: return

    val wasPlaying = playStateManager.playState == PlayStateManager.PlayState.Playing

    scope.launch {
      currentBook.updateData { bookId }
    }
    playerController.setPosition(bookmark.time, bookmark.chapterId)

    if (wasPlaying) {
      playerController.play()
    }

    navigator.goBack()
  }

  fun editBookmark(
    id: Bookmark.Id,
    newTitle: String,
  ) {
    scope.launch {
      bookmarks.find { it.id == id }?.let {
        val withNewTitle = it.copy(
          title = newTitle,
          setBySleepTimer = false,
        )
        bookmarkRepo.addBookmark(withNewTitle)
        val index = bookmarks.indexOfFirst { bookmarkId -> bookmarkId.id == id }
        bookmarks = bookmarks.toMutableList().apply {
          this[index] = withNewTitle
        }
      }
    }
  }

  fun addBookmark(name: String) {
    scope.launch {
      val book = playerController.withLivePosition(repo.get(bookId) ?: return@launch)
      val newBookmark = bookmarkRepo.addBookmarkAtBookPosition(
        book = book,
        title = name,
        setBySleepTimer = false,
      )
      chapters = book.chapters
      bookmarks = (bookmarks + newBookmark).sorted(sorting)
      shouldScrollTo = newBookmark.id
    }
  }

  fun sortBookmarks(sorting: Int) {
    sortingBookmarkPref.value = sorting
    this.sorting = sorting
    bookmarks = bookmarks.sorted(sorting)
    shouldScrollTo = bookmarks.firstOrNull()?.id
  }

  private fun List<Bookmark>.sorted(sorting: Int): List<Bookmark> {
    val byPosition = compareBy<Bookmark>({ bookmark -> chapters.indexOfFirst { it.id == bookmark.chapterId } }, { it.time })
    return when (sorting) {
      SORTING_BOOKMARK_TIME -> sortedWith(byPosition)
      // by the name the list shows: untitled bookmarks show their chapter's name
      SORTING_BOOKMARK_NAME -> sortedWith(compareBy<Bookmark> { shownName(it)?.lowercase() }.then(byPosition))
      else -> sortedByDescending { it.addedAt }
    }
  }

  private fun shownName(bookmark: Bookmark): String? = bookmark.title?.takeUnless { it.isEmpty() }
    ?: chapters.find { it.id == bookmark.chapterId }?.markForPosition(bookmark.time)?.name

  fun onScrollConfirm() {
    shouldScrollTo = null
  }

  fun closeDialog() {
    dialogViewState = BookmarkDialogViewState.None
  }

  fun onAddClick() {
    dialogViewState = BookmarkDialogViewState.AddBookmark
  }

  fun onEditClick(id: Bookmark.Id) {
    val bookmark = bookmarks.find { it.id == id } ?: return
    dialogViewState = BookmarkDialogViewState.EditBookmark(id, bookmark.title)
  }

  fun closeScreen() {
    navigator.goBack()
  }

  @AssistedFactory
  interface Factory {
    fun create(bookId: BookId): BookmarkViewModel
  }
}
