package voice.app.scanner

import androidx.media3.common.Metadata.Entry
import androidx.media3.container.MdtaMetadataEntry
import androidx.media3.extractor.metadata.id3.ChapterFrame
import androidx.media3.extractor.metadata.id3.TextInformationFrame
import androidx.media3.extractor.metadata.vorbis.VorbisComment
import voice.data.MarkData

internal fun Metadata.Builder.read(entry: Entry) {
  when (entry) {
    is TextInformationFrame -> readText(entry)
    is ChapterFrame -> readChapter(entry)
    is VorbisComment -> readVorbis(entry)
    is MdtaMetadataEntry -> readMdta(entry)
  }
}

private fun String.orNullIfBlank(): String? = takeUnless { it.isBlank() }

private fun Metadata.Builder.readMdta(entry: MdtaMetadataEntry) {
  val value = entry.value.toString(Charsets.UTF_8).orNullIfBlank() ?: return
  when (entry.key) {
    "com.apple.quicktime.title" -> title = value
    "com.apple.quicktime.artist" -> artist = value
    "com.apple.quicktime.album" -> album = value
  }
}

private fun Metadata.Builder.readVorbis(entry: VorbisComment) {
  val key = entry.key.uppercase()
  val value = entry.value.orNullIfBlank() ?: return
  when {
    key == "ARTIST" -> artist = value
    key == "ALBUM" -> album = value
    key == "TITLE" -> title = value
    key.startsWith("CHAPTER") -> {
      val suffix = key.removePrefix("CHAPTER")
      if (suffix.endsWith("NAME")) {
        suffix.removeSuffix("NAME").toIntOrNull()?.let { vorbisChapterNames[it] = value }
      } else {
        val index = suffix.toIntOrNull() ?: return
        parseVorbisDuration(value)?.let { vorbisChapterStarts[index] = it.inWholeMilliseconds }
      }
    }
  }
}

private fun Metadata.Builder.readChapter(entry: ChapterFrame) {
  val name = (0 until entry.subFrameCount)
    .firstNotNullOfOrNull { (entry.getSubFrame(it) as? TextInformationFrame)?.values?.firstOrNull() }
  // unnamed chapters are numbered when the metadata is built
  chapters.add(MarkData(startMs = entry.startTimeMs.toLong(), name = name.orEmpty()))
}

private fun Metadata.Builder.readText(entry: TextInformationFrame) {
  val value = entry.values.firstOrNull()?.orNullIfBlank() ?: return
  when (entry.id) {
    "TIT2" -> title = value
    "TPE1" -> artist = value
    "TPE2" -> if (artist == null) artist = value
    "TALB" -> album = value
  }
}
