package voice.bookmark.export

import io.kotest.matchers.shouldBe
import org.junit.Test
import java.time.Instant
import java.time.ZoneOffset

class BookmarkFileTest {

  private val books = listOf(
    BookBookmarks(
      title = "A Book",
      author = "An Author",
      bookmarks = listOf(
        BookBookmarks.Entry(
          title = "Say \"hi\", twice",
          chapter = "Part 2",
          positionInBook = 3_905_123,
          positionInChapter = 270_123,
          addedAt = Instant.parse("2026-12-11T03:24:00Z"),
        ),
      ),
    ),
    BookBookmarks(
      title = "Büch",
      author = null,
      bookmarks = listOf(
        BookBookmarks.Entry("Note", "Part 1", 5_000, 5_000, Instant.parse("2026-12-10T10:00:00Z")),
      ),
    ),
  )

  @Test
  fun csv() {
    bookmarkFile(books, BookmarkFormat.Csv, ZoneOffset.UTC) shouldBe "﻿" + listOf(
      """"Book","Author","Bookmark","Chapter","Position in chapter","Position in book","Added"""",
      """"A Book","An Author","Say ""hi"", twice","Part 2","0:04:30.123","1:05:05.123","2026-12-11 03:24"""",
      """"Büch","","Note","Part 1","0:00:05.000","0:00:05.000","2026-12-10 10:00"""",
    ).joinToString("") { it + "\r\n" }
  }

  @Test
  fun text() {
    bookmarkFile(books, BookmarkFormat.Text, ZoneOffset.UTC) shouldBe """
      A Book
      An Author
      ======

      1:05:05.123  Say "hi", twice
          Chapter: Part 2, at 4:30.123
          Added: 2026-12-11 03:24


      Büch
      ====

      0:05.000  Note
          Chapter: Part 1, at 0:05.000
          Added: 2026-12-10 10:00

    """.trimIndent()
  }

  @Test
  fun `file names have no reserved characters`() {
    bookmarkFileName("What? A/B: C", BookmarkFormat.Csv) shouldBe "What_ A_B_ C bookmarks.csv"
    bookmarkFileName(null, BookmarkFormat.Text) shouldBe "PlayBook bookmarks.txt"
  }
}
