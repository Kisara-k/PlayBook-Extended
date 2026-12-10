package voice.playback.playstate

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import voice.common.AppScope

@SingleIn(AppScope::class)
class PlayStateManager
@Inject
constructor() {

  private val _playState = MutableStateFlow(PlayState.Paused)

  val flow: StateFlow<PlayState>
    get() = _playState

  var playState: PlayState
    set(value) {
      _playState.value = value
    }
    get() = _playState.value

  enum class PlayState {
    Playing,
    Paused,
  }
}
