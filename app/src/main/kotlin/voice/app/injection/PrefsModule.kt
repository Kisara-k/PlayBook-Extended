package voice.app.injection

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.datastore.core.DataStore
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Provides
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.nullable
import kotlinx.serialization.builtins.serializer
import voice.app.BuildConfig
import voice.app.serialization.UriSerializer
import voice.bookOverview.BookMigrationExplanationQualifier
import voice.bookOverview.BookMigrationExplanationShown
import voice.common.AppScope
import voice.common.BookId
import voice.common.constants.*
import voice.common.grid.GridMode
import voice.common.pref.AuthorAudiobookFolders
import voice.common.pref.CurrentBook
import voice.common.pref.OnboardingCompleted
import voice.common.pref.PrefKeys
import voice.common.pref.RootAudiobookFolders
import voice.common.pref.SingleFileAudiobookFolders
import voice.common.pref.SingleFolderAudiobookFolders
import voice.datastore.VoiceDataStoreFactory
import voice.pref.AndroidPreferences
import voice.pref.Pref
import voice.pref.boolean
import voice.pref.enum
import voice.pref.int
import voice.pref.string
import voice.pref.stringSet
import java.time.LocalTime
import dev.zacsweers.metro.Named
import dev.zacsweers.metro.SingleIn

@BindingContainer
@ContributesTo(AppScope::class)
object PrefsModule {

  @Provides
  @SingleIn(AppScope::class)
  fun provideSharedPreferences(context: Context): SharedPreferences {
    return context.getSharedPreferences("${BuildConfig.APPLICATION_ID}_preferences", Context.MODE_PRIVATE)
  }

  @Provides
  @SingleIn(AppScope::class)
  fun prefs(sharedPreferences: SharedPreferences): AndroidPreferences {
    return AndroidPreferences(sharedPreferences)
  }

  @Provides
  @SingleIn(AppScope::class)
  @Named(PrefKeys.DARK_THEME)
  fun darkThemePref(prefs: AndroidPreferences): Pref<Boolean> {
    return prefs.boolean(PrefKeys.DARK_THEME, false)
  }

  @Provides
  @SingleIn(AppScope::class)
  @Named(PrefKeys.AUTO_REWIND_AMOUNT)
  fun provideAutoRewindAmountPreference(prefs: AndroidPreferences): Pref<Int> {
    return prefs.int(PrefKeys.AUTO_REWIND_AMOUNT, 2)
  }

  @Provides
  @SingleIn(AppScope::class)
  @Named(PrefKeys.SEEK_TIME)
  fun provideSeekTimePreference(prefs: AndroidPreferences): Pref<Int> {
    return prefs.int(PrefKeys.SEEK_TIME, 30)
  }

  @Provides
  @SingleIn(AppScope::class)
  @Named(PrefKeys.SLEEP_TIME)
  fun provideSleepTimePreference(prefs: AndroidPreferences): Pref<Int> {
    return prefs.int(PrefKeys.SLEEP_TIME, 15)
  }

  @Provides
  @SingleIn(AppScope::class)
  @Named(PrefKeys.AUTO_SLEEP_TIMER)
  fun provideAutoSleepTimerPreference(prefs: AndroidPreferences): Pref<Boolean> {
    return prefs.boolean(PrefKeys.AUTO_SLEEP_TIMER, false)
  }

  @Provides
  @SingleIn(AppScope::class)
  @Named(PrefKeys.AUTO_SLEEP_TIMER_START)
  fun provideAutoSleepTimerStartPreference(prefs: AndroidPreferences): Pref<String> {
    return prefs.string(PrefKeys.AUTO_SLEEP_TIMER_START, LocalTime.of(22, 0).toString())
  }

  @Provides
  @SingleIn(AppScope::class)
  @Named(PrefKeys.AUTO_SLEEP_TIMER_END)
  fun provideAutoSleepTimerEndPreference(prefs: AndroidPreferences): Pref<String> {
    return prefs.string(PrefKeys.AUTO_SLEEP_TIMER_END, LocalTime.of(5, 0).toString())
  }

  @Provides
  @SingleIn(AppScope::class)
  @Named(PrefKeys.SINGLE_BOOK_FOLDERS)
  fun provideSingleBookFoldersPreference(prefs: AndroidPreferences): Pref<Set<String>> {
    return prefs.stringSet(PrefKeys.SINGLE_BOOK_FOLDERS, emptySet())
  }

  @Provides
  @SingleIn(AppScope::class)
  @Named(PrefKeys.COLLECTION_BOOK_FOLDERS)
  fun provideCollectionFoldersPreference(prefs: AndroidPreferences): Pref<Set<String>> {
    return prefs.stringSet(PrefKeys.COLLECTION_BOOK_FOLDERS, emptySet())
  }

  @Provides
  @SingleIn(AppScope::class)
  @Named(PrefKeys.GRID_MODE)
  fun gridViewPref(prefs: AndroidPreferences): Pref<GridMode> {
    return prefs.enum(PrefKeys.GRID_MODE, GridMode.FOLLOW_DEVICE)
  }

  @Provides
  @SingleIn(AppScope::class)
  @OnboardingCompleted
  fun onboardingCompleted(factory: VoiceDataStoreFactory): DataStore<Boolean> {
    return factory.boolean("onboardingCompleted", defaultValue = false)
  }

  @Provides
  @SingleIn(AppScope::class)
  @RootAudiobookFolders
  fun audiobookFolders(factory: VoiceDataStoreFactory): DataStore<List<Uri>> {
    return factory.createUriList("audiobookFolders")
  }

  @Provides
  @SingleIn(AppScope::class)
  @SingleFolderAudiobookFolders
  fun singleFolderAudiobookFolders(factory: VoiceDataStoreFactory): DataStore<List<Uri>> {
    return factory.createUriList("SingleFolderAudiobookFolders")
  }

  @Provides
  @SingleIn(AppScope::class)
  @SingleFileAudiobookFolders
  fun singleFileAudiobookFolders(factory: VoiceDataStoreFactory): DataStore<List<Uri>> {
    return factory.createUriList("SingleFileAudiobookFolders")
  }

  @Provides
  @SingleIn(AppScope::class)
  @AuthorAudiobookFolders
  fun authorAudiobookFolders(factory: VoiceDataStoreFactory): DataStore<List<Uri>> {
    return factory.createUriList("AuthorAudiobookFolders")
  }

  @Provides
  @SingleIn(AppScope::class)
  @CurrentBook
  fun currentBook(factory: VoiceDataStoreFactory): DataStore<BookId?> {
    return factory.create(
      serializer = BookId.serializer().nullable,
      fileName = "currentBook",
      defaultValue = null,
    )
  }

  @Provides
  @SingleIn(AppScope::class)
  @BookMigrationExplanationQualifier
  fun bookMigrationExplanationShown(factory: VoiceDataStoreFactory): BookMigrationExplanationShown {
    return factory.create(Boolean.serializer(), false, "bookMigrationExplanationShown2")
  }

  //PlayBook
  @Provides
  @SingleIn(AppScope::class)
  @Named(PrefKeys.THEME)
  fun themePref(prefs: AndroidPreferences): Pref<Int> {
    return prefs.int(PrefKeys.THEME, THEME_LIGHT)
  }

  @Provides
  @SingleIn(AppScope::class)
  @Named(PrefKeys.AMOLED_BLACK)
  fun amoledBlackPref(prefs: AndroidPreferences): Pref<Boolean> {
    return prefs.boolean(PrefKeys.AMOLED_BLACK, false)
  }

  @Provides
  @SingleIn(AppScope::class)
  @Named(PrefKeys.COLOR_THEME)
  fun colorThemePreference(prefs: AndroidPreferences): Pref<Int> {
    return prefs.int(PrefKeys.COLOR_THEME, Color(red = 76, green = 134, blue = 203).toArgb())
  }

  @Provides
  @SingleIn(AppScope::class)
  @Named(PrefKeys.THEME_WIDGET)
  fun themeWidgetPref(prefs: AndroidPreferences): Pref<Int> {
    return prefs.int(PrefKeys.THEME_WIDGET, THEME_LIGHT)
  }

  @Provides
  @SingleIn(AppScope::class)
  @Named(PrefKeys.SEEK_TIME_REWIND)
  fun provideSeekTimeRewindPreference(prefs: AndroidPreferences): Pref<Int> {
    return prefs.int(PrefKeys.SEEK_TIME_REWIND, 20)
  }

  @Provides
  @SingleIn(AppScope::class)
  @Named(PrefKeys.SKIP_BUTTON_STYLE)
  fun skipButtonStylePref(prefs: AndroidPreferences): Pref<Int> {
    return prefs.int(PrefKeys.SKIP_BUTTON_STYLE, SKIP_BUTTON_ROUND)
  }

  @Provides
  @SingleIn(AppScope::class)
  @Named(PrefKeys.PLAY_BUTTON_STYLE)
  fun playButtonStylePref(prefs: AndroidPreferences): Pref<Int> {
    return prefs.int(PrefKeys.PLAY_BUTTON_STYLE, PLAY_BUTTON_ROUND_AND_SQUARE)
  }

  @Provides
  @SingleIn(AppScope::class)
  @Named(PrefKeys.MINI_PLAYER_STYLE)
  fun miniPlayerStylePref(prefs: AndroidPreferences): Pref<Int> {
    return prefs.int(PrefKeys.MINI_PLAYER_STYLE, MINI_PLAYER_PLAYER)
  }

  @Provides
  @SingleIn(AppScope::class)
  @Named(PrefKeys.CURRENT_VOLUME)
  fun currentVolumePreference(prefs: AndroidPreferences): Pref<Int> {
    return prefs.int(PrefKeys.CURRENT_VOLUME, 0)
  }

  @Provides
  @SingleIn(AppScope::class)
  @Named(PrefKeys.SHOW_SLIDER_VOLUME)
  fun showSliderVolumePref(prefs: AndroidPreferences): Pref<Boolean> {
    return prefs.boolean(PrefKeys.SHOW_SLIDER_VOLUME, true)
  }

  @Provides
  @SingleIn(AppScope::class)
  @Named(PrefKeys.TRANSPARENT_NAVIGATION)
  fun useTransparentNavigationPref(prefs: AndroidPreferences): Pref<Boolean> {
    return prefs.boolean(PrefKeys.TRANSPARENT_NAVIGATION, true)
  }

  @Provides
  @SingleIn(AppScope::class)
  @Named(PrefKeys.PADDING)
  fun paddingPref(prefs: AndroidPreferences): Pref<String> {
    return prefs.string(PrefKeys.PADDING, "0;0;0;0") //padding in Dp for edge to edge
  }

  @Provides
  @SingleIn(AppScope::class)
  @Named(PrefKeys.PLAYER_BACKGROUND)
  fun playerBackgroundPref(prefs: AndroidPreferences): Pref<Int> {
    return prefs.int(PrefKeys.PLAYER_BACKGROUND, PLAYER_BACKGROUND_THEME)
  }

  @Provides
  @SingleIn(AppScope::class)
  @Named(PrefKeys.COVER_RADIUS)
  fun coverRadiusPreference(prefs: AndroidPreferences): Pref<Int> {
    return prefs.int(PrefKeys.COVER_RADIUS, 12)
  }

  @Provides
  @SingleIn(AppScope::class)
  @Named(PrefKeys.COVER_ELEVATION)
  fun coverElevationPreference(prefs: AndroidPreferences): Pref<Int> {
    return prefs.int(PrefKeys.COVER_ELEVATION, 16)
  }

  @Provides
  @SingleIn(AppScope::class)
  @Named(PrefKeys.REPEAT_MODE)
  fun repeatModePreference(prefs: AndroidPreferences): Pref<Int> {
    return prefs.int(PrefKeys.REPEAT_MODE, REPEAT_OFF)
  }

  @Provides
  @SingleIn(AppScope::class)
  @Named(PrefKeys.SORTING_CURRENT)
  fun sortingCurrentPref(prefs: AndroidPreferences): Pref<Int> {
    return prefs.int(PrefKeys.SORTING_CURRENT, SORTING_LAST)
  }

  @Provides
  @SingleIn(AppScope::class)
  @Named(PrefKeys.SORTING_NOT_STARTED)
  fun sortingNotStartedPref(prefs: AndroidPreferences): Pref<Int> {
    return prefs.int(PrefKeys.SORTING_NOT_STARTED, SORTING_NAME)
  }

  @Provides
  @SingleIn(AppScope::class)
  @Named(PrefKeys.SORTING_FINISHED)
  fun sortingFinishedPref(prefs: AndroidPreferences): Pref<Int> {
    return prefs.int(PrefKeys.SORTING_FINISHED, SORTING_LAST)
  }

  @Provides
  @SingleIn(AppScope::class)
  @Named(PrefKeys.SORTING_BOOKMARK)
  fun sortingBookmarkPref(prefs: AndroidPreferences): Pref<Int> {
    return prefs.int(PrefKeys.SORTING_BOOKMARK, SORTING_BOOKMARK_LAST)
  }

  @Provides
  @SingleIn(AppScope::class)
  @Named(PrefKeys.USE_GESTURES)
  fun useGestures(prefs: AndroidPreferences): Pref<Boolean> {
    return prefs.boolean(PrefKeys.USE_GESTURES, true)
  }

  @Provides
  @SingleIn(AppScope::class)
  @Named(PrefKeys.USE_HAPTIC_FEEDBACK)
  fun useHapticFeedback(prefs: AndroidPreferences): Pref<Boolean> {
    return prefs.boolean(PrefKeys.USE_HAPTIC_FEEDBACK, false)
  }

  @Provides
  @SingleIn(AppScope::class)
  @Named(PrefKeys.SCAN_COVER_CHAPTER)
  fun scanCoverChapter(prefs: AndroidPreferences): Pref<Boolean> {
    return prefs.boolean(PrefKeys.SCAN_COVER_CHAPTER, true)
  }

  @Provides
  @SingleIn(AppScope::class)
  @Named(PrefKeys.USE_MENU_ICONS)
  fun useMenuIconsPref(prefs: AndroidPreferences): Pref<Boolean> {
    return prefs.boolean(PrefKeys.USE_MENU_ICONS, false)
  }

  @Provides
  @SingleIn(AppScope::class)
  @Named(PrefKeys.USE_ANIMATED_MARQUEE)
  fun useAnimatedMarqueePref(prefs: AndroidPreferences): Pref<Boolean> {
    return prefs.boolean(PrefKeys.USE_ANIMATED_MARQUEE, false)
  }
}

private fun VoiceDataStoreFactory.createUriList(name: String): DataStore<List<Uri>> = create(
  serializer = ListSerializer(UriSerializer),
  fileName = name,
  defaultValue = emptyList(),
)
