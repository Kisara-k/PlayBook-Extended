package voice.playbackScreen

import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import io.mockk.verifyOrder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Test
import voice.common.BookId
import voice.common.DispatcherProvider
import voice.common.navigation.Destination
import voice.common.navigation.Navigator
import voice.data.repo.AddedBookmark
import voice.data.repo.BookmarkRepo
import voice.data.repo.NewBookmarks
import voice.data.Book
import voice.data.BookContent
import voice.data.Bookmark
import voice.data.Chapter
import voice.data.ChapterId
import voice.playback.PlayerController
import voice.playback.playstate.PlayStateManager
import voice.pref.inmemory.InMemoryPref
import voice.sleepTimer.SleepTimer
import voice.sleepTimer.SleepTimerViewState
import java.time.Instant
import java.util.UUID
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

class BookPlayViewModelTest {

  private val scope = TestScope()
  private val sleepTimerPref = InMemoryPref(15)
  private val autoSleepTimerPref = InMemoryPref(false)
  private val autoSleepTimeStartPref = InMemoryPref("22:00")
  private val autoSleepTimeEndPref = InMemoryPref("05:00")
  private val currentVolumePref = InMemoryPref(20)
  private val paddingPref = InMemoryPref("0;0;0;0")
  private val playButtonStylePref = InMemoryPref(1)
  private val playerBackgroundPref = InMemoryPref(1)
  private val repeatModePref = InMemoryPref(0)
  private val seekTimePref = InMemoryPref(20)
  private val seekTimeRewindPref = InMemoryPref(10)
  private val showSliderVolumePref = InMemoryPref(true)
  private val skipButtonStylePref = InMemoryPref(1)
  private val useGestures = InMemoryPref(true)
  private val useHapticFeedback = InMemoryPref(true)
  private val scanCoverChapter = InMemoryPref(true)
  private val book = book()
  private val sleepTimer = mockk<SleepTimer> {
    var sleepTimerActive = false
    every { sleepAtEocFlow } returns MutableStateFlow(false)
    every { sleepTimerActive() } answers { sleepTimerActive }
    coEvery { setActive(any<Duration>()) } answers {
      sleepTimerActive = true
    }
    coEvery { setActive(any<Boolean>()) } answers {
      sleepTimerActive = firstArg()
    }
  }
  private val navigator = mockk<Navigator>(relaxUnitFun = true)
  private val addedBookmark = Bookmark(
    bookId = book.id,
    chapterId = book.currentChapter.id,
    addedAt = Instant.now(),
    setBySleepTimer = true,
    id = Bookmark.Id(UUID.randomUUID()),
    time = 0L,
    title = null,
  )
  private val bookmarkRepository = mockk<BookmarkRepo> {
    coEvery { addBookmarkAtBookPosition(book, any(), any()) } returns AddedBookmark(addedBookmark, added = true)
    coEvery { deleteBookmark(any()) } returns Unit
  }
  private val newBookmarks = NewBookmarks()
  private val player = mockk<PlayerController>(relaxUnitFun = true) {
    coEvery { withLivePosition(any()) } answers { firstArg() }
  }
  private val playStateManager = mockk<PlayStateManager>()
  private val viewModel = BookPlayViewModel(
    bookRepository = mockk {
      coEvery { get(book.id) } returns book
    },
    player = player,
    sleepTimer = sleepTimer,
    autoSleepTimerPref = autoSleepTimerPref,
    autoSleepTimerStart = autoSleepTimeStartPref,
    autoSleepTimerEnd = autoSleepTimeEndPref,
    playStateManager = playStateManager,
    currentBookId = mockk(),
    navigator = navigator,
    bookmarkRepository = bookmarkRepository,
    newBookmarks = newBookmarks,
    volumeGainFormatter = mockk(),
    batteryOptimization = mockk(),
    sleepTimePref = sleepTimerPref,
    bookId = book.id,
    dispatcherProvider = DispatcherProvider(scope.coroutineContext, scope.coroutineContext),
    audioVolume = mockk(),
    currentVolumePref = currentVolumePref,
    paddingPref = paddingPref,
    playButtonStylePref = playButtonStylePref,
    playerBackgroundPref = playerBackgroundPref,
    repeatModePref = repeatModePref,
    seekTimePref = seekTimePref,
    seekTimeRewindPref = seekTimeRewindPref,
    showSliderVolumePref = showSliderVolumePref,
    skipButtonStylePref = skipButtonStylePref,
    useGestures = useGestures,
    useHapticFeedback = useHapticFeedback,
    scanCoverChapter = scanCoverChapter,
    useAnimatedMarqueePref = InMemoryPref(true),
  )

  @Test
  fun sleepTimerValueChanging() = scope.runTest {
    fun assertDialogSleepTime(expected: Int) {
      viewModel.dialogState.value shouldBe BookPlayDialogViewState.SleepTimer(
        SleepTimerViewState(
          expected,
          autoSleepTimerPref.value,
          autoSleepTimeStartPref.value,
          autoSleepTimeEndPref.value,
        ),
      )
    }

    viewModel.toggleSleepTimer()
    assertDialogSleepTime(15)

    fun incrementAndAssert(time: Int) {
      viewModel.incrementSleepTime()
      assertDialogSleepTime(time)
    }

    fun decrementAndAssert(time: Int) {
      viewModel.decrementSleepTime()
      assertDialogSleepTime(time)
    }

    decrementAndAssert(10)
    decrementAndAssert(5)
    decrementAndAssert(4)
    decrementAndAssert(3)
    decrementAndAssert(2)
    decrementAndAssert(1)

    decrementAndAssert(1)

    incrementAndAssert(2)
    incrementAndAssert(3)
    incrementAndAssert(4)
    incrementAndAssert(5)
    incrementAndAssert(10)
    incrementAndAssert(15)
  }

  @Test
  fun sleepTimerSettingFixedValue() = scope.runTest {
    viewModel.toggleSleepTimer()
    viewModel.onAcceptSleepTime(10)
    sleepTimerPref.value shouldBe 15
    verify(exactly = 1) {
      sleepTimer.setActive(10.minutes)
    }
  }

  @Test
  fun bookmarkTapAddsUntitledBookmarkWithoutNavigating() = scope.runTest {
    viewModel.onBookmarkClick()
    runCurrent()
    coVerify(exactly = 1) {
      bookmarkRepository.addBookmarkAtBookPosition(book, null, false)
    }
    verify(exactly = 0) { navigator.goTo(any()) }
    newBookmarks.take(book.id).size shouldBe 1
    newBookmarks.take(book.id).size shouldBe 0
  }

  @Test
  fun undoDeletesTheBookmarkAndItIsNoLongerNew() = scope.runTest {
    viewModel.onBookmarkClick()
    runCurrent()
    viewModel.onBookmarkUndo(addedBookmark)
    runCurrent()
    coVerify(exactly = 1) { bookmarkRepository.deleteBookmark(addedBookmark.id) }
    newBookmarks.take(book.id) shouldBe emptySet()
  }

  @Test
  fun tapOnAnExistingBookmarkAnnouncesItWithoutMarkingItNew() = scope.runTest {
    coEvery { bookmarkRepository.addBookmarkAtBookPosition(book, any(), any()) } returns
      AddedBookmark(addedBookmark, added = false)
    val effects = mutableListOf<BookPlayViewEffect>()
    backgroundScope.launch { viewModel.viewEffects.toList(effects) }
    runCurrent()
    viewModel.onBookmarkClick()
    runCurrent()
    effects shouldBe listOf(BookPlayViewEffect.BookmarkAdded(addedBookmark, added = false))
    newBookmarks.take(book.id) shouldBe emptySet()
  }

  @Test
  fun bookmarkTapAnnouncesEachBookmark() = scope.runTest {
    val effects = mutableListOf<BookPlayViewEffect>()
    backgroundScope.launch { viewModel.viewEffects.toList(effects) }
    runCurrent()
    repeat(3) { viewModel.onBookmarkClick() }
    runCurrent()
    effects.filterIsInstance<BookPlayViewEffect.BookmarkAdded>().size shouldBe 3
  }

  @Test
  fun bookmarkToastTapGoesToBookmarkAndKeepsPlaying() {
    every { playStateManager.playState } returns PlayStateManager.PlayState.Playing
    val bookmark = Bookmark(
      bookId = book.id,
      chapterId = book.currentChapter.id,
      addedAt = Instant.now(),
      setBySleepTimer = false,
      id = Bookmark.Id(UUID.randomUUID()),
      time = 12_345L,
      title = null,
    )
    viewModel.onBookmarkToastClick(bookmark)
    verifyOrder {
      player.setPosition(12_345L, book.currentChapter.id)
      player.play()
    }
    verify(exactly = 0) { navigator.goTo(any()) }
  }

  @Test
  fun bookmarkHoldOpensBookmarkList() {
    viewModel.onBookmarkLongClick()
    verify(exactly = 1) { navigator.goTo(Destination.Bookmarks(book.id)) }
  }

  @Test
  fun deactivateSleepTimer() {
    viewModel.toggleSleepTimer()
    viewModel.onAcceptSleepTime(10)
    viewModel.toggleSleepTimer()
    verifyOrder {
      sleepTimer.setActive(10.minutes)
      sleepTimer.setActive(false)
    }
    sleepTimer.sleepTimerActive() shouldBe false
  }
}

private fun book(
  name: String = "TestBook",
  lastPlayedAtMillis: Long = 0L,
  addedAtMillis: Long = 0L,
): Book {
  val chapters = listOf(
    chapter(),
    chapter(),
  )
  return Book(
    content = BookContent(
      author = UUID.randomUUID().toString(),
      name = name,
      positionInChapter = 42,
      playbackSpeed = 1F,
      addedAt = Instant.ofEpochMilli(addedAtMillis),
      chapters = chapters.map { it.id },
      cover = null,
      currentChapter = chapters.first().id,
      isActive = true,
      lastPlayedAt = Instant.ofEpochMilli(lastPlayedAtMillis),
      skipSilence = false,
      showChapterNumbers = false,
      useChapterCover = false,
      repeatMode = 0,
      id = BookId(UUID.randomUUID().toString()),
      gain = 0F,
    ),
    chapters = chapters,
  )
}

private fun chapter(): Chapter {
  return Chapter(
    id = ChapterId("http://${UUID.randomUUID()}"),
    duration = 5.minutes.inWholeMilliseconds,
    fileLastModified = Instant.EPOCH,
    markData = emptyList(),
    name = "name",
    cover = null,
  )
}
