package voice.playbackScreen.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.lerp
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

/** How far the toast is tinted from the screen background toward the text color. */
private const val TOAST_TINT = 0.1f

/** Older toasts give way beyond this many. */
private const val MAX_TOASTS = 4

/** "Bookmarked" toasts from the player's bookmark button, one per bookmark, each on its own timer. */
@Stable
internal class BookmarkToastState {

  /** [added] is false when the bookmark was already there; such a toast offers no Undo. */
  internal class Toast(val bookmark: Bookmark, val added: Boolean) {
    val visible = MutableTransitionState(false).apply { targetState = true }
  }

  internal val toasts = mutableStateListOf<Toast>()

  fun show(bookmark: Bookmark, added: Boolean) {
    toasts += Toast(bookmark, added)
    toasts.filter { it.visible.targetState }
      .dropLast(MAX_TOASTS)
      .forEach { it.visible.targetState = false }
  }
}

@Composable
internal fun BookmarkToastHost(
  state: BookmarkToastState,
  onClick: (Bookmark) -> Unit,
  onUndo: (Bookmark) -> Unit,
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
          BookmarkToast(
            bookmark = toast.bookmark,
            added = toast.added,
            onClick = { onClick(toast.bookmark) },
            onUndo = {
              toast.visible.targetState = false
              onUndo(toast.bookmark)
            },
          )
        }
      }
    }
  }
}

@Composable
private fun BookmarkToast(
  bookmark: Bookmark,
  added: Boolean,
  onClick: () -> Unit,
  onUndo: () -> Unit,
) {
  // A shade off the screen background, rather than a snackbar's inverted colors, so it sits close to
  // the app's own background in the light, dark and AMOLED themes. No border: the tint sets it apart.
  val colors = MaterialTheme.colorScheme
  Surface(
    modifier = Modifier
      .padding(vertical = 3.dp)
      .widthIn(max = 560.dp)
      .fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    color = lerp(colors.background, colors.onBackground, TOAST_TINT),
    contentColor = colors.onBackground,
    shadowElevation = 3.dp,
  ) {
    val time = formatTimeFraction(bookmark.time)
    val message = if (added) StringsR.string.bookmark_added_at else StringsR.string.bookmark_exists_at
    Row(verticalAlignment = Alignment.CenterVertically) {
      Text(
        modifier = Modifier
          .weight(1F)
          .clickable(
            onClickLabel = stringResource(StringsR.string.bookmark_go_to),
            onClick = onClick,
          )
          .padding(horizontal = 16.dp, vertical = 9.dp),
        text = dimmedSecondFraction(time, stringResource(message, time)),
        style = MaterialTheme.typography.bodyMedium,
      )
      // only a bookmark this tap added can be undone; an existing one stays
      if (added) {
        TextButton(
          modifier = Modifier
            .padding(end = 4.dp)
            .heightIn(min = 36.dp),
          contentPadding = PaddingValues(horizontal = 12.dp),
          onClick = onUndo,
        ) {
          Text(stringResource(StringsR.string.bookmark_undo))
        }
      }
    }
  }
}
