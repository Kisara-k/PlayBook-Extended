package voice.app

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.scene.DialogSceneStrategy
import androidx.navigation3.ui.NavDisplay
import voice.app.features.editCover.EditCoverDialog
import voice.bookOverview.views.BookOverviewScreen
import voice.bookmark.BookmarkScreen
import voice.common.BookId
import voice.common.navigation.Destination
import voice.common.navigation.NavigationCommand
import voice.common.navigation.Navigator
import voice.cover.SelectCoverFromInternet
import voice.folderPicker.addcontent.AddContent
import voice.folderPicker.folderPicker.FolderOverview
import voice.folderPicker.selectType.SelectFolderType
import voice.logging.core.Logger
import voice.migration.views.Migration
import voice.onboarding.OnboardingExplanation
import voice.onboarding.OnboardingWelcome
import voice.onboarding.completion.OnboardingCompletion
import voice.playbackScreen.BookPlayScreen
import voice.settings.about.About
import voice.settings.views.Settings

private typealias BackStack = SnapshotStateList<Destination.Compose>

/** Hosts all screens. [onOpenBook] runs before the player opens. */
@Composable
fun AppNavigation(
  navigator: Navigator,
  startBackStack: List<Destination.Compose>,
  onOpenBook: suspend (BookId) -> Unit,
) {
  val backStack = rememberSaveable(saver = backStackSaver) {
    mutableStateListOf<Destination.Compose>().apply { addAll(startBackStack) }
  }
  val context = LocalContext.current

  NavDisplay(
    backStack = backStack,
    onBack = backStack::pop,
    sceneStrategies = listOf(remember { DialogSceneStrategy<Destination.Compose>() }),
    entryDecorators = listOf(
      rememberSaveableStateHolderNavEntryDecorator(),
      // gives every screen its own view models
      rememberViewModelStoreNavEntryDecorator(),
    ),
    transitionSpec = {
      (fadeIn(tween(700)) + slideInHorizontally { it / 2 }) togetherWith fadeOut()
    },
    popTransitionSpec = { popHorizontally },
    predictivePopTransitionSpec = { popHorizontally },
    entryProvider = { destination ->
      NavEntry(destination, metadata = destination.metadata()) {
        Screen(destination, backStack)
      }
    },
  )

  LaunchedEffect(navigator) {
    navigator.navigationCommands.collect { command ->
      when (command) {
        is NavigationCommand.GoTo -> {
          when (val destination = command.destination) {
            is Destination.Compose -> {
              if (destination is Destination.Playback) {
                onOpenBook(destination.bookId)
              }
              backStack.goTo(destination, command.replace)
            }
            is Destination.Website -> {
              context.openIfPossible(Intent(Intent.ACTION_VIEW, destination.url.toUri()))
            }
            is Destination.Activity -> {
              context.openIfPossible(destination.intent)
            }
          }
        }
        NavigationCommand.GoBack -> backStack.pop()
        is NavigationCommand.Execute -> command.action(backStack)
      }
    }
  }
}

@Composable
private fun Screen(
  destination: Destination.Compose,
  backStack: BackStack,
) {
  when (destination) {
    Destination.BookOverview -> BookOverviewScreen()
    is Destination.Playback -> BookPlayScreen(
      bookId = destination.bookId,
      onClose = backStack::pop,
    )
    is Destination.Bookmarks -> BookmarkScreen(destination.bookId)
    is Destination.EditCover -> EditCoverDialog(
      bookId = destination.bookId,
      cover = destination.cover,
      onDismiss = backStack::pop,
    )
    is Destination.CoverFromInternet -> SelectCoverFromInternet(
      bookId = destination.bookId,
      onCloseClick = backStack::pop,
    )
    Destination.FolderPicker -> FolderOverview(onCloseClick = backStack::pop)
    is Destination.SelectFolderType -> SelectFolderType(
      uri = destination.uri,
      mode = destination.mode,
    )
    is Destination.AddContent -> AddContent(destination.mode)
    Destination.Migration -> Migration()
    Destination.Settings -> Settings()
    Destination.About -> About()
    Destination.OnboardingWelcome -> OnboardingWelcome(onNext = backStack::addContentFromOnboarding)
    Destination.OnboardingExplanation -> OnboardingExplanation(
      onNext = backStack::addContentFromOnboarding,
      onBack = backStack::pop,
    )
    Destination.OnboardingCompletion -> OnboardingCompletion()
    Destination.OnboardingCompletionFaq -> OnboardingCompletion(isFaq = true)
  }
}

private fun BackStack.pop() {
  if (size > 1) {
    removeAt(lastIndex)
  }
}

private fun BackStack.goTo(
  destination: Destination.Compose,
  replace: Boolean,
) {
  // a double tap would open the same screen twice
  if (last() == destination) return
  if (replace) {
    set(lastIndex, destination)
  } else {
    add(destination)
  }
}

private fun BackStack.addContentFromOnboarding() {
  goTo(Destination.AddContent(Destination.AddContent.Mode.Onboarding), replace = false)
}

private fun Context.openIfPossible(intent: Intent) {
  try {
    startActivity(intent)
  } catch (e: ActivityNotFoundException) {
    Logger.w(e, "No app can open $intent")
  }
}

private val backStackSaver = listSaver<BackStack, Destination.Compose>(
  save = { it.toList() },
  restore = { saved -> mutableStateListOf<Destination.Compose>().apply { addAll(saved) } },
)

private val popHorizontally
  get() = fadeIn(tween(700)) togetherWith
    (fadeOut(tween(300)) + slideOutHorizontally(tween(700)) { it / 2 })

private val popVertically
  get() = fadeIn(tween(300)) togetherWith
    (fadeOut(tween(300)) + slideOutVertically(tween(300)) { it / 2 })

private fun Destination.Compose.metadata(): Map<String, Any> = when (this) {
  is Destination.EditCover -> DialogSceneStrategy.dialog()
  is Destination.Playback, is Destination.Bookmarks -> {
    NavDisplay.transitionSpec {
      (fadeIn(tween(300)) + slideInVertically(tween(300)) { it / 2 }) togetherWith ExitTransition.KeepUntilTransitionsFinished
    } + NavDisplay.popTransitionSpec { popVertically } + NavDisplay.predictivePopTransitionSpec { popVertically }
  }
  // we come from the system's folder picker, which has its own animation
  is Destination.AddContent -> NavDisplay.transitionSpec { EnterTransition.None togetherWith fadeOut() }
  else -> emptyMap()
}
