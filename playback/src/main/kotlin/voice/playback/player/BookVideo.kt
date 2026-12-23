package voice.playback.player

import androidx.media3.common.C
import androidx.media3.common.Format
import androidx.media3.common.Player
import androidx.media3.common.VideoSize

/** The video of the file loaded in [player]; [aspectRatio] is width / height as displayed. */
data class BookVideo(
  val player: Player,
  val aspectRatio: Float,
)

/** Null if the current file has no video this device can show. */
internal fun Player.bookVideo(): BookVideo? {
  val failed = trackSelectionParameters.overrides
  val group = currentTracks.groups.firstOrNull {
    // see VideoErrorFallback for the overrides
    it.type == C.TRACK_TYPE_VIDEO && it.isSupported && it.mediaTrackGroup !in failed
  } ?: return null
  val track = (0 until group.length).firstOrNull(group::isTrackSelected)
    ?: (0 until group.length).first(group::isTrackSupported)
  return BookVideo(this, displayAspectRatio(group.getTrackFormat(track), videoSize))
}

internal fun displayAspectRatio(
  format: Format,
  videoSize: VideoSize,
): Float {
  if (format.width > 0 && format.height > 0) {
    val stored = format.width * format.pixelWidthHeightRatio / format.height
    return if (format.rotationDegrees % 180 == 0) stored else 1 / stored
  }
  // the container does not tell, so it is only known once the first frame is decoded
  if (videoSize.width > 0 && videoSize.height > 0) {
    return videoSize.width * videoSize.pixelWidthHeightRatio / videoSize.height
  }
  return 16F / 9F
}
