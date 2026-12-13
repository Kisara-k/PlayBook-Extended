package voice.playbackScreen

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

/** A playback speed format that always uses a dot, as in "1.5x", whatever the locale. */
internal fun speedFormat(pattern: String): DecimalFormat = DecimalFormat(pattern, DecimalFormatSymbols(Locale.ROOT))
