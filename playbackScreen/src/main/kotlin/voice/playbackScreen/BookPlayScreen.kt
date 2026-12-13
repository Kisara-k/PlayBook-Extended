package voice.playbackScreen

import android.content.ActivityNotFoundException
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.content.res.Configuration.ORIENTATION_LANDSCAPE
import android.provider.Settings
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.core.net.toUri
import dev.zacsweers.metro.ContributesTo
import kotlinx.coroutines.launch
import voice.common.AppScope
import voice.common.BookId
import voice.common.compose.rememberScoped
import voice.common.rootComponentAs
import voice.logging.core.Logger
import voice.playbackScreen.view.BookPlayView
import voice.playbackScreen.view.BookmarkToastHost
import voice.playbackScreen.view.BookmarkToastState
import voice.playbackScreen.view.jumpToPosition.JumpToPosition
import voice.sleepTimer.SleepTimerDialog
import voice.strings.R as StringsR

@Composable
fun BookPlayScreen(
  bookId: BookId,
  onClose: () -> Unit,
) {
  val viewModel = rememberScoped(bookId.value) {
    rootComponentAs<BookPlayComponent>().bookPlayViewModelFactory.create(bookId)
  }
  val window = LocalWindowInfo.current.containerSize
  val aspectRatio = maxOf(window.width, window.height).toDouble() / minOf(window.width, window.height).coerceAtLeast(1)
  val screenSize = LocalConfiguration.current.screenLayout and Configuration.SCREENLAYOUT_SIZE_MASK
  val isPhone = screenSize <= Configuration.SCREENLAYOUT_SIZE_NORMAL

  val snackbarHostState = remember { SnackbarHostState() }
  val bookmarkToastState = remember { BookmarkToastState() }
  val dialogState = viewModel.dialogState.value
  val viewState = viewModel.viewState()
    ?: return
  val prefViewState = PrefViewState(
    repeatMode = viewModel.state().repeatMode
  )
  val context = LocalContext.current
  LaunchedEffect(viewModel) {
    viewModel.viewEffects.collect { viewEffect ->
      when (viewEffect) {
        is BookPlayViewEffect.BookmarkAdded -> {
          bookmarkToastState.show(viewEffect.bookmark, viewEffect.added)
        }

        BookPlayViewEffect.RequestIgnoreBatteryOptimization -> {
          // in its own coroutine, so bookmark toasts are not held back while it shows
          launch {
            val result = snackbarHostState.showSnackbar(
              message = context.getString(StringsR.string.battery_optimization_rationale),
              duration = SnackbarDuration.Long,
              actionLabel = context.getString(StringsR.string.battery_optimization_action),
            )
            if (result == SnackbarResult.ActionPerformed) {
              context.toBatteryOptimizations()
            }
          }
        }
      }
    }
  }
  BookPlayView(
    viewState,
    prefViewState,
    onPlayClick = viewModel::playPause,
    onFastForwardClick = viewModel::fastForward,
    onRewindClick = viewModel::rewind,
    onSeek = viewModel::seekTo,
    onSeekVolume = viewModel::seekVolumeTo,
    onBookmarkClick = viewModel::onBookmarkClick,
    onBookmarkLongClick = viewModel::onBookmarkLongClick,
    onSkipSilenceClick = viewModel::toggleSkipSilence,
    onRepeatClick = viewModel::toggleRepeat,
    onShowChapterNumbersClick = viewModel::toggleShowChapterNumbers,
    onUseChapterCoverClick = viewModel::toggleUseChapterCover,
    onSleepTimerClick = viewModel::toggleSleepTimer,
    onAcceptSleepTime = viewModel::onAcceptSleepTime,
    onVolumeBoostClick = viewModel::onVolumeGainIconClick,
    onSpeedChangeClick = viewModel::onPlaybackSpeedIconClick,
    onCloseClick = onClose,
    onSkipToNext = viewModel::next,
    onSkipToPrevious = viewModel::previous,
    //onCurrentChapterClick = viewModel::onCurrentChapterClick,
    useLandscapeLayout = LocalConfiguration.current.orientation == ORIENTATION_LANDSCAPE,
    isNotLong = aspectRatio < 2, //LocalConfiguration.current.screenLayout and Configuration.SCREENLAYOUT_SIZE_MASK < SCREENLAYOUT_SIZE_LARGE,
    isSmallScreen = isPhone && aspectRatio < 1.5,
    snackbarHostState = snackbarHostState,
    toastHost = {
      BookmarkToastHost(
        state = bookmarkToastState,
        onClick = viewModel::onBookmarkToastClick,
        onUndo = viewModel::onBookmarkUndo,
      )
    },
    onCurrentTimeClick = viewModel::onCurrentTimeClick,
    onChapterClick = viewModel::onChapterClick,
  )
  if (dialogState != null) {
    when (dialogState) {
      is BookPlayDialogViewState.SpeedDialog -> {
        SpeedDialog(dialogState, viewModel)
      }

      is BookPlayDialogViewState.VolumeGainDialog -> {
        VolumeGainDialog(dialogState, viewModel)
      }

      is BookPlayDialogViewState.SelectChapterDialog -> {
        SelectChapterDialog(dialogState, viewModel)
      }

      is BookPlayDialogViewState.SleepTimer -> {
        SleepTimerDialog(
          viewState = dialogState.viewState,
          onDismiss = viewModel::dismissDialog,
          onIncrementSleepTime = viewModel::incrementSleepTime,
          onDecrementSleepTime = viewModel::decrementSleepTime,
          onAcceptSleepTime = viewModel::onAcceptSleepTime,
          onCheckAutoSleepTimer = viewModel::onCheckAutoSleepTimer,
          onSetAutoSleepTimerStart = viewModel::setAutoSleepTimerStart,
          onSetAutoSleepTimerEnd = viewModel::setAutoSleepTimerEnd,
          onAcceptSleepEoc = viewModel::onAcceptSleepEoc,
        )
      }

      is BookPlayDialogViewState.JumpToPosition -> {
        JumpToPosition(
          onDismiss = viewModel::dismissDialog,
          onPositionSelected = viewModel::onJumpToPositionTimeSelected,
        )
      }
    }
  }
}

private fun Context.toBatteryOptimizations() {
  @SuppressLint("BatteryLife")
  val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, "package:$packageName".toUri())
  try {
    startActivity(intent)
  } catch (e: ActivityNotFoundException) {
    Logger.e(e, "Can't request ignoring battery optimizations")
  }
}

@ContributesTo(AppScope::class)
interface BookPlayComponent {
  val bookPlayViewModelFactory: BookPlayViewModel.Factory
}
