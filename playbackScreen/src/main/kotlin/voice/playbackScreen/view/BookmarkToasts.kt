package voice.playbackScreen.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import voice.common.compose.dimmedSecondFraction
import voice.common.formatTimeFraction
import voice.data.Bookmark
import voice.strings.R as StringsR

/** As long as a short snackbar stays. */
private const val TOAST_MILLIS = 4000L

/** Older toasts give way beyond this many. */
private const val MAX_TOASTS = 4

/** "Bookmarked" toasts from the player's bookmark button, one per bookmark, each on its own timer. */
@Stable
internal class BookmarkToastState {

  internal class Toast(val bookmark: Bookmark) {
    val visible = MutableTransitionState(false).apply { targetState = true }
  }

  internal val toasts = mutableStateListOf<Toast>()

  fun show(bookmark: Bookmark) {
    toasts += Toast(bookmark)
    toasts.filter { it.visible.targetState }
      .dropLast(MAX_TOASTS)
      .forEach { it.visible.targetState = false }
  }
}

@Composable
internal fun BookmarkToastHost(
  state: BookmarkToastState,
  onClick: (Bookmark) -> Unit,
  modifier: Modifier = Modifier,
) {
  val accessibilityManager = LocalAccessibilityManager.current
  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 12.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Bottom,
  ) {
    state.toasts.forEach { toast ->
      key(toast) {
        LaunchedEffect(toast) {
          // like a snackbar: longer when the user asked for more time to react
          delay(
            accessibilityManager?.calculateRecommendedTimeoutMillis(
              originalTimeoutMillis = TOAST_MILLIS,
              containsIcons = false,
              containsText = true,
              containsControls = true,
            ) ?: TOAST_MILLIS,
          )
          toast.visible.targetState = false
        }
        if (!toast.visible.targetState && toast.visible.isIdle) {
          LaunchedEffect(toast) { state.toasts.remove(toast) }
        }
        AnimatedVisibility(
          visibleState = toast.visible,
          enter = fadeIn() + expandVertically(expandFrom = Alignment.Bottom),
          exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Bottom),
        ) {
          BookmarkToast(bookmark = toast.bookmark, onClick = { onClick(toast.bookmark) })
        }
      }
    }
  }
}

@Composable
private fun BookmarkToast(
  bookmark: Bookmark,
  onClick: () -> Unit,
) {
  // Theme surface colors rather than a snackbar's inverted ones, so it is dark in the dark theme.
  Surface(
    modifier = Modifier
      .padding(vertical = 4.dp)
      .widthIn(max = 560.dp)
      .fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surfaceVariant,
    contentColor = MaterialTheme.colorScheme.onSurface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    shadowElevation = 6.dp,
  ) {
    val time = formatTimeFraction(bookmark.time)
    Text(
      modifier = Modifier
        .fillMaxWidth()
        .clickable(
          onClickLabel = stringResource(StringsR.string.bookmark_go_to),
          onClick = onClick,
        )
        .padding(horizontal = 16.dp, vertical = 14.dp),
      text = dimmedSecondFraction(time, stringResource(StringsR.string.bookmark_added_at, time)),
      style = MaterialTheme.typography.bodyMedium,
    )
  }
}
