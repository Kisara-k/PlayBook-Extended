package voice.common.compose

import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString

/** How strongly the fraction of a second is faded against the surrounding text. */
private const val FRACTION_ALPHA = 0.4f

/**
 * Where the fraction of a second ("." and the digits after it) of [time] sits in [text], or null.
 * [time] is a [voice.common.formatTimeFraction] result; [text] may hold it inside a sentence.
 */
fun secondFractionRange(text: String, time: String): IntRange? {
  val timeStart = text.indexOf(time)
  val dot = time.lastIndexOf('.')
  if (timeStart == -1 || dot == -1) return null
  return (timeStart + dot) until (timeStart + time.length)
}

/** [text] with the fraction of a second of [time] drawn in [fractionColor]. */
fun dimSecondFraction(text: String, time: String, fractionColor: Color): AnnotatedString {
  val range = secondFractionRange(text, time) ?: return AnnotatedString(text)
  return buildAnnotatedString {
    append(text)
    addStyle(SpanStyle(color = fractionColor), range.first, range.last + 1)
  }
}

/**
 * [text] (by default just [time]) with the fraction of a second of [time] faded,
 * so a position such as "4:58.3" reads mainly as "4:58". For bookmark positions.
 */
@Composable
fun dimmedSecondFraction(time: String, text: String = time): AnnotatedString {
  return dimSecondFraction(text, time, LocalContentColor.current.copy(alpha = FRACTION_ALPHA))
}
