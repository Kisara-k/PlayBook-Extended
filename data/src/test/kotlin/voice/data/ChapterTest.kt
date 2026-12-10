package voice.data

import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import org.junit.Test
import java.time.Instant

class ChapterTest {

  @Test
  fun `filters duplicates`() {
    test(
      chapterStarts = listOf(0, 5000, 5000, 10000),
      expected = listOf(
        MarkPosition(0, 4999),
        MarkPosition(5000, 9999),
        MarkPosition(10000, 19999),
      ),
      duration = 20_000,
    )
  }

  @Test
  fun `missing start position`() {
    test(
      chapterStarts = listOf(5000, 10000),
      expected = listOf(
        MarkPosition(0, 9999),
        MarkPosition(10000, 19999),
      ),
      duration = 20_000,
    )
  }

  @Test
  fun `exceeding end position`() {
    test(
      chapterStarts = listOf(0, 10000, 19999),
      expected = listOf(
        MarkPosition(0, 9999),
        MarkPosition(10000, 19999),
      ),
      duration = 20_000,
    )
  }

  @Test
  fun `marks without duration`() {
    test(
      chapterStarts = listOf(0, 5000, 5001, 5002, 10000),
      expected = listOf(
        MarkPosition(0, 4999),
        MarkPosition(5000, 9999),
        MarkPosition(10000, 19999),
      ),
    )
  }

  @Test
  fun `on single chapter creates fallback`() {
    test(
      chapterStarts = listOf(5000),
      expected = listOf(
        MarkPosition(0, 19999),
      ),
    )
  }

  @Test
  fun `on missing chapters creates a single fallback`() {
    test(
      chapterStarts = listOf(),
      expected = listOf(
        MarkPosition(0, 19999),
      ),
    )
  }

  @Test
  fun `negative start points are ignored`() {
    test(
      chapterStarts = listOf(-2, 5000),
      expected = listOf(
        MarkPosition(0, 19999),
      ),
    )
  }

  @Test
  fun `negative start points without following below zero are ignored`() {
    test(
      chapterStarts = listOf(-2, 0),
      expected = listOf(
        MarkPosition(0, 19999),
      ),
    )
  }

  @Test
  fun `no duration mark on first position`() {
    test(
      chapterStarts = listOf(0, 1, 5000),
      expected = listOf(
        MarkPosition(0, 4999),
        MarkPosition(5000, 19999),
      ),
      duration = 20_000,
    )
  }

  @Test
  fun `chapters of a second or less are merged into the next one`() {
    test(
      chapterStarts = listOf(0, 5000, 5800, 10000),
      expected = listOf(
        MarkPosition(0, 4999),
        MarkPosition(5000, 9999),
        MarkPosition(10000, 19999),
      ),
    )
  }

  @Test
  fun `the last mark lasts until the end of the file`() {
    val chapter = chapter(duration = 20_000, 0, 10_000, 19_500)
    listOf(19_400L, 19_998L, 20_000L, 20_050L).forEach {
      chapter.markForPosition(it).startMs shouldBe 10_000
    }
  }

  @Test
  fun `a file without a known length has a mark`() {
    listOf(0L, 1L, Long.MIN_VALUE + 1).forEach { duration ->
      chapter(duration).chapterMarks.size shouldBe 1
      chapter(duration, 0, 5_000).chapterMarks.size shouldBe 1
    }
  }

  private fun chapter(
    duration: Long,
    vararg starts: Long,
  ) = Chapter(
    id = ChapterId(""),
    name = "Chapter",
    duration = duration,
    fileLastModified = Instant.EPOCH,
    markData = starts.map { MarkData(it, "Mark") },
    cover = null,
  )

  private fun test(
    chapterStarts: List<Int>,
    expected: List<MarkPosition>,
    duration: Long = 20_000L,
  ) {
    val positions = Chapter(
      duration = duration,
      fileLastModified = Instant.now(),
      id = ChapterId(""),
      markData = chapterStarts.sorted().mapIndexed { index, i ->
        MarkData(
          startMs = i.toLong(),
          name = "Mark $index",
        )
      },
      name = "Chapter",
      cover = null,
    ).chapterMarks.map { MarkPosition(it.startMs, it.endMs) }

    positions.shouldContainExactly(expected)
  }

  data class MarkPosition(
    val start: Long,
    val end: Long,
  )
}
