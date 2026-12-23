package voice.playback.player

import androidx.media3.common.C
import androidx.media3.common.Format
import androidx.media3.common.MimeTypes
import androidx.media3.common.Player
import androidx.media3.common.TrackGroup
import androidx.media3.common.TrackSelectionParameters
import androidx.media3.common.Tracks
import androidx.media3.common.VideoSize
import androidx.media3.exoplayer.ExoPlaybackException
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BookVideoTest {

  private val h264 = Format.Builder().setSampleMimeType(MimeTypes.VIDEO_H264).setWidth(1920).setHeight(1080).build()
  private val aac = Format.Builder().setSampleMimeType(MimeTypes.AUDIO_AAC).build()

  private var parameters = TrackSelectionParameters.DEFAULT
  private val player = mockk<Player>(relaxed = true) {
    every { trackSelectionParameters } answers { parameters }
    every { trackSelectionParameters = any() } answers { parameters = firstArg() }
    every { videoSize } returns VideoSize.UNKNOWN
  }

  private fun load(
    vararg formats: Format,
    support: Int = C.FORMAT_HANDLED,
  ) {
    every { player.currentTracks } returns Tracks(
      formats.map { Tracks.Group(TrackGroup(it), false, intArrayOf(support), booleanArrayOf(true)) },
    )
  }

  @Test
  fun aspectRatioFollowsPixelShapeAndRotation() {
    displayAspectRatio(h264, VideoSize.UNKNOWN) shouldBe 16F / 9F
    displayAspectRatio(h264.buildUpon().setRotationDegrees(90).build(), VideoSize.UNKNOWN) shouldBe 9F / 16F
    displayAspectRatio(h264.buildUpon().setWidth(1440).setPixelWidthHeightRatio(4F / 3F).build(), VideoSize.UNKNOWN) shouldBe 16F / 9F
    displayAspectRatio(aac, VideoSize(400, 300)) shouldBe 4F / 3F
  }

  @Test
  fun onlyPlayableVideoCounts() {
    load(aac)
    player.bookVideo() shouldBe null
    load(aac, h264, support = C.FORMAT_UNSUPPORTED_SUBTYPE)
    player.bookVideo() shouldBe null
    load(aac, h264)
    player.bookVideo() shouldBe BookVideo(player, 16F / 9F)
  }

  @Test
  fun failingVideoIsDroppedAndPlaybackGoesOn() {
    load(aac, h264)
    val fallback = VideoErrorFallback().also { it.attachTo(player) }

    fallback.onPlayerError(rendererError(aac))
    verify(exactly = 0) { player.prepare() }

    fallback.onPlayerError(rendererError(h264))
    verify(exactly = 1) { player.prepare() }
    player.bookVideo() shouldBe null
  }

  private fun rendererError(format: Format) = ExoPlaybackException.createForRenderer(
    IllegalStateException(), "renderer", 0, format, C.FORMAT_HANDLED, null, false, 0,
  )
}
