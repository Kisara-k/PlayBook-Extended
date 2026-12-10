package voice.common.navigation

import android.content.Intent
import android.net.Uri
import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import voice.common.BookId

sealed interface NavigationCommand {
  data object GoBack : NavigationCommand
  data class GoTo(
    val destination: Destination,
    val replace: Boolean,
  ) : NavigationCommand

  data class Execute(val action: (MutableList<Destination.Compose>) -> Unit) : NavigationCommand
}

sealed interface Destination {
  @Parcelize
  data class Playback(val bookId: BookId) : Compose

  @Parcelize
  data class Bookmarks(val bookId: BookId) : Compose

  @Parcelize
  data class CoverFromInternet(val bookId: BookId) : Compose
  data class Website(val url: String) : Destination

  @Parcelize
  data class EditCover(
    val bookId: BookId,
    val cover: Uri,
  ) : Compose


  data class Activity(val intent: Intent) : Destination

  sealed interface Compose :
    Destination,
    Parcelable

  @Parcelize
  data object Migration : Compose

  @Parcelize
  data object Settings : Compose

  @Parcelize
  data object BookOverview : Compose

  @Parcelize
  data object FolderPicker : Compose

  @Parcelize
  data class SelectFolderType(
    val uri: Uri,
    val mode: Mode,
  ) : Compose {

    enum class Mode {
      Default,
      Onboarding,
    }
  }

  @Parcelize
  data object OnboardingWelcome : Compose

  @Parcelize
  data object OnboardingCompletion : Compose

  @Parcelize
  data object OnboardingCompletionFaq : Compose

  @Parcelize
  data object OnboardingExplanation : Compose

  @Parcelize
  data class AddContent(val mode: Mode) : Compose {

    enum class Mode {
      Default,
      Onboarding,
    }
  }

  //PlayBook
  @Parcelize
  data object About : Compose
}
