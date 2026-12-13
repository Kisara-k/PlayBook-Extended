package voice.data

import java.text.Normalizer
import java.util.Locale
import kotlin.math.abs

/**
 * How close an imported bookmark must be to another to be the same one: files and devices round
 * positions differently, so they may disagree by a second or so.
 */
const val IMPORT_DUPLICATE_WINDOW_MS = 2_000L

/**
 * How close a bookmark added in the app must be to another to be the same one: the precision
 * positions are shown at (a tenth of a second), so taps that would read the same merge while
 * deliberate quick taps a moment apart still add bookmarks.
 */
const val ADD_DUPLICATE_WINDOW_MS = 100L

/**
 * Whether a bookmark at [position] named [title] is the same as one at [otherPosition] named
 * [otherTitle]: within [windowMs] of it, and the names equal under [normalizeForMatching] or
 * either untitled. Positions must be on the same scale (both in the book or both in one chapter).
 */
fun isDuplicateBookmark(
  position: Long,
  title: String?,
  otherPosition: Long,
  otherTitle: String?,
  windowMs: Long,
): Boolean {
  if (abs(position - otherPosition) > windowMs) return false
  val name = title?.takeUnless { it.isBlank() } ?: return true
  val otherName = otherTitle?.takeUnless { it.isBlank() } ?: return true
  return normalizeForMatching(name) == normalizeForMatching(otherName)
}

/** [text] for comparing names: Unicode compatibility form, lower case, single spaces, trimmed. */
fun normalizeForMatching(text: String): String = Normalizer.normalize(text, Normalizer.Form.NFKC)
  .lowercase(Locale.ROOT)
  .replace(Regex("""\s+"""), " ")
  .trim()
