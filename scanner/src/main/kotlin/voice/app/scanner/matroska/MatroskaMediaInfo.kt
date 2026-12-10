package voice.app.scanner.matroska

import voice.data.MarkData

internal data class MatroskaMediaInfo(
  val album: String? = null,
  val artist: String? = null,
  val title: String? = null,
  val tags: Map<String, String> = emptyMap(),
  val chapters: List<MarkData> = emptyList(),
)
