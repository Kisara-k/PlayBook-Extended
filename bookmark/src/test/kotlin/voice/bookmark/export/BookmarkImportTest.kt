package voice.bookmark.export

import io.kotest.matchers.shouldBe
import org.junit.Test
import voice.bookmark.book
import voice.bookmark.bookmark
import voice.bookmark.chapter
import voice.data.Book
import voice.data.Bookmark
import java.time.Instant
import java.time.ZoneOffset

class BookmarkImportTest {

  private val zone = ZoneOffset.ofHours(5)
  private val now = Instant.parse("2026-12-13T00:00:00Z")
  private val book = book("A Book", "An Author", listOf(chapter("Part 1", 3_600_000), chapter("Part 2", 3_600_000)))
  private val bookmarks = listOf(
    book.bookmark(0, 12_345, "Say \"hi\", twice\nplease".replace("\n", " "), Instant.parse("2026-12-11T03:24:00Z")),
    book.bookmark(1, 270_123, null, Instant.parse("2026-12-10T10:00:00Z")),
    book.bookmark(1, 900_000, null, Instant.parse("2026-12-10T11:00:00Z"), setBySleepTimer = true),
  )

  private fun file(
    format: BookmarkFormat,
    vararg books: Pair<Book, List<Bookmark>>,
  ) = bookmarkFile(books.map { (book, bookmarks) -> book.withBookmarks(bookmarks) }, format, zone)

  private fun Bookmark.key() = Triple(chapterId, time, title) to (setBySleepTimer to addedAt)

  @Test
  fun `both formats read back what was exported`() {
    BookmarkFormat.entries.forEach { format ->
      val read = readBookmarkFile(file(format, book to bookmarks), zone)
      read.map { it.title to it.author } shouldBe listOf("A Book" to "An Author")
      val merge = mergeBookmarks(book, emptyList(), read.single().bookmarks, now)
      merge.counts shouldBe ImportCounts(added = 3)
      merge.toSave.map { it.key() }.toSet() shouldBe bookmarks.map { it.key() }.toSet()
      // an unchanged book fits its own export
      merge.issues shouldBe emptyList()
      read.single().bookmarks.map { it.positionInChapter } shouldBe listOf(12_345L, 270_123L, 900_000L)
    }
  }

  @Test
  fun `importing the same file again adds nothing`() {
    BookmarkFormat.entries.forEach { format ->
      val entries = readBookmarkFile(file(format, book to bookmarks), zone).single().bookmarks
      val first = mergeBookmarks(book, emptyList(), entries, now)
      val second = mergeBookmarks(book, first.toSave, entries, now)
      second.toSave shouldBe emptyList()
      second.counts shouldBe ImportCounts(duplicates = 3)
      // and into the original bookmarks
      mergeBookmarks(book, bookmarks, entries, now).counts shouldBe ImportCounts(duplicates = 3)
    }
  }

  @Test
  fun `close bookmarks are duplicates unless both have different names`() {
    val untitled = book.bookmark(0, 10_000)
    val named = book.bookmark(0, 60_000, "Plot twist")
    val entries = listOf(
      entry("Clue", 11_500), // names the untitled one
      entry("plot  TWIST", 61_999), // same name, ignoring case and spacing
      entry("Another note", 60_500), // different name: kept
      entry("Part 1", 58_500), // untitled (the chapter's name): duplicate of the named one
      entry("Later", 12_001 + 10_000), // too far
    )
    val merge = mergeBookmarks(book, listOf(untitled, named), entries, now)
    merge.counts shouldBe ImportCounts(added = 2, renamed = 1, duplicates = 2)
    merge.toSave.map { it.title } shouldBe listOf("Clue", "Another note", "Later")
    merge.toSave.first().id shouldBe untitled.id
  }

  @Test
  fun `duplicates within one file are added once`() {
    val merge = mergeBookmarks(book, emptyList(), listOf(entry("", 5_000), entry("Named", 5_100), entry("named", 5_200)), now)
    merge.counts shouldBe ImportCounts(added = 1, duplicates = 1)
    merge.toSave.single().title shouldBe "Named"
  }

  @Test
  fun `positions are mapped to chapters and past the end are counted apart`() {
    val merge = mergeBookmarks(book, emptyList(), listOf(entry("x", 3_600_000 + 5), entry("y", 7_200_001)), now)
    merge.counts shouldBe ImportCounts(added = 1, pastEnd = 1)
    merge.toSave.single().let {
      it.chapterId shouldBe book.chapters[1].id
      it.time shouldBe 5
      it.addedAt shouldBe now
    }
  }

  @Test
  fun `bookmarks that do not fit a matched book are reported`() {
    val small = book("Small") // Part 1 and Part 2, a minute each
    val missing = ImportedBook.Entry("a", "Part 9", 5_000, null, 5_000)
    val tooShort = ImportedBook.Entry("b", "Part 1", 30_000, null, 70_000)
    val elsewhere = ImportedBook.Entry("c", "Part 1", 65_000, null, 5_000)
    val fine = ImportedBook.Entry("d", "part 2", 70_000, null, 10_000)
    val pastEnd = ImportedBook.Entry("e", "Part 2", 130_000, null, 70_000)
    val duplicate = ImportedBook.Entry("d", "Part 9", 70_500, null, 10_500)
    val merge = mergeBookmarks(small, emptyList(), listOf(missing, tooShort, elsewhere, fine, pastEnd, duplicate), now)
    merge.counts shouldBe ImportCounts(added = 4, duplicates = 1, pastEnd = 1)
    merge.issues shouldBe listOf(
      ImportIssue.MissingChapter(missing),
      ImportIssue.ChapterTooShort(tooShort, 60_000),
      ImportIssue.OtherChapter(elsewhere, "Part 2"),
      ImportIssue.PastEnd(pastEnd, 120_000),
    )
  }

  @Test
  fun `books match by title, then author, then the most recently played`() {
    val other = book("Other")
    val sameTitleA = book("Twin", "A")
    val sameTitleB = book("Twin", "B", lastPlayedAt = Instant.ofEpochSecond(5))
    val sameTitleB2 = book("Twin", "B", lastPlayedAt = Instant.ofEpochSecond(9))
    val imported = listOf(
      ImportedBook("  other ", null, emptyList()),
      ImportedBook("twin", "b", emptyList()),
      ImportedBook("Twin", "Nobody", emptyList()),
      ImportedBook("Missing", null, emptyList()),
    )
    matchBooks(imported, listOf(other, sameTitleA, sameTitleB, sameTitleB2)).map { it.second } shouldBe
      listOf(other, sameTitleB2, sameTitleB2, null)
  }

  @Test
  fun `a book's own list takes its entries, or a single book's`() {
    val mine = ImportedBook("a book", null, listOf(entry("1", 1)))
    val theirs = ImportedBook("Else", null, listOf(entry("2", 2), entry("3", 3)))
    val third = theirs.copy(title = "Third")
    entriesForBook(listOf(mine, theirs), book) shouldBe (mine.bookmarks to listOf(theirs))
    entriesForBook(listOf(theirs), book) shouldBe (theirs.bookmarks to emptyList())
    entriesForBook(listOf(theirs, third), book) shouldBe (emptyList<ImportedBook.Entry>() to listOf(theirs, third))
  }

  @Test
  fun `text with several books and authors`() {
    val second = book("Büch", chapters = listOf(chapter("Eins", 10_000)))
    val read = readBookmarkFile(file(BookmarkFormat.Text, book to bookmarks, second to listOf(second.bookmark(0, 5_000, "Note"))), zone)
    read.map { Triple(it.title, it.author, it.bookmarks.size) } shouldBe listOf(
      Triple("A Book", "An Author", 3),
      Triple("Büch", null, 1),
    )
  }

  @Test
  fun `other files hold no bookmarks`() {
    readBookmarkFile("", zone) shouldBe emptyList()
    readBookmarkFile("hello\nworld\n", zone) shouldBe emptyList()
    readBookmarkFile("\"Name\",\"Value\"\r\n\"a\",\"b\"\r\n", zone) shouldBe emptyList()
  }

  @Test
  fun clock() {
    parseClock("1:05:05.123") shouldBe 3_905_123
    parseClock("0:05.000") shouldBe 5_000
    parseClock("12:00.5") shouldBe 720_500
    parseClock("4:30") shouldBe 270_000
    parseClock("1:60") shouldBe null
    parseClock("abc") shouldBe null
  }

  private fun entry(
    title: String,
    position: Long,
  ) = ImportedBook.Entry(title, chapter = "Part 1", positionInBook = position, addedAt = null)
}
