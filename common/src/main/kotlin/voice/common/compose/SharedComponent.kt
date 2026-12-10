package voice.common.compose

import dev.zacsweers.metro.ContributesTo
import voice.common.AppScope
import voice.common.pref.PrefKeys
import voice.pref.Pref
import dev.zacsweers.metro.Named

@ContributesTo(AppScope::class)
interface SharedComponent {

  @Named(PrefKeys.DARK_THEME)
  val useDarkTheme: Pref<Boolean>

  @Named(PrefKeys.THEME)
  val themePref: Pref<Int>

  @Named(PrefKeys.AMOLED_BLACK)
  val amoledBlackPref: Pref<Boolean>

  @Named(PrefKeys.COLOR_THEME)
  val colorThemePreference: Pref<Int>

  @Named(PrefKeys.TRANSPARENT_NAVIGATION)
  val useTransparentNavigation: Pref<Boolean>

  @Named(PrefKeys.PADDING)
  val paddingPref: Pref<String>
}
