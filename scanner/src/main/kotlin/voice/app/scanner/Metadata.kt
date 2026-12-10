package voice.app.scanner

import voice.data.MarkData
import kotlin.time.Duration

data class Metadata(
  val duration: Long,
  val artist: String?,
  val album: String?,
  val title: String?,
  val fileName: String,
  val chapters: List<MarkData>,
) {

  internal class Builder(private val fileName: String) {
    var artist: String? = null
    var album: String? = null
    var title: String? = null
    val chapters = mutableListOf<MarkData>()
    val vorbisChapterNames = mutableMapOf<Int, String>()
    val vorbisChapterStarts = mutableMapOf<Int, Long>()

    fun build(duration: Duration): Metadata {
      vorbisChapterNames.keys.sorted().mapNotNullTo(chapters) { index ->
        val start = vorbisChapterStarts[index]
        if (start == null) null else MarkData(startMs = start, name = vorbisChapterNames.getValue(index))
      }
      return Metadata(
        duration = duration.inWholeMilliseconds,
        artist = artist,
        album = album,
        title = title,
        fileName = fileName,
        chapters = chapters.sortedBy { it.startMs }
          .mapIndexed { index, mark -> if (mark.name.isBlank()) mark.copy(name = (index + 1).toString()) else mark },
      )
    }
  }
}
