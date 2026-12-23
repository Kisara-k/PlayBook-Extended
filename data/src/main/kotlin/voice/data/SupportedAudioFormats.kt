package voice.data

import voice.documentfile.CachedDocumentFile
import voice.documentfile.walk

// Video files count as audiobooks too; only containers ExoPlayer can read are listed.
val supportedAudioFormats = arrayOf(
  "3gp",
  "aac",
  "avi",
  "awb",
  "flac",
  "flv",
  "imy",
  "m4a",
  "m4b",
  "m4v",
  "mid",
  "mka",
  "mkv",
  "mov",
  "mp3",
  "mp3package",
  "mp4",
  "mpeg",
  "mpg",
  "mpga",
  "opus",
  "mxmf",
  "oga",
  "ogg",
  "ota",
  "rtttl",
  "rtx",
  "ts",
  "wav",
  "webm",
  "xmf",
)

fun CachedDocumentFile.isAudioFile(): Boolean {
  if (!isFile) return false
  val name = name ?: return false
  val extension = name.substringAfterLast(".").lowercase()
  return extension in supportedAudioFormats
}

fun CachedDocumentFile.audioFileCount(): Int {
  return if (isAudioFile()) {
    1
  } else {
    walk().count { it.isAudioFile() }
  }
}
