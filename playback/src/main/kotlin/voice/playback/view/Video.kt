package voice.playback.view

import android.view.TextureView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LifecycleResumeEffect
import voice.playback.player.BookVideo

/** Fills its space with [video]. A TextureView, as a SurfaceView ignores clipping and screen transitions. */
@Composable
fun Video(
  video: BookVideo,
  keepScreenOn: Boolean,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val player = video.player
  val view = remember(context) { TextureView(context) }
  DisposableEffect(player, view) {
    player.setVideoTextureView(view)
    onDispose { player.clearVideoTextureView(view) }
  }
  // a swipe back that is let go returns here after the other screen had taken the video
  LifecycleResumeEffect(player, view) {
    player.setVideoTextureView(view)
    onPauseOrDispose { }
  }
  AndroidView(
    factory = { view },
    modifier = modifier,
    update = { it.keepScreenOn = keepScreenOn },
  )
}
