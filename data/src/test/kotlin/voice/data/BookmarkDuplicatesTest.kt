package voice.data

import io.kotest.matchers.shouldBe
import org.junit.Test

class BookmarkDuplicatesTest {

  @Test
  fun withinTheWindowUntitledOrSameNameIsADuplicate() {
    isDuplicateBookmark(1_000, null, 1_100, null, windowMs = 100) shouldBe true
    isDuplicateBookmark(1_000, "Intro", 1_050, null, windowMs = 100) shouldBe true
    isDuplicateBookmark(1_000, " ", 1_050, "Intro", windowMs = 100) shouldBe true
    isDuplicateBookmark(1_000, "The  INTRO", 1_050, "the intro", windowMs = 100) shouldBe true
  }

  @Test
  fun outsideTheWindowOrAnotherNameIsNot() {
    isDuplicateBookmark(1_000, null, 1_101, null, windowMs = 100) shouldBe false
    isDuplicateBookmark(1_000, "Intro", 1_000, "Outro", windowMs = 100) shouldBe false
  }
}
