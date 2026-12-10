package voice.sleepTimer

import android.content.Context
import android.hardware.SensorManager
import kotlinx.coroutines.suspendCancellableCoroutine
import dev.zacsweers.metro.Inject
import kotlin.coroutines.resume
import com.squareup.seismic.ShakeDetector as SeismicShakeDetector

class ShakeDetector
@Inject constructor(private val context: Context) {

  /**
   * This function returns once a shake was detected
   */
  suspend fun detect() {
    suspendCancellableCoroutine { cont ->
      val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager?
        ?: return@suspendCancellableCoroutine
      lateinit var shakeDetector: SeismicShakeDetector
      val listener = SeismicShakeDetector.Listener {
        shakeDetector.stop()
        if (!cont.isCompleted) {
          cont.resume(Unit)
        }
      }
      shakeDetector = SeismicShakeDetector(listener)
      shakeDetector.start(sensorManager, SensorManager.SENSOR_DELAY_GAME)
      cont.invokeOnCancellation {
        shakeDetector.stop()
      }
    }
  }
}
