package voice.app.misc

import io.kotest.matchers.shouldBe
import org.junit.Test
import voice.common.compose.secondFractionRange
import voice.common.formatTime
import voice.common.formatTimeFraction
import voice.common.listeningTimeMs
import java.util.concurrent.TimeUnit

class FormatTimeKtTest {

  @Test
  fun listeningTime_isScaledBySpeed() {
    listeningTimeMs(ms(0, 22, 55), 1.55F) shouldBe 887_097L
    listeningTimeMs(90_000, 0.5F) shouldBe 180_000L
    listeningTimeMs(90_000, 1F) shouldBe 90_000L
  }

  @Test
  fun listeningTime_ignoresNonPositiveSpeed() {
    listeningTimeMs(90_000, 0F) shouldBe 90_000L
  }

  @Test
  fun withSeconds_noDuration_no_hours_multipleDigits() {
    val ms = ms(hours = 0, minutes = 59, seconds = 12)
    val formatted = formatTime(ms)
    formatted shouldBe "59:12"
  }

  @Test
  fun withSeconds_noDuration_no_hours_singleDigit() {
    val ms = ms(hours = 0, minutes = 5, seconds = 7)
    val formatted = formatTime(ms)
    formatted shouldBe "5:07"
  }

  @Test
  fun withSeconds_noDuration_with_hours_multipleDigits() {
    val ms = ms(hours = 123, minutes = 59, seconds = 12)
    val formatted = formatTime(ms)
    formatted shouldBe "123:59:12"
  }

  @Test
  fun withDuration_andSeconds() {
    val durationMs = ms(hours = 999, minutes = 59, seconds = 12)
    val time = ms(0, 12, 13)
    val formatted = formatTime(time, durationMs)
    formatted shouldBe "000:12:13"
  }

  @Test
  fun zero() {
    val formatted = formatTime(0)
    formatted shouldBe "0:00"
  }

  @Test
  fun fraction_truncatesToTenths() {
    formatTimeFraction(ms(0, 4, 58) + 379) shouldBe "4:58.3"
    formatTimeFraction(ms(0, 4, 58) + 7) shouldBe "4:58.0"
  }

  @Test
  fun fraction_millisecondsWithHours() {
    formatTimeFraction(ms(1, 2, 3) + 45, fractionDigits = 3) shouldBe "1:02:03.045"
  }

  @Test
  fun secondFraction_foundInsideSentence() {
    secondFractionRange("Bookmarked 4:58.3", "4:58.3") shouldBe 15..16
    secondFractionRange("1:02:03.045", "1:02:03.045") shouldBe 7..10
  }

  @Test
  fun secondFraction_missing() {
    secondFractionRange("Bookmarked 4:58", "4:58") shouldBe null
    secondFractionRange("Bookmarked", "4:58.3") shouldBe null
  }

  private fun ms(
    hours: Long,
    minutes: Long,
    seconds: Long,
  ): Long {
    return TimeUnit.HOURS.toMillis(hours) +
      TimeUnit.MINUTES.toMillis(minutes) +
      TimeUnit.SECONDS.toMillis(seconds)
  }
}
