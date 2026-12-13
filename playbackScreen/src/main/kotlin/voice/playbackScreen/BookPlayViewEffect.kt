package voice.playbackScreen

import voice.data.Bookmark

internal sealed interface BookPlayViewEffect {
  data class BookmarkAdded(val bookmark: Bookmark) : BookPlayViewEffect
  data object RequestIgnoreBatteryOptimization : BookPlayViewEffect
}
