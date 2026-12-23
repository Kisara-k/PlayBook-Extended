package voice.playback.player

import androidx.media3.common.C
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.exoplayer.ExoPlaybackException
import dev.zacsweers.metro.Inject
import voice.logging.core.Logger

/** A video the device fails to decode must not stop the book: it goes on with sound only. */
class VideoErrorFallback
@Inject constructor() : Player.Listener {

  private lateinit var player: Player

  fun attachTo(player: Player) {
    this.player = player
    player.addListener(this)
  }

  override fun onPlayerError(error: PlaybackException) {
    if (error !is ExoPlaybackException || error.type != ExoPlaybackException.TYPE_RENDERER) return
    if (!MimeTypes.isVideo(error.rendererFormat?.sampleMimeType)) return
    val group = player.currentTracks.groups.firstOrNull { it.type == C.TRACK_TYPE_VIDEO && it.isSelected } ?: return
    Logger.w(error, "Can't decode the video, going on without it")
    player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
      .addOverride(TrackSelectionOverride(group.mediaTrackGroup, emptyList()))
      .build()
    player.prepare()
  }
}
