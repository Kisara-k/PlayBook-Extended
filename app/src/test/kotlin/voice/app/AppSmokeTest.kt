package voice.app

import android.content.ComponentName
import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import voice.app.features.MainActivity
import voice.app.injection.App
import voice.app.injection.appComponent
import voice.common.BookId
import voice.common.navigation.Destination
import voice.data.BookContent
import voice.data.Chapter
import voice.data.ChapterId
import voice.data.MarkData
import java.io.File
import java.time.Instant
import voice.playback.session.PlaybackService
import voice.common.R as CommonR
import voice.strings.R as StringsR

/** Starts the real app, so a broken dependency graph, database or navigation fails here. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xhdpi")
class AppSmokeTest {

  @get:Rule
  val compose = createEmptyComposeRule()

  private val app = ApplicationProvider.getApplicationContext<App>()
  private val bookId = BookId("file:///books/example")

  @Before
  fun setUp() = runBlocking {
    // Robolectric's fake binding crashes the media controller, so no playback here
    Shadows.shadowOf(app).declareComponentUnbindable(ComponentName(app, PlaybackService::class.java))
    // the scan deactivates all books outside of the library folders
    app.mediaScanner.scannerActive.first { !it }
    Thread.sleep(500)
  }

  @Test
  fun `the first start shows the onboarding`() {
    ActivityScenario.launch(MainActivity::class.java).use {
      waitForText(app.getString(StringsR.string.onboarding_welcome_subtitle))
      screenshot("onboarding")
    }
  }

  @Test
  fun `a book opens in the player and going back shows the library`() {
    addBook()
    launchWithBook().use { scenario ->
      waitForText("Chapter two")
      screenshot("player")
      scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
      // the library rescans and drops the book, which is in no library folder
      waitForText(app.getString(StringsR.string.voice_intro_first_book))
      screenshot("library")
    }
  }

  @Test
  fun `the settings offer themes without a purchase`() {
    addBook()
    launchWithBook().use { scenario ->
      scenario.onActivity { it.navigator.goTo(Destination.Settings) }
      val theme = app.getString(CommonR.string.theme)
      waitForText(theme)
      screenshot("settings")
      compose.onAllNodesWithText(theme)[0].performClick()
      waitForText(app.getString(CommonR.string.dark_theme))
      screenshot("theme")
    }
  }

  private fun launchWithBook(): ActivityScenario<MainActivity> {
    ActivityScenario.launch(MainActivity::class.java).use { scenario ->
      scenario.onActivity { activity ->
        runBlocking { activity.currentBook.updateData { bookId } }
      }
    }
    return ActivityScenario.launch(MainActivity.goToBookIntent(app))
  }

  private fun addBook() = runBlocking {
    val chapter = Chapter(
      id = ChapterId("file:///books/example/book.m4b"),
      name = "book",
      duration = 3_600_000,
      fileLastModified = Instant.EPOCH,
      markData = listOf(MarkData(0, "Chapter one"), MarkData(600_000, "Chapter two")),
      cover = null,
    )
    appComponent.chapterRepo.put(chapter)
    appComponent.bookContentRepo.put(
      BookContent(
        id = bookId,
        playbackSpeed = 1F,
        skipSilence = false,
        showChapterNumbers = false,
        useChapterCover = false,
        repeatMode = 0,
        isActive = true,
        lastPlayedAt = Instant.now(),
        author = "Example author",
        name = "Example book",
        addedAt = Instant.now(),
        chapters = listOf(chapter.id),
        currentChapter = chapter.id,
        positionInChapter = 900_000,
        cover = null,
        gain = 0F,
      ),
    )
  }

  private fun waitForText(text: String) {
    compose.waitUntil(timeoutMillis = 10_000) {
      compose.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty()
    }
  }

  private fun screenshot(name: String) {
    val file = File("build/screenshots/$name.png")
    file.parentFile!!.mkdirs()
    file.outputStream().use {
      compose.onRoot().captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, it)
    }
  }
}
