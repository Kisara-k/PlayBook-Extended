package voice.playbackScreen.view

import android.view.TextureView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.Player

/** Fills its space with the player's video. A TextureView, as a SurfaceView ignores clipping and screen transitions. */
@Composable
internal fun Video(
  player: Player,
  playing: Boolean,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val view = remember(context) { TextureView(context) }
  DisposableEffect(player, view) {
    player.setVideoTextureView(view)
    onDispose { player.clearVideoTextureView(view) }
  }
  AndroidView(
    factory = { view },
    modifier = modifier,
    update = { it.keepScreenOn = playing },
  )
}
