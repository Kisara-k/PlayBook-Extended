package voice.app.scanner

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.runner.RunWith
import voice.app.scanner.matroska.MatroskaMetaDataExtractor
import voice.app.scanner.mp4.Mp4ChapterExtractor
import voice.data.MarkData
import voice.documentfile.FileBasedDocumentFile
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

@RunWith(AndroidJUnit4::class)
internal class MediaAnalyzerTest {

  private val analyzer = MediaAnalyzer(
    context = ApplicationProvider.getApplicationContext(),
    mp4ChapterExtractor = Mp4ChapterExtractor(ApplicationProvider.getApplicationContext()),
    matroskaExtractorFactory = MatroskaMetaDataExtractor.Factory(ApplicationProvider.getApplicationContext()),
  )

  private fun parse(name: String): Metadata {
    val file = File(javaClass.classLoader!!.getResource(name)!!.file)
    return assertNotNull(runBlocking { analyzer.analyze(FileBasedDocumentFile(file)) })
  }

  @Test
  fun mkaTagsAndChapters() {
    val metadata = parse("mka_simple_chapters.mka")

    assertEquals("Your Album Title", metadata.title)
    assertEquals("Your Artist Name", metadata.artist)
    assertEquals("Your Album Name", metadata.album)
    assertEquals(
      listOf(
        MarkData(startMs = 0L, name = "Intro"),
        MarkData(startMs = 150000L, name = "Baby prepares to rock"),
        MarkData(startMs = 162300L, name = "Baby rocks the house"),
      ),
      metadata.chapters,
    )
  }

  @Test
  fun videoFileChapters() {
    val metadata = parse("video_with_chapters.mov")

    assertEquals(
      listOf(MarkData(startMs = 0L, name = "First"), MarkData(startMs = 2000L, name = "Second")),
      metadata.chapters,
    )
  }
}
