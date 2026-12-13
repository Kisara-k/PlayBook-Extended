package voice.playbackScreen

import voice.data.Bookmark

internal sealed interface BookPlayViewEffect {
  data class BookmarkAdded(
    val bookmark: Bookmark,
    // false when a bookmark was already at this position, so none was added
    val added: Boolean,
  ) : BookPlayViewEffect
  data object RequestIgnoreBatteryOptimization : BookPlayViewEffect
}
