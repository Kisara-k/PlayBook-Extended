package voice.app.features

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.Log
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import voice.app.AppNavigation
import voice.app.R
import voice.app.StartDestinationProvider
import voice.app.injection.appComponent
import voice.app.uitools.SettingsContentObserver
import voice.app.uitools.setWindowTransparency
import voice.common.BookId
import voice.common.compose.VoiceTheme
import voice.common.compose.isDarkTheme
import voice.common.convertPixelsToDp
import voice.common.navigation.Destination
import voice.common.navigation.Navigator
import voice.common.pref.CurrentBook
import voice.common.pref.PrefKeys
import voice.playback.PlayerController
import voice.playback.session.search.BookSearchHandler
import voice.playback.session.search.BookSearchParser
import voice.pref.Pref
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.Named

class MainActivity : AppCompatActivity() {

  @Inject @CurrentBook
  lateinit var currentBook: DataStore<BookId?>

  @Inject @Named(PrefKeys.CURRENT_VOLUME)
  lateinit var currentVolumePref: Pref<Int>

  @Inject @Named(PrefKeys.TRANSPARENT_NAVIGATION)
  lateinit var useTransparentNavigationPref: Pref<Boolean>

  @Inject @Named(PrefKeys.PADDING)
  lateinit var paddingPref: Pref<String>

  @Inject
  lateinit var bookSearchParser: BookSearchParser

  @Inject
  lateinit var bookSearchHandler: BookSearchHandler

  @Inject
  lateinit var playerController: PlayerController

  @Inject
  lateinit var navigator: Navigator

  @Inject
  lateinit var startDestinationProvider: StartDestinationProvider

  private lateinit var mSettingsContentObserver: SettingsContentObserver

  override fun onCreate(savedInstanceState: Bundle?) {
    appComponent.inject(this)
    setTheme(R.style.AppTheme)
    super.onCreate(savedInstanceState)

    enableEdgeToEdge()

    // Edge to edge
    if (useTransparentNavigationPref.value) {
      setWindowTransparency(false) { statusBarSize, bottomNavigationBarSize, leftNavigationBarSize, rightNavigationBarSize ->
        Log.i(
          "System Bar Size",
          "statusBarSize=$statusBarSize bottomNavigationBarSize=$bottomNavigationBarSize " +
            "leftNavigationBarSize=$leftNavigationBarSize rightNavigationBarSize=$rightNavigationBarSize",
        )
        paddingPref.value = "${convertPixelsToDp(statusBarSize)};${convertPixelsToDp(bottomNavigationBarSize)};" +
          "${convertPixelsToDp(leftNavigationBarSize)};${convertPixelsToDp(rightNavigationBarSize)}"
      }
    } else {
      //val color = SurfaceColors.SURFACE_0.getColor(this)
      //window.navigationBarColor = color
      paddingPref.value = "0;0;0;0"
    }

    mSettingsContentObserver = SettingsContentObserver(this, Handler(Looper.getMainLooper()))
    applicationContext.contentResolver.registerContentObserver(Settings.System.CONTENT_URI, true, mSettingsContentObserver)

    // the saved state restores its own back stack
    val startBackStack = if (savedInstanceState == null) startBackStack() else listOf(Destination.BookOverview)

    setContent {
      VoiceTheme {
        SystemBarIcons(darkIcons = !isDarkTheme())
        Box(
          modifier = if (useTransparentNavigationPref.value) {
            Modifier
          } else {
            Modifier
              .background(MaterialTheme.colorScheme.background)
              .systemBarsPadding()
          },
        ) {
          AppNavigation(
            navigator = navigator,
            startBackStack = startBackStack,
            onOpenBook = { bookId -> currentBook.updateData { bookId } },
          )
        }
      }
    }

    setupFromIntent(intent)
  }

  @SuppressLint("UnsafeIntentLaunch")
  override fun recreate() {
    if (Build.VERSION.SDK_INT <= 30) {
      super.recreate()
    } else {
      finish()
      startActivity(intent)
    }
  }

  override fun onResume() {
    super.onResume()
    currentVolumePref.value = mSettingsContentObserver.previousVolume
  }

  override fun onDestroy() {
    super.onDestroy()
    applicationContext.contentResolver.unregisterContentObserver(mSettingsContentObserver)
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setupFromIntent(intent)
  }

  private fun setupFromIntent(intent: Intent?) {
    bookSearchParser.parse(intent)?.let {
      runBlocking {
        bookSearchHandler.handle(it)
      }
    }
  }

  private fun startBackStack(): List<Destination.Compose> {
    val goToBook = intent.getBooleanExtra(NI_GO_TO_BOOK, false)
    val playCurrent = intent.action == "playCurrent"
    if (goToBook || playCurrent) {
      val bookId = runBlocking { currentBook.data.first() }
      if (bookId != null) {
        if (playCurrent) {
          playerController.play()
        }
        return listOf(Destination.BookOverview, Destination.Playback(bookId))
      }
    }
    return listOf(startDestinationProvider())
  }

  @Composable
  private fun SystemBarIcons(darkIcons: Boolean) {
    SideEffect {
      WindowCompat.getInsetsController(window, window.decorView).apply {
        isAppearanceLightStatusBars = darkIcons
        isAppearanceLightNavigationBars = darkIcons
      }
    }
  }

  companion object {

    private const val NI_GO_TO_BOOK = "niGotoBook"

    fun goToBookIntent(context: Context) = Intent(context, MainActivity::class.java).apply {
      putExtra(NI_GO_TO_BOOK, true)
      flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
    }
  }
}
